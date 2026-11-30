package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.CompassCalibration
import androidx.compose.material.icons.filled.Grain
import androidx.compose.material.icons.filled.Opacity
import androidx.compose.material.icons.filled.Router
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Water
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.i18n.AgroStrings
import com.example.core.i18n.DataSourceMode
import com.example.data.model.SensorReading
import com.example.data.model.SensorStatus
import com.example.data.model.SensorType

fun SensorType.localizedTitle(s: AgroStrings): String = when (this) {
    SensorType.TEMPERATURE -> s.sensorTemp
    SensorType.HUMIDITY -> s.sensorHumidity
    SensorType.SOIL_MOISTURE -> s.sensorSoilMoisture
    SensorType.SOIL_TEMPERATURE -> s.sensorSoilTemp
    SensorType.RAINFALL -> s.sensorRainfall
    SensorType.ATMOSPHERIC_PRESSURE -> s.sensorPressure
    SensorType.WATER_LEVEL -> s.sensorWaterLevel
    SensorType.WATER_FLOW -> s.sensorWaterFlow
    SensorType.LIGHT_INTENSITY -> s.sensorLight
    SensorType.LORA_SIGNAL -> s.sensorLoraSignal
}

fun SensorType.icon(): ImageVector = when (this) {
    SensorType.TEMPERATURE -> Icons.Default.Thermostat
    SensorType.HUMIDITY -> Icons.Default.Opacity
    SensorType.SOIL_MOISTURE -> Icons.Default.WaterDrop
    SensorType.SOIL_TEMPERATURE -> Icons.Default.Grain
    SensorType.RAINFALL -> Icons.Default.Water
    SensorType.ATMOSPHERIC_PRESSURE -> Icons.Default.Air
    SensorType.WATER_LEVEL -> Icons.Default.CompassCalibration
    SensorType.WATER_FLOW -> Icons.Default.Bolt
    SensorType.LIGHT_INTENSITY -> Icons.Default.WbSunny
    SensorType.LORA_SIGNAL -> Icons.Default.Router
}

@Composable
fun DataSourceBanner(
    mode: DataSourceMode,
    strings: AgroStrings,
    gatewayNote: String?,
    onSwitchMode: (DataSourceMode) -> Unit,
    modifier: Modifier = Modifier
) {
    val isDemo = mode == DataSourceMode.DEMO_SAMPLE
    val containerColor = if (isDemo) {
        MaterialTheme.colorScheme.tertiaryContainer
    } else {
        MaterialTheme.colorScheme.primaryContainer
    }
    val contentColor = if (isDemo) {
        MaterialTheme.colorScheme.onTertiaryContainer
    } else {
        MaterialTheme.colorScheme.onPrimaryContainer
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        shape = MaterialTheme.shapes.medium
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = if (isDemo) Icons.Default.Sensors else Icons.Default.Router,
                        contentDescription = null,
                        tint = contentColor,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (isDemo) strings.demoModeBadge else strings.liveGatewayBadge,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = contentColor
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(
                        selected = isDemo,
                        onClick = { onSwitchMode(DataSourceMode.DEMO_SAMPLE) },
                        label = { Text(strings.switchToDemo, maxLines = 1) },
                        modifier = Modifier.testTag("mode_demo_chip")
                    )
                    FilterChip(
                        selected = !isDemo,
                        onClick = { onSwitchMode(DataSourceMode.LIVE_GATEWAY) },
                        label = { Text(strings.switchToLive, maxLines = 1) },
                        modifier = Modifier.testTag("mode_live_chip")
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = when {
                    isDemo -> strings.demoModeExplanation
                    !gatewayNote.isNullOrBlank() -> gatewayNote
                    else -> strings.liveDisconnectedExplanation
                },
                style = MaterialTheme.typography.bodyMedium,
                color = contentColor
            )
        }
    }
}

@Composable
fun SensorStatusBadge(status: SensorStatus, strings: AgroStrings) {
    val (label, bg, fg) = when (status) {
        SensorStatus.NORMAL -> Triple(
            strings.statusNormal,
            MaterialTheme.colorScheme.primaryContainer,
            MaterialTheme.colorScheme.onPrimaryContainer
        )
        SensorStatus.LOW -> Triple(
            strings.statusLow,
            MaterialTheme.colorScheme.tertiaryContainer,
            MaterialTheme.colorScheme.onTertiaryContainer
        )
        SensorStatus.HIGH -> Triple(
            strings.statusHigh,
            MaterialTheme.colorScheme.errorContainer,
            MaterialTheme.colorScheme.onErrorContainer
        )
        SensorStatus.UNAVAILABLE -> Triple(
            strings.statusOffline,
            MaterialTheme.colorScheme.surfaceVariant,
            MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
    Surface(
        color = bg,
        shape = RoundedCornerShape(50)
    ) {
        Text(
            text = label,
            color = fg,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun SensorWidgetCard(
    reading: SensorReading,
    strings: AgroStrings,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val accent = when (reading.status) {
        SensorStatus.NORMAL -> MaterialTheme.colorScheme.primary
        SensorStatus.LOW -> MaterialTheme.colorScheme.tertiary
        SensorStatus.HIGH -> MaterialTheme.colorScheme.error
        SensorStatus.UNAVAILABLE -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.medium),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = MaterialTheme.shapes.medium
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(accent.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (reading.connected) reading.type.icon() else Icons.Default.CloudOff,
                        contentDescription = reading.type.localizedTitle(strings),
                        tint = accent,
                        modifier = Modifier.size(22.dp)
                    )
                }
                SensorStatusBadge(status = reading.status, strings = strings)
            }

            Spacer(Modifier.height(10.dp))

            Text(
                text = reading.type.localizedTitle(strings),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(Modifier.height(4.dp))

            Row(verticalAlignment = Alignment.Bottom) {
                val formatted = reading.value?.let {
                    if (reading.type == SensorType.LIGHT_INTENSITY || reading.type == SensorType.ATMOSPHERIC_PRESSURE || reading.type == SensorType.LORA_SIGNAL) {
                        it.toInt().toString()
                    } else {
                        String.format("%.1f", it)
                    }
                } ?: "--"
                Text(
                    text = formatted,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = if (reading.connected) reading.unit else strings.unavailableLabel,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 3.dp)
                )
            }

            Spacer(Modifier.height(8.dp))

            if (reading.history24h.size >= 2) {
                AgroSparklineChart(
                    points = reading.history24h,
                    lineColor = accent,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(38.dp)
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(38.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Text(
                        text = strings.unavailableLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(Modifier.height(6.dp))
            Text(
                text = "${strings.lastUpdated}: ${reading.lastUpdatedLabel}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun AgroSparklineChart(
    points: List<Float>,
    lineColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        if (points.size < 2) return@Canvas
        val minVal = points.minOrNull() ?: 0f
        val maxVal = points.maxOrNull() ?: 1f
        val range = (maxVal - minVal).takeIf { it > 0.001f } ?: 1f

        val stepX = size.width / (points.size - 1).coerceAtLeast(1)
        val path = Path()
        val fillPath = Path()

        points.forEachIndexed { index, value ->
            val x = index * stepX
            val normalizedY = (value - minVal) / range
            val y = size.height - (normalizedY * (size.height * 0.8f) + size.height * 0.1f)
            if (index == 0) {
                path.moveTo(x, y)
                fillPath.moveTo(x, size.height)
                fillPath.lineTo(x, y)
            } else {
                path.lineTo(x, y)
                fillPath.lineTo(x, y)
            }
        }
        fillPath.lineTo(size.width, size.height)
        fillPath.close()

        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(lineColor.copy(alpha = 0.28f), lineColor.copy(alpha = 0.02f))
            )
        )
        drawPath(
            path = path,
            color = lineColor,
            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
        )
    }
}

@Composable
fun AgroBarChart(
    values: List<Float>,
    labels: List<String>,
    barColor: Color,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
        ) {
            if (values.isEmpty()) return@Canvas
            val maxVal = (values.maxOrNull() ?: 1f).coerceAtLeast(1f)
            val slotWidth = size.width / values.size
            val barWidth = slotWidth * 0.56f

            values.forEachIndexed { idx, v ->
                val ratio = (v / maxVal).coerceIn(0.03f, 1f)
                val barHeight = size.height * ratio
                val left = idx * slotWidth + (slotWidth - barWidth) / 2f
                val top = size.height - barHeight
                drawRoundRect(
                    color = barColor,
                    topLeft = Offset(left, top),
                    size = Size(barWidth, barHeight)
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            labels.forEach { label ->
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        if (actionLabel != null && onActionClick != null) {
            TextButton(onClick = onActionClick) {
                Text(actionLabel)
            }
        }
    }
}
