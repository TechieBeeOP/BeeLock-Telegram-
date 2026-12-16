package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Android
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.InsertDriveFile
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.VideoFile
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.LocalBeeLockVisualConfig
import com.example.ui.theme.SurfaceStyle

enum class FileCategory {
    IMAGE, VIDEO, AUDIO, DOCUMENT, CODE, ARCHIVE, APK, FONT, OTHER
}

@Composable
fun BeeLockLogoAvatar(
    size: Dp = 40.dp,
    showBadge: Boolean = false,
    badgeColor: Color = MaterialTheme.colorScheme.primary,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.size(size)) {
        Image(
            painter = painterResource(id = R.drawable.beelock_logo),
            contentDescription = "BeeLock Mascot Logo",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .border(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f), CircleShape)
        )
        if (showBadge) {
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .align(Alignment.BottomEnd)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(2.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(badgeColor)
                )
            }
        }
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(22.dp),
    onClick: (() -> Unit)? = null,
    containerColor: Color? = null,
    contentPadding: Dp = 16.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val visualConfig = LocalBeeLockVisualConfig.current
    val isLiquid = visualConfig.surfaceStyle == SurfaceStyle.LIQUID_GLASS
    val baseBg = containerColor ?: if (isLiquid) {
        if (visualConfig.isDark) {
            MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.84f)
        } else {
            MaterialTheme.colorScheme.surface.copy(alpha = 0.88f)
        }
    } else {
        MaterialTheme.colorScheme.surface
    }

    val borderBrush = if (isLiquid) {
        Brush.linearGradient(
            colors = if (visualConfig.isDark) {
                listOf(
                    Color.White.copy(alpha = 0.18f),
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                    Color.White.copy(alpha = 0.06f)
                )
            } else {
                listOf(
                    Color.White.copy(alpha = 0.92f),
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.18f),
                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
                )
            }
        )
    } else {
        Brush.linearGradient(
            listOf(
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f),
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)
            )
        )
    }

    val cardModifier = modifier
        .shadow(
            elevation = if (isLiquid) 6.dp else 2.dp,
            shape = shape,
            ambientColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
            spotColor = Color.Black.copy(alpha = 0.08f)
        )
        .clip(shape)
        .background(baseBg)
        .border(BorderStroke(1.dp, borderBrush), shape)
        .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)

    Column(
        modifier = cardModifier.padding(contentPadding),
        content = content
    )
}

@Composable
fun HeroPrimaryCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(26.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val visualConfig = LocalBeeLockVisualConfig.current
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val gradient = Brush.linearGradient(
        colors = listOf(primary, secondary)
    )
    val borderColor = if (visualConfig.surfaceStyle == SurfaceStyle.LIQUID_GLASS) {
        Color.White.copy(alpha = 0.35f)
    } else {
        Color.Transparent
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 10.dp,
                shape = shape,
                ambientColor = primary.copy(alpha = 0.3f),
                spotColor = primary.copy(alpha = 0.25f)
            )
            .clip(shape)
            .background(gradient)
            .border(1.dp, borderColor, shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(20.dp),
        content = content
    )
}

@Composable
fun FileTypeBadge(
    fileName: String,
    isDirectory: Boolean = false,
    category: FileCategory? = null,
    size: Dp = 44.dp
) {
    val resolved = category ?: inferCategory(fileName)
    val (bg, tint, label) = when {
        isDirectory -> Triple(
            MaterialTheme.colorScheme.primaryContainer,
            MaterialTheme.colorScheme.primary,
            null
        )
        resolved == FileCategory.CODE -> Triple(Color(0xFFEDE9FE), Color(0xFF6D28D9), "<>")
        resolved == FileCategory.DOCUMENT && fileName.endsWith(".pdf", true) -> Triple(
            Color(0xFFFEE2E2), Color(0xFFDC2626), "PDF"
        )
        resolved == FileCategory.APK -> Triple(Color(0xFFDCFCE7), Color(0xFF15803D), "APK")
        resolved == FileCategory.ARCHIVE -> Triple(Color(0xFFFEF3C7), Color(0xFFB45309), "ZIP")
        resolved == FileCategory.FONT -> Triple(Color(0xFFE0F2FE), Color(0xFF0369A1), "Aa")
        resolved == FileCategory.IMAGE -> Triple(Color(0xFFFCE7F3), Color(0xFFBE185D), null)
        resolved == FileCategory.VIDEO -> Triple(Color(0xFFE0E7FF), Color(0xFF4338CA), null)
        resolved == FileCategory.AUDIO -> Triple(Color(0xFFCCFBF1), Color(0xFF0F766E), null)
        else -> Triple(
            MaterialTheme.colorScheme.surfaceVariant,
            MaterialTheme.colorScheme.onSurfaceVariant,
            null
        )
    }

    Box(
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(14.dp))
            .background(bg),
        contentAlignment = Alignment.Center
    ) {
        if (label != null) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = tint
            )
        } else {
            val icon = when {
                isDirectory -> Icons.Filled.Folder
                resolved == FileCategory.IMAGE -> Icons.Filled.Image
                resolved == FileCategory.VIDEO -> Icons.Filled.VideoFile
                resolved == FileCategory.AUDIO -> Icons.Filled.AudioFile
                resolved == FileCategory.DOCUMENT -> Icons.Filled.Description
                resolved == FileCategory.CODE -> Icons.Filled.Code
                resolved == FileCategory.ARCHIVE -> Icons.Filled.Archive
                resolved == FileCategory.APK -> Icons.Filled.Android
                else -> Icons.Filled.InsertDriveFile
            }
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
fun StarToggleButton(
    isStarred: Boolean,
    onToggle: () -> Unit,
    testTag: String
) {
    IconButton(
        onClick = onToggle,
        modifier = Modifier.testTag(testTag)
    ) {
        Icon(
            imageVector = if (isStarred) Icons.Filled.Star else Icons.Outlined.StarOutline,
            contentDescription = if (isStarred) "Unstar file" else "Star file",
            tint = if (isStarred) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(22.dp)
        )
    }
}

@Composable
fun SectionHeader(
    title: String,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (actionLabel != null && onActionClick != null) {
            Surface(
                onClick = onActionClick,
                shape = RoundedCornerShape(12.dp),
                color = Color.Transparent
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                )
            }
        }
    }
}

fun inferCategory(fileName: String): FileCategory {
    val ext = fileName.substringAfterLast('.', "").lowercase()
    return when (ext) {
        "jpg", "jpeg", "png", "webp", "gif", "heic", "svg" -> FileCategory.IMAGE
        "mp4", "mkv", "mov", "avi", "webm" -> FileCategory.VIDEO
        "mp3", "wav", "flac", "aac", "ogg", "m4a" -> FileCategory.AUDIO
        "pdf", "doc", "docx", "txt", "md", "rtf", "xls", "xlsx", "csv", "ppt", "pptx" -> FileCategory.DOCUMENT
        "kt", "java", "py", "js", "ts", "json", "xml", "html", "css", "sh", "yaml", "yml" -> FileCategory.CODE
        "zip", "tar", "gz", "rar", "7z" -> FileCategory.ARCHIVE
        "apk", "aab" -> FileCategory.APK
        "ttf", "otf", "woff", "woff2" -> FileCategory.FONT
        else -> FileCategory.OTHER
    }
}

fun formatFileSize(bytes: Long): String {
    if (bytes <= 0L) return "0 B"
    val kb = bytes / 1024.0
    if (kb < 1024.0) return String.format("%.1f KB", kb)
    val mb = kb / 1024.0
    if (mb < 1024.0) return String.format("%.1f MB", mb)
    val gb = mb / 1024.0
    return String.format("%.2f GB", gb)
}

fun displayFileName(fullName: String, showExtensions: Boolean, isDirectory: Boolean): String {
    if (isDirectory || showExtensions) return fullName
    val dotIndex = fullName.lastIndexOf('.')
    return if (dotIndex > 0) fullName.substring(0, dotIndex) else fullName
}
