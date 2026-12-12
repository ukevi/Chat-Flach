package com.example.util

import com.google.firebase.ai.type.QuotaExceededException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import java.io.IOException
import kotlin.random.Random

/**
 * Structured exception for API rate-limit (429 / RESOURCE_EXHAUSTED) and
 * project quota / billing failures so UI can explain whether to wait & retry
 * or check API project billing/quotas.
 */
class QuotaOrRateLimitException(
    message: String,
    val isBillingOrProjectQuota: Boolean,
    val rawDetails: String = "",
    val retryAfterSec: Int? = null,
    cause: Throwable? = null
) : IOException(message, cause)

object AiQuotaHelper {

    fun collectErrorText(throwable: Throwable?, rawMessage: String? = null): String {
        return buildString {
            if (!rawMessage.isNullOrBlank()) append(rawMessage).append(' ')
            var cur = throwable
            var depth = 0
            while (cur != null && depth < 5) {
                cur.message?.let { append(it).append(' ') }
                append(cur.javaClass.simpleName).append(' ')
                cur = cur.cause
                depth++
            }
        }.trim()
    }

    private val ZERO_LIMIT_REGEX = Regex("(?:limit\\s*[:=]\\s*0\\b|quota_limit_value\"?\\s*[:=]\\s*\"?0\\b|\"limit\"\\s*:\\s*0\\b)")

    fun isBillingOrZeroQuotaError(throwable: Throwable? = null, rawMessage: String? = null): Boolean {
        if (throwable is QuotaOrRateLimitException && throwable.isBillingOrProjectQuota) {
            return true
        }
        val lower = collectErrorText(throwable, rawMessage).lowercase()
        return lower.contains("billing") ||
            lower.contains("blaze") ||
            ZERO_LIMIT_REGEX.containsMatchIn(lower) ||
            lower.contains("enable billing") ||
            lower.contains("payment") ||
            lower.contains("insufficient quota") ||
            lower.contains("check your plan") ||
            ((lower.contains("free_tier") || lower.contains("free tier")) && lower.contains("not enabled"))
    }

    fun isQuotaOrRateLimitError(
        throwable: Throwable? = null,
        rawMessage: String? = null,
        httpCode: Int? = null
    ): Boolean {
        if (throwable is QuotaOrRateLimitException || throwable is QuotaExceededException) return true
        if (httpCode == 429) return true
        val lower = collectErrorText(throwable, rawMessage).lowercase()
        return lower.contains("429") ||
            lower.contains("resource_exhausted") ||
            lower.contains("resource exhausted") ||
            lower.contains("rate limit") ||
            lower.contains("rate_limit") ||
            lower.contains("too many requests") ||
            lower.contains("quota") ||
            lower.contains("exceeded") ||
            lower.contains("billing") ||
            lower.contains("تم تجاوز حد")
    }

    fun isTransientRateLimitError(
        throwable: Throwable? = null,
        rawMessage: String? = null,
        httpCode: Int? = null
    ): Boolean {
        if (isBillingOrZeroQuotaError(throwable, rawMessage)) return false
        return isQuotaOrRateLimitError(throwable, rawMessage, httpCode)
    }

    fun parseRetryAfterSeconds(headerValue: String?): Int? {
        val raw = headerValue?.trim()?.takeIf { it.isNotBlank() } ?: return null
        return raw.toIntOrNull()?.coerceIn(1, 120)
    }

    fun toQuotaException(
        throwable: Throwable? = null,
        rawMessage: String? = null,
        retryAfterSec: Int? = null
    ): QuotaOrRateLimitException {
        if (throwable is QuotaOrRateLimitException) return throwable
        val details = collectErrorText(throwable, rawMessage)
        val isBilling = isBillingOrZeroQuotaError(throwable, rawMessage)
        val safeMsg = when {
            !rawMessage.isNullOrBlank() -> rawMessage
            !throwable?.message.isNullOrBlank() -> throwable!!.message!!
            isBilling -> "Project billing or quota check required (resource exhausted)."
            else -> "429 Resource exhausted: temporary rate limit reached."
        }
        return QuotaOrRateLimitException(
            message = safeMsg,
            isBillingOrProjectQuota = isBilling,
            rawDetails = details,
            retryAfterSec = retryAfterSec,
            cause = throwable
        )
    }

    /**
     * Retries transient rate-limit (429 / RESOURCE_EXHAUSTED) or 503 errors using
     * exponential backoff + jitter. Fails fast on hard billing/zero-quota errors
     * so we never hammer an exhausted project quota repeatedly.
     */
    suspend fun <T> executeWithBackoff(
        maxRetries: Int = 2,
        initialDelayMs: Long = 2000L,
        maxDelayMs: Long = 7000L,
        onRetryWait: ((attempt: Int, maxAttempts: Int, waitSec: Int) -> Unit)? = null,
        block: suspend () -> T
    ): T {
        var attempt = 0
        while (true) {
            try {
                return block()
            } catch (e: CancellationException) {
                if (e !is TimeoutCancellationException) throw e
                if (attempt >= maxRetries) throw e
                attempt++
                val delayMs = computeBackoffMs(attempt, initialDelayMs, maxDelayMs)
                onRetryWait?.invoke(attempt, maxRetries, ((delayMs + 999L) / 1000L).toInt().coerceAtLeast(1))
                delay(delayMs)
            } catch (e: Exception) {
                if (isBillingOrZeroQuotaError(e)) {
                    throw toQuotaException(e)
                }
                val isRetryableRateLimit = isTransientRateLimitError(e)
                val lower = collectErrorText(e).lowercase()
                val isTransientServer = lower.contains("503") || lower.contains("unavailable") || lower.contains("overloaded")
                if ((!isRetryableRateLimit && !isTransientServer) || attempt >= maxRetries) {
                    if (isQuotaOrRateLimitError(e)) {
                        throw toQuotaException(e)
                    }
                    throw e
                }
                attempt++
                val explicitRetryAfter = (e as? QuotaOrRateLimitException)?.retryAfterSec
                if (explicitRetryAfter != null && explicitRetryAfter > 15) {
                    throw toQuotaException(e, retryAfterSec = explicitRetryAfter)
                }
                val delayMs = if (explicitRetryAfter != null) {
                    (explicitRetryAfter * 1000L).coerceIn(1200L, maxDelayMs)
                } else {
                    computeBackoffMs(attempt, initialDelayMs, maxDelayMs)
                }
                onRetryWait?.invoke(attempt, maxRetries, ((delayMs + 999L) / 1000L).toInt().coerceAtLeast(1))
                delay(delayMs)
            }
        }
    }

    private fun computeBackoffMs(attempt: Int, initialDelayMs: Long, maxDelayMs: Long): Long {
        val factor = 1L shl (attempt - 1).coerceIn(0, 4)
        val base = (initialDelayMs * factor).coerceAtMost(maxDelayMs)
        val jitter = Random.nextLong(250L, 750L)
        return (base + jitter).coerceAtMost(maxDelayMs + 750L)
    }
}
