package com.voleitech.ui.roster

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.voleitech.domain.model.Player
import com.voleitech.domain.model.PlayerPosition
import com.voleitech.ui.theme.VoleiTechTheme
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

data class RadarChartData(
    val attack: Float,
    val block: Float,
    val reception: Float,
    val serve: Float,
    val defense: Float,
    val setting: Float
) {
    companion object {
        fun fromPlayer(player: Player) = RadarChartData(
            attack = player.attackRating / 10f,
            block = player.blockRating / 10f,
            reception = player.receptionRating / 10f,
            serve = player.serveRating / 10f,
            defense = player.defenseRating / 10f,
            setting = player.settingRating / 10f
        )
    }
}

@Composable
fun RadarChart(
    data: RadarChartData,
    modifier: Modifier = Modifier,
    primaryColor: Color = MaterialTheme.colorScheme.primary,
    gridColor: Color = MaterialTheme.colorScheme.outlineVariant
) {
    Canvas(modifier = modifier) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val radius = minOf(size.width, size.height) / 2f * 0.75f
        val values = listOf(data.attack, data.block, data.reception, data.serve, data.defense, data.setting)
        // Angulos comecam no topo (-90 graus) e vao no sentido horario
        val angles = (0 until 6).map { i -> (i * 60f - 90f).toRad() }

        drawGridRings(center, radius, angles, gridColor)
        drawAxes(center, radius, angles, gridColor)
        drawDataPolygon(center, radius, values, angles, primaryColor)
    }
}

private fun DrawScope.drawGridRings(
    center: Offset,
    radius: Float,
    angles: List<Float>,
    color: Color
) {
    for (ring in 1..5) {
        val ringRadius = radius * ring / 5f
        val path = Path()
        angles.forEachIndexed { i, angle ->
            val point = center + Offset(ringRadius * cos(angle), ringRadius * sin(angle))
            if (i == 0) path.moveTo(point.x, point.y) else path.lineTo(point.x, point.y)
        }
        path.close()
        drawPath(path, color = color, style = Stroke(width = 1.dp.toPx()))
    }
}

private fun DrawScope.drawAxes(center: Offset, radius: Float, angles: List<Float>, color: Color) {
    angles.forEach { angle ->
        drawLine(
            color = color,
            start = center,
            end = center + Offset(radius * cos(angle), radius * sin(angle)),
            strokeWidth = 1.dp.toPx()
        )
    }
}

private fun DrawScope.drawDataPolygon(
    center: Offset,
    radius: Float,
    values: List<Float>,
    angles: List<Float>,
    color: Color
) {
    val path = Path()
    angles.forEachIndexed { i, angle ->
        val r = radius * values[i].coerceIn(0f, 1f)
        val point = center + Offset(r * cos(angle), r * sin(angle))
        if (i == 0) path.moveTo(point.x, point.y) else path.lineTo(point.x, point.y)
    }
    path.close()
    drawPath(path, color = color.copy(alpha = 0.25f))
    drawPath(path, color = color, style = Stroke(width = 2.dp.toPx()))
}

private fun Float.toRad(): Float = (this * PI / 180).toFloat()

@Preview(showBackground = true)
@Composable
private fun RadarChartPreview() {
    VoleiTechTheme {
        RadarChart(
            data = RadarChartData(
                attack = 0.9f, block = 0.7f, reception = 0.5f,
                serve = 0.8f, defense = 0.4f, setting = 0.3f
            ),
            modifier = Modifier.size(200.dp)
        )
    }
}
