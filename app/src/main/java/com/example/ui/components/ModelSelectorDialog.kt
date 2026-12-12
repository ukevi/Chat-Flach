package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.localization.AppStrings
import com.example.localization.LocalAppStrings
import com.example.ui.theme.GeminiBlue
import com.example.ui.theme.GeminiPurple

data class GeminiModelInfo(
    val id: String,
    val name: String,
    val description: String,
    val badge: String,
    val icon: ImageVector
) {
    fun localizedDescription(strings: AppStrings): String = when (id) {
        "gemini-3.8-flash" -> strings.modelFlashDesc
        "gemini-omni-1.2-flash" -> strings.modelOmniDesc
        "gemini-4-argon" -> strings.modelArgonDesc
        "gemini-3.5-flash-lite" -> strings.modelLiteDesc
        "magic-hour-ai-image" -> strings.modelImageDesc
        "magic-hour-text-to-video" -> strings.modelVideoDesc
        else -> description
    }

    fun localizedBadge(strings: AppStrings): String = when (id) {
        "gemini-3.8-flash" -> strings.modelFlashBadge
        "gemini-omni-1.2-flash" -> strings.modelOmniBadge
        "gemini-4-argon" -> strings.modelArgonBadge
        "gemini-3.5-flash-lite" -> strings.modelLiteBadge
        "magic-hour-ai-image" -> strings.modelImageBadge
        "magic-hour-text-to-video" -> strings.modelVideoBadge
        else -> badge
    }
}

val availableModels = listOf(
    GeminiModelInfo(
        id = "gemini-3.8-flash",
        name = "Chat Flash 3.8",
        description = "النموذج الأحدث والأسرع للأسئلة، التلخيص، تحليل الصور والفيديو، والمهام اليومية",
        badge = "موصى به",
        icon = Icons.Default.AutoAwesome
    ),
    GeminiModelInfo(
        id = "gemini-omni-1.2-flash",
        name = "Gemini Omni 1.2 Flash",
        description = "توليد وتعديل الفيديو بالصوت المتزامن والمحادثة المتعددة عبر Gemini Omni 1.2 Flash",
        badge = "Omni 1.2",
        icon = Icons.Default.Movie
    ),
    GeminiModelInfo(
        id = "gemini-4-argon",
        name = "Chat Flash Argon 4",
        description = "أقوى نموذج للاستدلال المتقدم وحل البرمجيات والرياضيات المعقدة",
        badge = "استدلال متقدم",
        icon = Icons.Default.Code
    ),
    GeminiModelInfo(
        id = "gemini-3.5-flash-lite",
        name = "Chat Flash Lite",
        description = "فائق السرعة والاستجابة للمحادثات السريعة والمهام الخفيفة",
        badge = "سريع جداً",
        icon = Icons.Default.Image
    ),
    GeminiModelInfo(
        id = "magic-hour-ai-image",
        name = "Chat Flash Image",
        description = "توليد الصور الواقعية والرسومات الإبداعية من النصوص",
        badge = "صور AI",
        icon = Icons.Default.Palette
    ),
    GeminiModelInfo(
        id = "magic-hour-text-to-video",
        name = "Chat Flash Video",
        description = "توليد مقاطع الفيديو من النصوص بالذكاء الاصطناعي",
        badge = "فيديو AI",
        icon = Icons.Default.Movie
    )
)

@Composable
fun ModelSelectorDialog(
    selectedModelId: String,
    onModelSelected: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GeminiSparkleIcon(size = 22.dp)
                Text(
                    text = strings.chooseModelTitle,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            }
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                for (model in availableModels) {
                    val isSelected = model.id == selectedModelId

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                onModelSelected(model.id)
                                onDismiss()
                            }
                            .testTag("model_card_${model.id}"),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                            }
                        ),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isSelected) GeminiPurple.copy(alpha = 0.2f)
                                        else MaterialTheme.colorScheme.surface
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = model.icon,
                                    contentDescription = null,
                                    tint = if (isSelected) GeminiPurple else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(22.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = model.name,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )

                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = if (isSelected) GeminiBlue.copy(alpha = 0.15f) else Color.Gray.copy(alpha = 0.15f)
                                    ) {
                                        Text(
                                            text = model.localizedBadge(strings),
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (isSelected) GeminiBlue else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(2.dp))

                                Text(
                                    text = model.localizedDescription(strings),
                                    fontSize = 12.sp,
                                    lineHeight = 16.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = strings.modelSelectedDesc,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("model_dialog_close")
            ) {
                Text(strings.close)
            }
        }
    )
}
