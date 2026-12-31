package com.da.golink.camera.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.sp
import com.da.golink.camera.model.Body
import com.da.golink.camera.model.CameraUiState
import com.da.golink.camera.model.LinkMode
import com.da.golink.shared.ui.Amber
import com.da.golink.shared.ui.LinkTheme
import com.da.golink.shared.ui.Snow

/** 相册显示机身和状态，拍摄时沿左侧收为圆形设备入口。 */
@Composable
internal fun CameraHeader(
    state: CameraUiState,
    compact: Boolean,
    visible: Boolean,
    topInset: Dp = 0.dp,
    open: () -> Unit,
) {
    val body = state.current
    AnimatedContent(
        targetState = if (visible) compact else null,
        contentAlignment = Alignment.CenterStart,
        transitionSpec = {
            val pivot = TransformOrigin(0f, 0.5f)
            (fadeIn(tween(160, 75)) + scaleIn(tween(230), initialScale = 0.68f, transformOrigin = pivot))
                .togetherWith(fadeOut(tween(120)) + scaleOut(tween(175), targetScale = 0.48f, transformOrigin = pivot))
                .using(SizeTransform { _, _ -> tween(245) })
        },
        label = "相机入口收放",
    ) { small ->
        when (small) {
            null -> Spacer(Modifier.size(0.dp))
            true -> Box(
                Modifier.padding(start = 14.dp, top = topInset + 8.dp, bottom = 10.dp)
                    .size(48.dp).clip(RoundedCornerShape(15.dp)).background(Color(0xFF343434))
                    .border(1.dp, Snow.copy(alpha = 0.16f), RoundedCornerShape(15.dp))
                    .clickable(role = Role.Button, onClick = open)
                    .semantics { contentDescription = "管理相机" },
                contentAlignment = Alignment.Center,
            ) {
                CameraArt(body ?: Body.Z8, Modifier.size(39.dp, 31.dp))
                if (body != null) {
                    Box(Modifier.align(Alignment.BottomCenter).padding(bottom = 5.dp)
                        .size(5.dp).background(Amber, CircleShape))
                }
            }
            false -> Column(
                Modifier.padding(start = 10.dp, top = topInset + 10.dp, bottom = 6.dp)
                    .clip(RoundedCornerShape(16.dp)).clickable(role = Role.Button, onClick = open)
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                AnimatedContent(body, label = "相册机型") { model ->
                    Text(model?.title ?: "连接相机", fontWeight = FontWeight.Bold,
                        fontSize = 35.sp, lineHeight = 42.sp, letterSpacing = (-1).sp)
                }
                if (body != null) {
                    Crossfade(state.channel, animationSpec = tween(180), label = "连接图标") { mode ->
                        val tint = MaterialTheme.colorScheme.onSurfaceVariant
                        Canvas(Modifier.size(71.dp, 22.dp).semantics {
                            contentDescription = "电量 ${body.battery}%，${mode.label}"
                        }) {
                            val unit = size.height / 22f
                            withTransform({ scale(unit, unit, Offset.Zero) }) {
                                val line = Stroke(1.6f, cap = StrokeCap.Round)
                                drawRoundRect(tint, Offset(1f, 4f), Size(26f, 14f),
                                    CornerRadius(4f), style = line)
                                drawRoundRect(tint, Offset(29f, 8f), Size(2f, 6f),
                                    CornerRadius(1f))
                                drawRoundRect(tint, Offset(3.5f, 6.5f),
                                    Size(21f * body.battery / 100f, 9f), CornerRadius(2f))
                                drawLine(tint.copy(alpha = 0.4f), Offset(40f, 5f),
                                    Offset(40f, 17f), 1f)
                                drawContext.transform.translate(60f, 11f)
                                when (mode) {
                                    LinkMode.AP -> {
                                        drawCircle(tint, 2.3f, Offset.Zero)
                                        for (r in listOf(6f, 10f)) {
                                            for (angle in listOf(-55f, 125f)) {
                                                drawArc(tint, angle, 110f, false, Offset(-r, -r),
                                                    Size(2 * r, 2 * r), style = line)
                                            }
                                        }
                                    }
                                    LinkMode.STA -> {
                                        drawCircle(tint, 1.9f, Offset(0f, 7f))
                                        for (r in listOf(5.5f, 10f, 14.5f)) {
                                            drawArc(tint, 228f, 84f, false, Offset(-r, 7f - r),
                                                Size(2 * r, 2 * r), style = line)
                                        }
                                    }
                                    LinkMode.USB -> {
                                        val pins = Path().apply {
                                            moveTo(0f, 8f)
                                            lineTo(0f, -9f)
                                            moveTo(-2.5f, -6f)
                                            lineTo(0f, -9f)
                                            lineTo(2.5f, -6f)
                                            moveTo(0f, 5f)
                                            lineTo(-6f, 1f)
                                            lineTo(-6f, -3f)
                                            moveTo(0f, 2f)
                                            lineTo(6f, -2f)
                                            lineTo(6f, -5f)
                                        }
                                        drawPath(pins, tint, style = line)
                                        drawCircle(tint, 2f, Offset(0f, 8f))
                                        drawCircle(tint, 1.8f, Offset(-6f, -3f))
                                        drawRect(tint, Offset(4.3f, -6.7f), Size(3.4f, 3.4f))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview
@Composable
private fun CameraHeaderPreview() {
    LinkTheme(false) {
        Column {
            LinkMode.entries.forEach { CameraHeader(CameraUiState(channel = it), false, true) {} }
            CameraHeader(CameraUiState(), true, true) {}
        }
    }
}
