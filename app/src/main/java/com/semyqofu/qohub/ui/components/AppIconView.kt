package com.semyqofu.qohub.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.decode.SvgDecoder
import coil.request.ImageRequest
import com.semyqofu.qohub.data.model.StoreApp

@Composable
fun AppIconView(
    app: StoreApp,
    size: Dp = 56.dp,
    cornerRadius: Dp = (size * 0.28f),
    fallbackIcon: ImageVector? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val accentColor = remember(app.accentHex) {
        app.accentHex?.let { Color(it) } ?: Color(0xFF4C4AD8)
    }
    var loadFailed by remember(app.iconUrl) { mutableStateOf(false) }

    Surface(
        modifier = modifier.size(size),
        shape = RoundedCornerShape(cornerRadius),
        color = MaterialTheme.colorScheme.surfaceContainerHighest,
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
        )
    ) {
        if (!app.iconUrl.isNullOrBlank() && !loadFailed) {
            val request = remember(app.iconUrl, context) {
                ImageRequest.Builder(context)
                    .data(app.iconUrl)
                    .decoderFactory(SvgDecoder.Factory())
                    .crossfade(true)
                    .build()
            }
            AsyncImage(
                model = request,
                contentDescription = app.displayName,
                contentScale = ContentScale.Crop,
                onError = { loadFailed = true },
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                accentColor,
                                accentColor.copy(alpha = 0.72f)
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (fallbackIcon != null) {
                    Icon(
                        imageVector = fallbackIcon,
                        contentDescription = app.displayName,
                        tint = Color.White,
                        modifier = Modifier.size(size * 0.48f)
                    )
                } else {
                    val initials = remember(app.displayName) {
                        app.displayName
                            .split(' ', '-', '_')
                            .filter { it.isNotBlank() }
                            .take(2)
                            .joinToString("") { it.first().uppercase() }
                            .ifBlank { "?" }
                    }
                    Text(
                        text = initials,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = (size.value * 0.34f).sp,
                        modifier = Modifier.padding(2.dp)
                    )
                }
            }
        }
    }
}
