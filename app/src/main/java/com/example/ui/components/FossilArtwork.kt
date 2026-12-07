package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.model.FossilArtType
import com.example.model.Rarity
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun FossilIllustration(
    artType: FossilArtType,
    rarity: Rarity,
    prepared: Boolean = true,
    silhouetteOnly: Boolean = false,
    modifier: Modifier = Modifier
) {
    val bgBrush = if (silhouetteOnly) {
        Brush.radialGradient(listOf(Color(0xFF1A221E), Color(0xFF101512)))
    } else {
        Brush.radialGradient(
            listOf(
                rarity.color.copy(alpha = if (prepared) 0.28f else 0.14f),
                Color(0xFF1B231F)
            )
        )
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(bgBrush)
            .border(
                width = if (prepared && !silhouetteOnly) 1.5.dp else 1.dp,
                color = if (silhouetteOnly) Color(0xFF2D3832) else rarity.color.copy(alpha = if (prepared) 0.75f else 0.35f),
                shape = RoundedCornerShape(14.dp)
            )
            .padding(6.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stoneColor = if (silhouetteOnly) Color(0xFF252E29) else Color(0xFF39423D)
            val fossilMain = when {
                silhouetteOnly -> Color(0xFF313D37)
                prepared -> when (rarity) {
                    Rarity.MYTHIC -> Color(0xFFF5C861)
                    Rarity.EPIC -> Color(0xFFD9B4F7)
                    Rarity.RARE -> Color(0xFF9CD4F7)
                    Rarity.UNCOMMON -> Color(0xFFA7DFC1)
                    Rarity.COMMON -> Color(0xFFD9CEB8)
                }
                else -> Color(0xFFB5A992)
            }
            val fossilDetail = if (silhouetteOnly) Color(0xFF1F2723) else Color(0xFF5A4E3C)

            // Draw rock slab base
            drawRoundRect(
                color = stoneColor.copy(alpha = 0.45f),
                topLeft = Offset(size.width * 0.08f, size.height * 0.10f),
                size = Size(size.width * 0.84f, size.height * 0.80f),
                cornerRadius = CornerRadius(18f, 18f)
            )

            when (artType) {
                FossilArtType.AMMONITE_ORNATE,
                FossilArtType.AMMONITE_RIBBED,
                FossilArtType.AMMONITE_SPINY -> drawAmmonite(
                    main = fossilMain,
                    detail = fossilDetail,
                    spiny = artType == FossilArtType.AMMONITE_SPINY,
                    ornate = artType == FossilArtType.AMMONITE_ORNATE
                )
                FossilArtType.HELICOPRION_WHORL -> drawHelicoprion(fossilMain, fossilDetail)
                FossilArtType.PETALODUS_TOOTH -> drawPetalodusTooth(fossilMain, fossilDetail)
                FossilArtType.BRACHIOPOD -> drawBrachiopod(fossilMain, fossilDetail)
                FossilArtType.CRINOID -> drawCrinoid(fossilMain, fossilDetail)
                FossilArtType.BRYOZOAN -> drawBryozoan(fossilMain, fossilDetail)
                FossilArtType.FUSULINID -> drawFusulinid(fossilMain, fossilDetail)
                FossilArtType.CORAL -> drawCoral(fossilMain, fossilDetail)
                FossilArtType.DICKINSONIA -> drawDickinsonia(fossilMain, fossilDetail)
                FossilArtType.CHARNIA -> drawCharnia(fossilMain, fossilDetail)
                FossilArtType.SPRIGGINA, FossilArtType.PIKAIA -> drawSegmentedWorm(fossilMain, fossilDetail)
                FossilArtType.TRIBRACHIDIUM -> drawTribrachidium(fossilMain, fossilDetail)
                FossilArtType.KIMBERELLA, FossilArtType.WIWAXIA -> drawWiwaxiaOrKimberella(fossilMain, fossilDetail)
                FossilArtType.ANOMALOCARIS -> drawAnomalocaris(fossilMain, fossilDetail)
                FossilArtType.HALLUCIGENIA -> drawHallucigenia(fossilMain, fossilDetail)
                FossilArtType.OPABINIA -> drawOpabinia(fossilMain, fossilDetail)
                FossilArtType.TRILOBITE_SOFT, FossilArtType.HORSESHOE_CRAB -> drawTrilobite(fossilMain, fossilDetail)
                FossilArtType.EARLY_FISH -> drawFish(fossilMain, fossilDetail)
                FossilArtType.DRAGONFLY -> drawDragonfly(fossilMain, fossilDetail)
                FossilArtType.PTEROSAUR -> drawPterosaur(fossilMain, fossilDetail)
                FossilArtType.ARCHAEOPTERYX,
                FossilArtType.CONFUCIUSORNIS,
                FossilArtType.DINOSAUR_FEATHERED -> drawFeatheredVertebrate(
                    fossilMain,
                    fossilDetail,
                    isDino = artType == FossilArtType.DINOSAUR_FEATHERED
                )
            }

            // Matrix dust speckles if not yet prepared
            if (!prepared && !silhouetteOnly) {
                for (i in 0..8) {
                    val x = size.width * (0.18f + (i * 0.08f) % 0.65f)
                    val y = size.height * (0.22f + ((i * 0.17f) % 0.55f))
                    drawCircle(
                        color = Color(0xFF7B7363).copy(alpha = 0.55f),
                        radius = size.minDimension * 0.032f,
                        center = Offset(x, y)
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawAmmonite(main: Color, detail: Color, spiny: Boolean, ornate: Boolean) {
    val cx = size.width * 0.5f
    val cy = size.height * 0.5f
    val maxR = size.minDimension * 0.36f
    val path = Path()
    val turns = 2.6f
    val steps = 90
    for (i in 0..steps) {
        val t = i / steps.toFloat()
        val angle = t * turns * 2f * PI.toFloat()
        val r = maxR * (0.1f + 0.9f * t)
        val x = cx + cos(angle) * r
        val y = cy + sin(angle) * r
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        if (i % 4 == 0 && i > 12) {
            val rx = cx + cos(angle) * (r * 0.68f)
            val ry = cy + sin(angle) * (r * 0.68f)
            drawLine(detail, Offset(rx, ry), Offset(x, y), strokeWidth = if (ornate) 3f else 2f)
            if (spiny && i > 45 && i % 8 == 0) {
                val sx = cx + cos(angle) * (r * 1.15f)
                val sy = cy + sin(angle) * (r * 1.15f)
                drawLine(main, Offset(x, y), Offset(sx, sy), strokeWidth = 2.5f, cap = StrokeCap.Round)
            }
        }
    }
    drawCircle(main.copy(alpha = 0.25f), radius = maxR * 0.95f, center = Offset(cx, cy))
    drawPath(path, color = main, style = Stroke(width = size.minDimension * 0.065f, cap = StrokeCap.Round))
}

private fun DrawScope.drawHelicoprion(main: Color, detail: Color) {
    val cx = size.width * 0.5f
    val cy = size.height * 0.5f
    val maxR = size.minDimension * 0.36f
    val path = Path()
    val steps = 80
    for (i in 0..steps) {
        val t = i / steps.toFloat()
        val angle = t * 2.2f * 2f * PI.toFloat()
        val r = maxR * (0.15f + 0.85f * t)
        val x = cx + cos(angle) * r
        val y = cy + sin(angle) * r
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        if (i % 5 == 0 && i > 10) {
            val toothTip = Offset(cx + cos(angle + 0.14f) * (r + maxR * 0.22f * t), cy + sin(angle + 0.14f) * (r + maxR * 0.22f * t))
            val toothLeft = Offset(cx + cos(angle - 0.1f) * r, cy + sin(angle - 0.1f) * r)
            val toothRight = Offset(cx + cos(angle + 0.12f) * r, cy + sin(angle + 0.12f) * r)
            val tp = Path().apply {
                moveTo(toothLeft.x, toothLeft.y)
                lineTo(toothTip.x, toothTip.y)
                lineTo(toothRight.x, toothRight.y)
                close()
            }
            drawPath(tp, color = main)
        }
    }
    drawPath(path, color = detail, style = Stroke(width = 4f))
}

private fun DrawScope.drawPetalodusTooth(main: Color, detail: Color) {
    val cx = size.width * 0.5f
    val cy = size.height * 0.5f
    val w = size.width * 0.54f
    val h = size.height * 0.52f
    val crown = Path().apply {
        moveTo(cx - w * 0.5f, cy - h * 0.05f)
        quadraticTo(cx, cy - h * 0.58f, cx + w * 0.5f, cy - h * 0.05f)
        lineTo(cx + w * 0.28f, cy + h * 0.15f)
        lineTo(cx - w * 0.28f, cy + h * 0.15f)
        close()
    }
    drawPath(crown, main)
    drawLine(detail, Offset(cx - w * 0.35f, cy + h * 0.05f), Offset(cx + w * 0.35f, cy + h * 0.05f), strokeWidth = 3f)
    drawRoundRect(
        color = detail.copy(alpha = 0.8f),
        topLeft = Offset(cx - w * 0.2f, cy + h * 0.15f),
        size = Size(w * 0.4f, h * 0.32f),
        cornerRadius = CornerRadius(10f, 10f)
    )
}

private fun DrawScope.drawBrachiopod(main: Color, detail: Color) {
    val cx = size.width * 0.5f
    val cy = size.height * 0.54f
    val r = size.minDimension * 0.34f
    drawOval(
        color = main,
        topLeft = Offset(cx - r, cy - r * 0.78f),
        size = Size(r * 2f, r * 1.56f)
    )
    for (i in -4..4) {
        val endX = cx + i * r * 0.22f
        drawLine(detail, Offset(cx, cy - r * 0.65f), Offset(endX, cy + r * 0.68f), strokeWidth = 2.5f)
    }
    drawOval(
        color = detail,
        topLeft = Offset(cx - r, cy - r * 0.78f),
        size = Size(r * 2f, r * 1.56f),
        style = Stroke(width = 3f)
    )
}

private fun DrawScope.drawCrinoid(main: Color, detail: Color) {
    val cx = size.width * 0.5f
    val topY = size.height * 0.22f
    for (i in -2..2) {
        drawLine(
            color = main,
            start = Offset(cx, topY + size.height * 0.2f),
            end = Offset(cx + i * size.width * 0.1f, topY),
            strokeWidth = 4f,
            cap = StrokeCap.Round
        )
    }
    for (seg in 0..5) {
        val y = size.height * (0.44f + seg * 0.068f)
        drawRoundRect(
            color = if (seg % 2 == 0) main else main.copy(alpha = 0.8f),
            topLeft = Offset(cx - size.width * 0.1f, y),
            size = Size(size.width * 0.2f, size.height * 0.048f),
            cornerRadius = CornerRadius(6f, 6f)
        )
        drawLine(detail, Offset(cx - size.width * 0.1f, y), Offset(cx + size.width * 0.1f, y), strokeWidth = 1.5f)
    }
}

private fun DrawScope.drawBryozoan(main: Color, detail: Color) {
    val cx = size.width * 0.5f
    val by = size.height * 0.78f
    for (i in -4..4) {
        val tx = cx + i * size.width * 0.075f
        drawLine(main, Offset(cx, by), Offset(tx, size.height * 0.22f), strokeWidth = 2.5f)
    }
    for (r in 1..4) {
        val y = by - r * size.height * 0.12f
        val halfW = r * size.width * 0.085f
        drawLine(detail, Offset(cx - halfW, y), Offset(cx + halfW, y), strokeWidth = 2f)
    }
}

private fun DrawScope.drawFusulinid(main: Color, detail: Color) {
    val cx = size.width * 0.5f
    val cy = size.height * 0.5f
    for (i in -1..1) {
        val ox = cx + i * size.width * 0.16f
        val oy = cy + (i % 2) * size.height * 0.1f
        drawOval(main, Offset(ox - size.width * 0.12f, oy - size.height * 0.07f), Size(size.width * 0.24f, size.height * 0.14f))
        drawOval(detail, Offset(ox - size.width * 0.08f, oy - size.height * 0.04f), Size(size.width * 0.16f, size.height * 0.08f), style = Stroke(2f))
    }
}

private fun DrawScope.drawCoral(main: Color, detail: Color) {
    val centers = listOf(
        Offset(size.width * 0.38f, size.height * 0.44f),
        Offset(size.width * 0.62f, size.height * 0.46f),
        Offset(size.width * 0.5f, size.height * 0.62f)
    )
    val r = size.minDimension * 0.16f
    centers.forEach { c ->
        drawCircle(main, r, c, style = Stroke(4f))
        for (k in 0 until 8) {
            val a = k * PI.toFloat() / 4f
            drawLine(detail, c, Offset(c.x + cos(a) * r, c.y + sin(a) * r), strokeWidth = 2f)
        }
    }
}

private fun DrawScope.drawDickinsonia(main: Color, detail: Color) {
    val cx = size.width * 0.5f
    val cy = size.height * 0.5f
    val rx = size.width * 0.28f
    val ry = size.height * 0.34f
    drawOval(main.copy(alpha = 0.85f), Offset(cx - rx, cy - ry), Size(rx * 2f, ry * 2f))
    drawLine(detail, Offset(cx, cy - ry * 0.9f), Offset(cx, cy + ry * 0.9f), strokeWidth = 3f)
    for (i in -5..5) {
        val y = cy + i * ry * 0.16f
        val span = rx * (1f - kotlin.math.abs(i) * 0.12f)
        drawLine(detail, Offset(cx - span, y), Offset(cx + span, y + 3f), strokeWidth = 2f)
    }
}

private fun DrawScope.drawCharnia(main: Color, detail: Color) {
    val cx = size.width * 0.5f
    drawLine(main, Offset(cx, size.height * 0.82f), Offset(cx, size.height * 0.2f), strokeWidth = 4f)
    for (i in 0..6) {
        val y = size.height * (0.72f - i * 0.078f)
        val w = size.width * (0.2f - i * 0.015f)
        drawOval(main.copy(alpha = 0.85f), Offset(cx - w, y - 8f), Size(w, 16f))
        drawOval(main.copy(alpha = 0.85f), Offset(cx, y - 12f), Size(w, 16f))
        drawLine(detail, Offset(cx, y), Offset(cx - w * 0.8f, y), strokeWidth = 1.5f)
    }
}

private fun DrawScope.drawSegmentedWorm(main: Color, detail: Color) {
    val cx = size.width * 0.5f
    drawCircle(main, size.minDimension * 0.11f, Offset(cx, size.height * 0.28f))
    for (i in 0..7) {
        val y = size.height * (0.36f + i * 0.056f)
        val w = size.width * (0.22f - i * 0.015f)
        drawRoundRect(main, Offset(cx - w * 0.5f, y), Size(w, size.height * 0.042f), CornerRadius(8f, 8f))
        drawLine(detail, Offset(cx, y), Offset(cx, y + size.height * 0.04f), strokeWidth = 2f)
    }
}

private fun DrawScope.drawTribrachidium(main: Color, detail: Color) {
    val c = Offset(size.width * 0.5f, size.height * 0.5f)
    val r = size.minDimension * 0.34f
    drawCircle(main.copy(alpha = 0.35f), r, c)
    drawCircle(main, r, c, style = Stroke(3.5f))
    for (k in 0..2) {
        val a = k * 2f * PI.toFloat() / 3f
        val end = Offset(c.x + cos(a) * r * 0.82f, c.y + sin(a) * r * 0.82f)
        val ctrl = Offset(c.x + cos(a + 0.6f) * r * 0.55f, c.y + sin(a + 0.6f) * r * 0.55f)
        val p = Path().apply {
            moveTo(c.x, c.y)
            quadraticTo(ctrl.x, ctrl.y, end.x, end.y)
        }
        drawPath(p, main, style = Stroke(width = 7f, cap = StrokeCap.Round))
        drawCircle(detail, 4f, end)
    }
}

private fun DrawScope.drawWiwaxiaOrKimberella(main: Color, detail: Color) {
    val cx = size.width * 0.5f
    val cy = size.height * 0.54f
    drawOval(main, Offset(cx - size.width * 0.24f, cy - size.height * 0.18f), Size(size.width * 0.48f, size.height * 0.36f))
    for (i in -2..2) {
        val x = cx + i * size.width * 0.08f
        drawLine(main, Offset(x, cy - size.height * 0.15f), Offset(x + i * 6f, cy - size.height * 0.34f), strokeWidth = 3.5f, cap = StrokeCap.Round)
        drawLine(detail, Offset(x, cy - size.height * 0.1f), Offset(x, cy + size.height * 0.12f), strokeWidth = 2f)
    }
}

private fun DrawScope.drawAnomalocaris(main: Color, detail: Color) {
    val cx = size.width * 0.5f
    val cy = size.height * 0.54f
    drawOval(main, Offset(cx - size.width * 0.14f, cy - size.height * 0.26f), Size(size.width * 0.28f, size.height * 0.52f))
    for (i in 0..5) {
        val y = cy - size.height * 0.15f + i * size.height * 0.065f
        val flapW = size.width * (0.24f - i * 0.02f)
        drawOval(main.copy(alpha = 0.78f), Offset(cx - flapW, y), Size(flapW * 2f, size.height * 0.045f))
        drawLine(detail, Offset(cx - flapW * 0.8f, y), Offset(cx + flapW * 0.8f, y), strokeWidth = 1.5f)
    }
    // Frontal appendages
    drawArc(main, 190f, 110f, false, Offset(cx - size.width * 0.22f, cy - size.height * 0.38f), Size(size.width * 0.16f, size.height * 0.18f), style = Stroke(4.5f))
    drawArc(main, -120f, 110f, false, Offset(cx + size.width * 0.06f, cy - size.height * 0.38f), Size(size.width * 0.16f, size.height * 0.18f), style = Stroke(4.5f))
}

private fun DrawScope.drawHallucigenia(main: Color, detail: Color) {
    val yBody = size.height * 0.58f
    drawRoundRect(main, Offset(size.width * 0.2f, yBody), Size(size.width * 0.6f, size.height * 0.09f), CornerRadius(12f, 12f))
    for (i in 0..5) {
        val x = size.width * (0.26f + i * 0.095f)
        drawLine(main, Offset(x, yBody), Offset(x, size.height * 0.26f), strokeWidth = 3.5f, cap = StrokeCap.Round)
        drawLine(detail, Offset(x, yBody + size.height * 0.09f), Offset(x - 4f, size.height * 0.79f), strokeWidth = 3f, cap = StrokeCap.Round)
    }
}

private fun DrawScope.drawOpabinia(main: Color, detail: Color) {
    val cx = size.width * 0.5f
    drawRoundRect(main, Offset(cx - size.width * 0.09f, size.height * 0.38f), Size(size.width * 0.18f, size.height * 0.44f), CornerRadius(18f, 18f))
    // Proboscis
    drawLine(main, Offset(cx, size.height * 0.38f), Offset(cx + size.width * 0.14f, size.height * 0.18f), strokeWidth = 4f, cap = StrokeCap.Round)
    // Five eyes
    for (e in -2..2) {
        drawCircle(detail, 4f, Offset(cx + e * 9f, size.height * 0.36f))
    }
    for (i in 0..4) {
        val y = size.height * (0.44f + i * 0.07f)
        drawLine(main.copy(alpha = 0.8f), Offset(cx - size.width * 0.22f, y), Offset(cx + size.width * 0.22f, y), strokeWidth = 5f, cap = StrokeCap.Round)
    }
}

private fun DrawScope.drawTrilobite(main: Color, detail: Color) {
    val cx = size.width * 0.5f
    val cy = size.height * 0.5f
    drawOval(main, Offset(cx - size.width * 0.24f, cy - size.height * 0.34f), Size(size.width * 0.48f, size.height * 0.68f))
    drawLine(detail, Offset(cx - size.width * 0.22f, cy - size.height * 0.12f), Offset(cx + size.width * 0.22f, cy - size.height * 0.12f), strokeWidth = 3f)
    drawLine(detail, Offset(cx - size.width * 0.08f, cy - size.height * 0.3f), Offset(cx - size.width * 0.08f, cy + size.height * 0.3f), strokeWidth = 2.5f)
    drawLine(detail, Offset(cx + size.width * 0.08f, cy - size.height * 0.3f), Offset(cx + size.width * 0.08f, cy + size.height * 0.3f), strokeWidth = 2.5f)
    for (r in 0..4) {
        val y = cy - size.height * 0.04f + r * size.height * 0.068f
        drawLine(detail, Offset(cx - size.width * 0.2f, y), Offset(cx + size.width * 0.2f, y), strokeWidth = 2f)
    }
}

private fun DrawScope.drawFish(main: Color, detail: Color) {
    val cy = size.height * 0.5f
    val body = Path().apply {
        moveTo(size.width * 0.18f, cy)
        quadraticTo(size.width * 0.45f, cy - size.height * 0.2f, size.width * 0.72f, cy)
        quadraticTo(size.width * 0.45f, cy + size.height * 0.2f, size.width * 0.18f, cy)
        close()
    }
    drawPath(body, main)
    val tail = Path().apply {
        moveTo(size.width * 0.7f, cy)
        lineTo(size.width * 0.85f, cy - size.height * 0.16f)
        lineTo(size.width * 0.85f, cy + size.height * 0.16f)
        close()
    }
    drawPath(tail, main)
    drawLine(detail, Offset(size.width * 0.25f, cy), Offset(size.width * 0.68f, cy), strokeWidth = 2.5f)
    for (rib in 0..6) {
        val x = size.width * (0.34f + rib * 0.05f)
        drawLine(detail, Offset(x, cy - size.height * 0.09f), Offset(x - 4f, cy + size.height * 0.09f), strokeWidth = 1.8f)
    }
}

private fun DrawScope.drawDragonfly(main: Color, detail: Color) {
    val cx = size.width * 0.5f
    val cy = size.height * 0.5f
    drawLine(main, Offset(cx, size.height * 0.22f), Offset(cx, size.height * 0.82f), strokeWidth = 5f, cap = StrokeCap.Round)
    drawOval(main.copy(alpha = 0.75f), Offset(cx - size.width * 0.34f, cy - size.height * 0.18f), Size(size.width * 0.34f, size.height * 0.11f))
    drawOval(main.copy(alpha = 0.75f), Offset(cx, cy - size.height * 0.18f), Size(size.width * 0.34f, size.height * 0.11f))
    drawOval(main.copy(alpha = 0.65f), Offset(cx - size.width * 0.3f, cy - size.height * 0.02f), Size(size.width * 0.3f, size.height * 0.1f))
    drawOval(main.copy(alpha = 0.65f), Offset(cx, cy - size.height * 0.02f), Size(size.width * 0.3f, size.height * 0.1f))
    drawCircle(detail, 5f, Offset(cx, size.height * 0.23f))
}

private fun DrawScope.drawPterosaur(main: Color, detail: Color) {
    val cx = size.width * 0.48f
    val cy = size.height * 0.52f
    // Wing bones
    drawLine(main, Offset(cx, cy), Offset(size.width * 0.15f, size.height * 0.28f), strokeWidth = 4.5f, cap = StrokeCap.Round)
    drawLine(main, Offset(cx, cy), Offset(size.width * 0.85f, size.height * 0.28f), strokeWidth = 4.5f, cap = StrokeCap.Round)
    // Wing membranes
    val leftWing = Path().apply {
        moveTo(cx, cy)
        lineTo(size.width * 0.15f, size.height * 0.28f)
        lineTo(cx - size.width * 0.08f, cy + size.height * 0.15f)
        close()
    }
    val rightWing = Path().apply {
        moveTo(cx, cy)
        lineTo(size.width * 0.85f, size.height * 0.28f)
        lineTo(cx + size.width * 0.08f, cy + size.height * 0.15f)
        close()
    }
    drawPath(leftWing, main.copy(alpha = 0.4f))
    drawPath(rightWing, main.copy(alpha = 0.4f))
    // Head + tail
    drawLine(main, Offset(cx, cy - size.height * 0.08f), Offset(cx + size.width * 0.14f, size.height * 0.24f), strokeWidth = 4f)
    drawLine(detail, Offset(cx, cy + size.height * 0.05f), Offset(cx - size.width * 0.06f, size.height * 0.82f), strokeWidth = 3f)
}

private fun DrawScope.drawFeatheredVertebrate(main: Color, detail: Color, isDino: Boolean) {
    val cx = size.width * 0.5f
    val cy = size.height * 0.52f
    // Feather fans
    for (i in 0..7) {
        val angle = -0.7f + i * 0.2f
        drawLine(
            color = main.copy(alpha = 0.55f),
            start = Offset(cx, cy),
            end = Offset(cx - size.width * 0.28f * cos(angle), cy - size.height * 0.22f * sin(angle) - size.height * 0.1f),
            strokeWidth = 3f
        )
        drawLine(
            color = main.copy(alpha = 0.55f),
            start = Offset(cx, cy),
            end = Offset(cx + size.width * 0.28f * cos(angle), cy - size.height * 0.22f * sin(angle) - size.height * 0.1f),
            strokeWidth = 3f
        )
    }
    // Spine & skull & tail
    drawLine(main, Offset(cx - size.width * 0.08f, size.height * 0.25f), Offset(cx + size.width * 0.04f, cy + size.height * 0.12f), strokeWidth = 4.5f)
    drawLine(main, Offset(cx + size.width * 0.04f, cy + size.height * 0.12f), Offset(cx + size.width * 0.18f, size.height * 0.82f), strokeWidth = if (isDino) 4f else 2.8f)
    drawOval(detail, Offset(cx - size.width * 0.16f, size.height * 0.19f), Size(size.width * 0.12f, size.height * 0.09f))
}
