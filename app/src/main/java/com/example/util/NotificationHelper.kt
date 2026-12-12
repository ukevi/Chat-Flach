package com.example.util

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.net.Uri
import android.os.Build
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.MainActivity
import com.example.R
import com.example.localization.AppLanguage
import com.example.localization.AppStrings
import com.example.localization.LocalizationManager
import java.io.File

/**
 * Manages system notification channels and dispatches interactive notifications
 * for AI image/video completion, chat responses, and daily inspiration.
 */
class NotificationHelper(private val context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("chat_flash_notifications_prefs", Context.MODE_PRIVATE)

    private val strings: AppStrings
        get() = LocalizationManager.getStringsByCode(prefs.getString(KEY_APP_LANG, "ar"))

    companion object {
        const val CHANNEL_AI_MEDIA = "channel_ai_media_v1"
        const val CHANNEL_CHAT_RESPONSES = "channel_chat_responses_v1"
        const val CHANNEL_DAILY_TIPS = "channel_daily_tips_v1"

        private const val KEY_NOTIF_ENABLED = "key_notif_enabled"
        private const val KEY_NOTIF_MEDIA = "key_notif_media"
        private const val KEY_NOTIF_CHAT = "key_notif_chat"
        private const val KEY_NOTIF_DAILY = "key_notif_daily"
        private const val KEY_APP_LANG = "key_app_lang"

        private const val NOTIF_ID_MEDIA = 1001
        private const val NOTIF_ID_CHAT = 1002
        private const val NOTIF_ID_DAILY = 1003
        private const val NOTIF_ID_TEST = 1004
    }

    init {
        createNotificationChannels()
    }

    fun setLanguage(langCode: String) {
        val normalized = AppLanguage.fromCode(langCode).code
        if (prefs.getString(KEY_APP_LANG, "ar") != normalized) {
            prefs.edit().putString(KEY_APP_LANG, normalized).apply()
            createNotificationChannels()
        }
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val s = strings

            // 1. Channel for Connection & System Alerts
            val mediaChannel = NotificationChannel(
                CHANNEL_AI_MEDIA,
                s.notifChannelMediaName,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = s.notifChannelMediaDesc
                enableLights(true)
                enableVibration(true)
            }

            // 2. Channel for AI Chat responses
            val chatChannel = NotificationChannel(
                CHANNEL_CHAT_RESPONSES,
                s.notifChannelChatName,
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = s.notifChannelChatDesc
                enableLights(true)
            }

            // 3. Channel for Daily AI Inspiration & Tips
            val tipsChannel = NotificationChannel(
                CHANNEL_DAILY_TIPS,
                s.notifChannelTipsName,
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = s.notifChannelTipsDesc
            }

            notificationManager.createNotificationChannels(
                listOf(mediaChannel, chatChannel, tipsChannel)
            )
        }
    }

    fun hasNotificationPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ActivityCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            NotificationManagerCompat.from(context).areNotificationsEnabled()
        }
    }

    // Preferences
    var isNotificationsEnabled: Boolean
        get() = prefs.getBoolean(KEY_NOTIF_ENABLED, true)
        set(value) = prefs.edit().putBoolean(KEY_NOTIF_ENABLED, value).apply()

    var isMediaNotificationsEnabled: Boolean
        get() = prefs.getBoolean(KEY_NOTIF_MEDIA, true)
        set(value) = prefs.edit().putBoolean(KEY_NOTIF_MEDIA, value).apply()

    var isChatNotificationsEnabled: Boolean
        get() = prefs.getBoolean(KEY_NOTIF_CHAT, true)
        set(value) = prefs.edit().putBoolean(KEY_NOTIF_CHAT, value).apply()

    var isDailyTipsEnabled: Boolean
        get() = prefs.getBoolean(KEY_NOTIF_DAILY, true)
        set(value) = prefs.edit().putBoolean(KEY_NOTIF_DAILY, value).apply()

    private fun createLaunchIntent(extraKey: String? = null, extraValue: String? = null): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            if (extraKey != null && extraValue != null) {
                putExtra(extraKey, extraValue)
            }
        }
        return PendingIntent.getActivity(
            context,
            System.currentTimeMillis().toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    /**
     * Notification when AI Image generation completes
     */
    fun showAiImageReadyNotification(prompt: String, imageUri: String?) {
        if (!isNotificationsEnabled || !isMediaNotificationsEnabled || !hasNotificationPermission()) return
        val s = strings

        val title = s.notifImageReadyTitle
        val snippet = if (prompt.length > 45) prompt.take(42) + "..." else prompt
        val contentText = s.notifImageReadyShort(snippet)
        val bigText = s.notifImageReadyBig(prompt)

        val builder = NotificationCompat.Builder(context, CHANNEL_AI_MEDIA)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(contentText)
            .setStyle(NotificationCompat.BigTextStyle().bigText(bigText))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(createLaunchIntent("open_image", imageUri))

        // Attach large picture if available from cache file
        try {
            if (imageUri != null && imageUri.startsWith("file://")) {
                val file = File(Uri.parse(imageUri).path ?: "")
                if (file.exists()) {
                    val bitmap = BitmapFactory.decodeFile(file.absolutePath)
                    if (bitmap != null) {
                        builder.setLargeIcon(bitmap)
                        builder.setStyle(
                            NotificationCompat.BigPictureStyle()
                                .bigPicture(bitmap)
                                .setBigContentTitle(title)
                                .setSummaryText(snippet)
                        )
                    }
                }
            }
        } catch (_: Exception) {}

        try {
            NotificationManagerCompat.from(context).notify(NOTIF_ID_MEDIA, builder.build())
        } catch (_: SecurityException) {}
    }

    /**
     * Notification when AI Video generation completes
     */
    fun showAiVideoReadyNotification(prompt: String, videoUri: String?) {
        if (!isNotificationsEnabled || !isMediaNotificationsEnabled || !hasNotificationPermission()) return
        val s = strings

        val title = s.notifVideoReadyTitle
        val snippet = if (prompt.length > 45) prompt.take(42) + "..." else prompt
        val contentText = s.notifVideoReadyShort(snippet)
        val bigText = s.notifVideoReadyBig(prompt)

        val builder = NotificationCompat.Builder(context, CHANNEL_AI_MEDIA)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(contentText)
            .setStyle(NotificationCompat.BigTextStyle().bigText(bigText))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(createLaunchIntent("open_video", videoUri))

        try {
            NotificationManagerCompat.from(context).notify(NOTIF_ID_MEDIA + 1, builder.build())
        } catch (_: SecurityException) {}
    }

    /**
     * Notification for new AI Chat message response
     */
    fun showAiResponseNotification(title: String, replySnippet: String, convId: Long? = null) {
        if (!isNotificationsEnabled || !isChatNotificationsEnabled || !hasNotificationPermission()) return

        val cleanSnippet = replySnippet.replace(Regex("[#*_`]"), "").trim()
        val shortSnippet = if (cleanSnippet.length > 70) cleanSnippet.take(67) + "..." else cleanSnippet
        val appIcon = getAppIconBitmap()

        val builder = NotificationCompat.Builder(context, CHANNEL_CHAT_RESPONSES)
            .setSmallIcon(R.drawable.ic_notification)
            .apply {
                if (appIcon != null) setLargeIcon(appIcon)
            }
            .setContentTitle("✨ Chat Flash: $title")
            .setContentText(shortSnippet)
            .setStyle(NotificationCompat.BigTextStyle().bigText(cleanSnippet))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(createLaunchIntent("open_conv_id", convId?.toString()))

        try {
            NotificationManagerCompat.from(context).notify(NOTIF_ID_CHAT, builder.build())
        } catch (_: SecurityException) {}
    }

    /**
     * Notification for daily inspiration / creative tip
     */
    fun showDailyInspirationNotification(tipTitle: String, tipBody: String) {
        if (!isNotificationsEnabled || !isDailyTipsEnabled || !hasNotificationPermission()) return
        val s = strings

        val appIcon = getAppIconBitmap()
        val titleText = s.notifDailyTipTitle(tipTitle)
        val bigText = s.notifDailyTipBig(tipBody)
        val builder = NotificationCompat.Builder(context, CHANNEL_DAILY_TIPS)
            .setSmallIcon(R.drawable.ic_notification)
            .apply {
                if (appIcon != null) setLargeIcon(appIcon)
            }
            .setContentTitle(titleText)
            .setContentText(tipBody)
            .setStyle(NotificationCompat.BigTextStyle().bigText(bigText))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(createLaunchIntent("daily_tip", tipTitle))

        try {
            NotificationManagerCompat.from(context).notify(NOTIF_ID_DAILY, builder.build())
        } catch (_: SecurityException) {}
    }

    /**
     * Dispatches an immediate test notification so the user can verify notifications work on device
     */
    fun showTestNotification(): Boolean {
        if (!hasNotificationPermission()) return false
        val s = strings

        val title = s.notifTestPushTitle
        val text = s.notifTestPushShort
        val bigText = s.notifTestPushBig

        val builder = NotificationCompat.Builder(context, CHANNEL_AI_MEDIA)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(bigText))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(createLaunchIntent())

        return try {
            NotificationManagerCompat.from(context).notify(NOTIF_ID_TEST, builder.build())
            true
        } catch (e: SecurityException) {
            false
        }
    }

    /**
     * Security notification when user signs in with Google / Email
     */
    fun showLoginConfirmationNotification(email: String, displayName: String) {
        if (!hasNotificationPermission()) return
        val s = strings

        val title = s.notifLoginTitle
        val text = s.notifLoginShort(displayName, email)
        val bigText = s.notifLoginBig(displayName, email)

        val builder = NotificationCompat.Builder(context, CHANNEL_CHAT_RESPONSES)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(bigText))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(createLaunchIntent("login_confirm", email))

        try {
            NotificationManagerCompat.from(context).notify(1005, builder.build())
        } catch (_: SecurityException) {}
    }

    /**
     * Extracts the application icon as a Bitmap, handling AdaptiveIconDrawable and standard drawables.
     */
     fun getAppIconBitmap(): Bitmap? {
         return try {
             val drawable = context.packageManager.getApplicationIcon(context.packageName)
             if (drawable is BitmapDrawable) {
                 drawable.bitmap
             } else {
                 val width = if (drawable.intrinsicWidth > 0) drawable.intrinsicWidth else 256
                 val height = if (drawable.intrinsicHeight > 0) drawable.intrinsicHeight else 256
                 val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
                 val canvas = Canvas(bitmap)
                 drawable.setBounds(0, 0, canvas.width, canvas.height)
                 drawable.draw(canvas)
                 bitmap
             }
         } catch (_: Exception) {
             try {
                 BitmapFactory.decodeResource(context.resources, R.mipmap.ic_launcher)
             } catch (_: Exception) {
                 null
             }
         }
     }

    /**
     * Notification when Internet connection is restored with App Icon
     */
    fun showInternetRestoredNotification() {
        if (!hasNotificationPermission()) return
        val s = strings

        val appIconBitmap = getAppIconBitmap()
        val title = "Chat Flash ⚡"
        val message = s.notifInternetBackShort
        val bigFallback = s.notifInternetBackBig(message)

        val builder = NotificationCompat.Builder(context, CHANNEL_CHAT_RESPONSES)
            .setSmallIcon(R.drawable.ic_notification)
            .apply {
                if (appIconBitmap != null) {
                    setLargeIcon(appIconBitmap)
                    setStyle(
                        NotificationCompat.BigPictureStyle()
                            .bigPicture(appIconBitmap)
                            .setBigContentTitle(title)
                            .setSummaryText(message)
                    )
                } else {
                    setStyle(NotificationCompat.BigTextStyle().bigText(bigFallback))
                }
            }
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(createLaunchIntent("internet_restored", "online"))

        try {
            NotificationManagerCompat.from(context).notify(1006, builder.build())
        } catch (_: SecurityException) {}
    }
}
