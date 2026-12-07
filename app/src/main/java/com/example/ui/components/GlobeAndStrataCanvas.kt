package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.i18n.Str
import com.example.i18n.formation
import com.example.i18n.label
import com.example.i18n.name
import com.example.model.AppLanguage
import com.example.model.DigSite
import com.example.model.StratumLayer
import com.example.model.StratumSpot
import com.example.ui.theme.AmberGold
import com.example.ui.theme.FossilTeal
import com.example.ui.theme.JadeEmerald
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

private data class LatLon(val lat: Double, val lon: Double)

// Simplified authentic continental outlines (lat, lon)
private val worldContinents: List<List<LatLon>> = listOf(
    // North America
    listOf(
        LatLon(70.0, -162.0), LatLon(71.0, -135.0), LatLon(68.0, -95.0), LatLon(60.0, -64.0),
        LatLon(47.0, -53.0), LatLon(41.0, -70.0), LatLon(30.0, -81.0), LatLon(25.0, -80.0),
        LatLon(29.0, -95.0), LatLon(20.0, -96.0), LatLon(15.0, -84.0), LatLon(8.0, -78.0),
        LatLon(16.0, -99.0), LatLon(24.0, -108.0), LatLon(32.0, -117.0), LatLon(48.0, -125.0),
        LatLon(60.0, -148.0), LatLon(63.0, -165.0)
    ),
    // South America
    listOf(
        LatLon(11.0, -74.0), LatLon(8.0, -60.0), LatLon(-5.0, -35.0), LatLon(-23.0, -42.0),
        LatLon(-35.0, -56.0), LatLon(-54.0, -67.0), LatLon(-50.0, -75.0), LatLon(-33.0, -72.0),
        LatLon(-18.0, -70.0), LatLon(-5.0, -81.0), LatLon(4.0, -77.0)
    ),
    // Europe + Asia
    listOf(
        LatLon(36.0, -9.0), LatLon(44.0, -9.0), LatLon(50.0, -4.0), LatLon(58.0, 6.0),
        LatLon(70.0, 22.0), LatLon(69.0, 42.0), LatLon(73.0, 75.0), LatLon(75.0, 105.0),
        LatLon(71.0, 145.0), LatLon(66.0, 178.0), LatLon(54.0, 160.0), LatLon(43.0, 145.0),
        LatLon(35.0, 140.0), LatLon(39.0, 122.0), LatLon(31.0, 122.0), LatLon(22.0, 114.0),
        LatLon(12.0, 109.0), LatLon(2.0, 103.0), LatLon(16.0, 96.0), LatLon(21.0, 88.0),
        LatLon(8.0, 77.0), LatLon(23.0, 68.0), LatLon(26.0, 56.0), LatLon(13.0, 45.0),
        LatLon(30.0, 32.0), LatLon(36.0, 28.0), LatLon(40.0, 18.0), LatLon(38.0, 12.0),
        LatLon(43.0, 5.0)
    ),
    // Africa
    listOf(
        LatLon(36.0, -6.0), LatLon(37.0, 10.0), LatLon(32.0, 32.0), LatLon(12.0, 44.0),
        LatLon(11.0, 51.0), LatLon(-3.0, 41.0), LatLon(-15.0, 40.0), LatLon(-34.0, 20.0),
        LatLon(-22.0, 14.0), LatLon(-6.0, 12.0), LatLon(4.0, 9.0), LatLon(5.0, -8.0),
        LatLon(15.0, -17.0), LatLon(28.0, -13.0)
    ),
    // Australia
    listOf(
        LatLon(-12.0, 130.0), LatLon(-12.0, 142.0), LatLon(-24.0, 153.0), LatLon(-38.0, 149.0),
        LatLon(-35.0, 136.0), LatLon(-34.0, 115.0), LatLon(-22.0, 114.0), LatLon(-15.0, 124.0)
    ),
    // Greenland
    listOf(
        LatLon(82.0, -30.0), LatLon(76.0, -19.0), LatLon(60.0, -44.0), LatLon(70.0, -53.0), LatLon(79.0, -68.0)
    ),
    // Antarctica arc
    listOf(
        LatLon(-66.0, -60.0), LatLon(-72.0, 0.0), LatLon(-70.0, 70.0), LatLon(-68.0, 140.0), LatLon(-74.0, -160.0)
    )
)

private data class ProjectedPoint(val sx: Float, val sy: Float, val z: Double)

private fun projectToSphere(
    latDeg: Double,
    lonDeg: Double,
    yawDeg: Double,
    pitchDeg: Double,
    center: Offset,
    radius: Float
): ProjectedPoint {
    val lat = latDeg * PI / 180.0
    val lon = (lonDeg - yawDeg) * PI / 180.0
    val pitch = pitchDeg * PI / 180.0

    val x0 = cos(lat) * sin(lon)
    val y0 = sin(lat)
    val z0 = cos(lat) * cos(lon)

    // Rotate around X axis by pitch
    val y1 = y0 * cos(pitch) - z0 * sin(pitch)
    val z1 = y0 * sin(pitch) + z0 * cos(pitch)

    return ProjectedPoint(
        sx = center.x + (x0 * radius).toFloat(),
        sy = center.y - (y1 * radius).toFloat(),
        z = z1
    )
}

@Composable
fun InteractiveGlobeCanvas(
    sites: List<DigSite>,
    selectedSiteId: String,
    playerLevel: Long,
    lang: AppLanguage,
    onSelectSite: (DigSite) -> Unit,
    modifier: Modifier = Modifier
) {
    val selectedSite = remember(selectedSiteId, sites) {
        sites.firstOrNull { it.id == selectedSiteId } ?: sites.first()
    }
    val yawAnim = remember { Animatable(selectedSite.longitude.toFloat()) }
    val pitchAnim = remember { Animatable(selectedSite.latitude.toFloat().coerceIn(-50f, 50f)) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(selectedSite.id) {
        scope.launch {
            yawAnim.animateTo(
                selectedSite.longitude.toFloat(),
                tween(durationMillis = 650, easing = FastOutSlowInEasing)
            )
        }
        scope.launch {
            pitchAnim.animateTo(
                selectedSite.latitude.toFloat().coerceIn(-50f, 50f),
                tween(durationMillis = 650, easing = FastOutSlowInEasing)
            )
        }
    }

    val pulseTransition = rememberInfiniteTransition(label = "globePulse")
    val pulse by pulseTransition.animateFloat(
        initialValue = 0.7f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(tween(1100), RepeatMode.Reverse),
        label = "pinPulse"
    )

    val density = LocalDensity.current
    val hitRadiusPx = with(density) { 28.dp.toPx() }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.radialGradient(
                    colors = listOf(Color(0xFF10242B), Color(0xFF071014))
                )
            )
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .testTag("world_3d_globe_canvas")
                .pointerInput(sites, yawAnim, pitchAnim) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        scope.launch {
                            val newYaw = (yawAnim.value - dragAmount.x * 0.35f)
                            val newPitch = (pitchAnim.value + dragAmount.y * 0.3f).coerceIn(-62f, 62f)
                            yawAnim.snapTo(newYaw)
                            pitchAnim.snapTo(newPitch)
                        }
                    }
                }
                .pointerInput(sites) {
                    detectTapGestures { tapOffset ->
                        val c = Offset(size.width / 2f, size.height / 2f)
                        val r = minOf(size.width, size.height) * 0.42f
                        var bestSite: DigSite? = null
                        var bestDist = Float.MAX_VALUE
                        sites.forEach { site ->
                            val pt = projectToSphere(
                                site.latitude,
                                site.longitude,
                                yawAnim.value.toDouble(),
                                pitchAnim.value.toDouble(),
                                c,
                                r
                            )
                            if (pt.z > -0.1) {
                                val dist = hypot(tapOffset.x - pt.sx, tapOffset.y - pt.sy)
                                if (dist < hitRadiusPx && dist < bestDist) {
                                    bestDist = dist
                                    bestSite = site
                                }
                            }
                        }
                        bestSite?.let { onSelectSite(it) }
                    }
                }
        ) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val radius = minOf(size.width, size.height) * 0.42f
            val yaw = yawAnim.value.toDouble()
            val pitch = pitchAnim.value.toDouble()

            // Outer atmospheric halo
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF28738A).copy(alpha = 0.35f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = radius * 1.24f
                ),
                radius = radius * 1.24f,
                center = center
            )

            // Ocean sphere base
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF1F5D73),
                        Color(0xFF123B4B),
                        Color(0xFF0A202B)
                    ),
                    center = Offset(center.x - radius * 0.28f, center.y - radius * 0.28f),
                    radius = radius * 1.35f
                ),
                radius = radius,
                center = center
            )

            // Lat/Lon Graticule lines
            val gridColor = Color(0xFF7FD4E6).copy(alpha = 0.16f)
            for (lat in -60..60 step 30) {
                val path = Path()
                var started = false
                for (lon in -180..180 step 10) {
                    val p = projectToSphere(lat.toDouble(), lon.toDouble(), yaw, pitch, center, radius)
                    if (p.z > 0.0) {
                        if (!started) {
                            path.moveTo(p.sx, p.sy)
                            started = true
                        } else {
                            path.lineTo(p.sx, p.sy)
                        }
                    } else {
                        started = false
                    }
                }
                drawPath(path, gridColor, style = Stroke(1.2f))
            }
            for (lon in -150..180 step 30) {
                val path = Path()
                var started = false
                for (lat in -85..85 step 8) {
                    val p = projectToSphere(lat.toDouble(), lon.toDouble(), yaw, pitch, center, radius)
                    if (p.z > 0.0) {
                        if (!started) {
                            path.moveTo(p.sx, p.sy)
                            started = true
                        } else {
                            path.lineTo(p.sx, p.sy)
                        }
                    } else {
                        started = false
                    }
                }
                drawPath(path, gridColor, style = Stroke(1.2f))
            }

            // Continents projected on front hemisphere
            worldContinents.forEach { polygon ->
                val visiblePoints = polygon.map { ll ->
                    projectToSphere(ll.lat, ll.lon, yaw, pitch, center, radius)
                }
                if (visiblePoints.any { it.z > 0.05 }) {
                    val path = Path()
                    visiblePoints.forEachIndexed { idx, pt ->
                        // Clamp horizon points smoothly onto sphere rim when slightly behind
                        val clampedPt = if (pt.z < 0.0) {
                            val dx = pt.sx - center.x
                            val dy = pt.sy - center.y
                            val mag = sqrt(dx * dx + dy * dy).coerceAtLeast(1f)
                            Offset(center.x + dx / mag * radius * 0.99f, center.y + dy / mag * radius * 0.99f)
                        } else {
                            Offset(pt.sx, pt.sy)
                        }
                        if (idx == 0) path.moveTo(clampedPt.x, clampedPt.y)
                        else path.lineTo(clampedPt.x, clampedPt.y)
                    }
                    path.close()
                    drawPath(
                        path = path,
                        color = Color(0xFF4F7A5A).copy(alpha = 0.85f)
                    )
                    drawPath(
                        path = path,
                        color = Color(0xFFAAD29D).copy(alpha = 0.55f),
                        style = Stroke(width = 1.6f, join = StrokeJoin.Round)
                    )
                }
            }

            // Specular highlight + rim border
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White.copy(alpha = 0.14f), Color.Transparent),
                    center = Offset(center.x - radius * 0.35f, center.y - radius * 0.35f),
                    radius = radius * 0.55f
                ),
                radius = radius,
                center = center
            )
            drawCircle(
                color = Color(0xFF69C6DB).copy(alpha = 0.45f),
                radius = radius,
                center = center,
                style = Stroke(width = 2.4f)
            )

            // Fossil Lagerstätte Pins
            sites.forEach { site ->
                val pt = projectToSphere(site.latitude, site.longitude, yaw, pitch, center, radius)
                if (pt.z > -0.05) {
                    val isSelected = site.id == selectedSiteId
                    val unlocked = playerLevel >= site.requiredLevel
                    val pinColor = when {
                        isSelected -> AmberGold
                        unlocked -> Color(site.accentColorHex)
                        else -> Color(0xFF8C9496)
                    }
                    val pinCenter = Offset(pt.sx, pt.sy)
                    val depthAlpha = (0.4f + (pt.z.toFloat().coerceIn(0f, 1f)) * 0.6f)

                    if (isSelected) {
                        drawCircle(
                            color = AmberGold.copy(alpha = 0.35f),
                            radius = 20f * pulse,
                            center = pinCenter
                        )
                    }
                    drawCircle(
                        color = Color(0xFF0A1214),
                        radius = if (isSelected) 12f else 9f,
                        center = pinCenter
                    )
                    drawCircle(
                        color = pinColor.copy(alpha = depthAlpha),
                        radius = if (isSelected) 9.5f else 6.5f,
                        center = pinCenter
                    )
                    if (isSelected) {
                        drawCircle(
                            color = Color.White,
                            radius = 3.2f,
                            center = pinCenter
                        )
                    }
                }
            }
        }

        // Floating HUD hints on Globe
        Surface(
            color = Color(0xAA0C1518),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(10.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.Explore, contentDescription = null, tint = FossilTeal, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(5.dp))
                Text(
                    text = Str.pick(lang, "滑动旋转 3D 地球 · 点击发光遗址点位", "Drag to spin 3D Globe · Tap glowing site pin"),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFFE7EFF2)
                )
            }
        }

        Surface(
            color = Color(0xB80E1618),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(10.dp)
        ) {
            Text(
                text = "${selectedSite.name(lang)}  (${formatCoords(selectedSite.latitude, selectedSite.longitude)})",
                style = MaterialTheme.typography.labelSmall,
                color = AmberGold,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
            )
        }
    }
}

private fun formatCoords(lat: Double, lon: Double): String {
    val ns = if (lat >= 0) "N" else "S"
    val ew = if (lon >= 0) "E" else "W"
    return "${abs(lat).toInt()}°$ns ${abs(lon).toInt()}°$ew"
}

@Composable
fun GeologicalTransitionOverlay(
    site: DigSite,
    lang: AppLanguage,
    onSkip: () -> Unit
) {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(site.id) {
        progress.animateTo(1f, tween(durationMillis = 1250, easing = FastOutSlowInEasing))
    }
    val currentMa = (site.ageMa * progress.value).toInt()
    val accent = Color(site.accentColorHex)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF0A1417), Color(0xFF1A1713), Color(0xFF0D0B0A))
                )
            )
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stripeCount = 12
            val shift = progress.value * size.height * 0.45f
            for (i in 0 until stripeCount) {
                val y = ((i * (size.height / stripeCount)) + shift) % size.height
                drawLine(
                    color = accent.copy(alpha = 0.18f),
                    start = Offset(0f, y),
                    end = Offset(size.width, y + 26f),
                    strokeWidth = 3f
                )
            }
            drawCircle(
                color = accent.copy(alpha = 0.35f),
                radius = 90f + 90f * progress.value,
                center = center,
                style = Stroke(width = 4f)
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = Str.pick(lang, "正在穿越地质年代...", "Descending Through Geological Strata..."),
                style = MaterialTheme.typography.titleMedium,
                color = Color(0xFFD6CEC0)
            )
            Text(
                text = "-$currentMa Ma",
                style = MaterialTheme.typography.displayMedium,
                fontWeight = FontWeight.Bold,
                color = AmberGold
            )
            Text(
                text = site.name(lang),
                style = MaterialTheme.typography.headlineMedium,
                color = accent
            )
            Text(
                text = site.formation(lang),
                style = MaterialTheme.typography.bodyLarge,
                color = Color(0xFFE7DFCF)
            )
            LinearProgressIndicator(
                progress = { progress.value },
                modifier = Modifier
                    .width(220.dp)
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = accent
            )
            Spacer(Modifier.height(6.dp))
            OutlinedButton(onClick = onSkip) {
                Text(Str.pick(lang, "跳过过场", "Skip"))
            }
        }
    }
}

@Composable
fun Strata3DViewer(
    layers: List<StratumLayer>,
    selectedLayerIndex: Int,
    lang: AppLanguage,
    onSelectLayer: (Int) -> Unit,
    onSelectSpot: (Int, StratumLayer, StratumSpot) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeLayer = layers.getOrNull(selectedLayerIndex) ?: layers.first()
    val density = LocalDensity.current
    val spotRadiusPx = with(density) { 26.dp.toPx() }

    Canvas(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(Color(0xFF141819))
            .testTag("strata_3d_canvas")
            .pointerInput(layers, selectedLayerIndex) {
                detectTapGestures { offset ->
                    val slabCount = layers.size.coerceAtLeast(1)
                    val topPad = size.height * 0.10f
                    val availH = size.height * 0.84f
                    val slabH = availH / slabCount
                    val depthDx = size.width * 0.08f
                    val depthDy = slabH * 0.24f

                    // First check if user tapped a glowing spot on the active layer
                    val selTopY = topPad + selectedLayerIndex * slabH
                    val faceLeft = size.width * 0.06f
                    val faceWidth = size.width * 0.78f
                    val faceHeight = slabH * 0.68f
                    activeLayer.spots.forEach { spot ->
                        val sx = faceLeft + spot.relX * faceWidth + depthDx * 0.45f
                        val sy = selTopY + depthDy * 0.55f + spot.relY * faceHeight
                        if (hypot(offset.x - sx, offset.y - sy) <= spotRadiusPx) {
                            onSelectSpot(selectedLayerIndex, activeLayer, spot)
                            return@detectTapGestures
                        }
                    }

                    // Otherwise switch selected stratum layer
                    val tappedLayer = ((offset.y - topPad) / slabH).toInt().coerceIn(0, slabCount - 1)
                    onSelectLayer(tappedLayer)
                }
            }
    ) {
        val slabCount = layers.size.coerceAtLeast(1)
        val topPad = size.height * 0.10f
        val availH = size.height * 0.84f
        val slabH = availH / slabCount
        val depthDx = size.width * 0.08f
        val depthDy = slabH * 0.24f
        val faceLeft = size.width * 0.06f
        val faceWidth = size.width * 0.78f

        layers.forEachIndexed { idx, layer ->
            val selected = idx == selectedLayerIndex
            val yTop = topPad + idx * slabH
            val faceTop = yTop + depthDy
            val faceH = slabH * 0.70f
            val topColor = Color(layer.colorTopHex)
            val botColor = Color(layer.colorBottomHex)

            // 3D Top bedding plane (parallelogram)
            val topPath = Path().apply {
                moveTo(faceLeft, faceTop)
                lineTo(faceLeft + depthDx, yTop)
                lineTo(faceLeft + faceWidth + depthDx, yTop)
                lineTo(faceLeft + faceWidth, faceTop)
                close()
            }
            drawPath(topPath, topColor.copy(alpha = if (selected) 1f else 0.78f))
            drawPath(
                topPath,
                if (selected) AmberGold else Color.White.copy(alpha = 0.22f),
                style = Stroke(if (selected) 3f else 1.2f)
            )

            // 3D Front cliff face
            drawRect(
                brush = Brush.verticalGradient(listOf(topColor, botColor)),
                topLeft = Offset(faceLeft, faceTop),
                size = Size(faceWidth, faceH)
            )
            // Bedding striations on front face
            for (lineIdx in 1..3) {
                val ly = faceTop + faceH * (lineIdx / 4f)
                drawLine(
                    color = Color.Black.copy(alpha = 0.28f),
                    start = Offset(faceLeft + 6f, ly),
                    end = Offset(faceLeft + faceWidth - 6f, ly + 4f),
                    strokeWidth = 2f
                )
            }
            if (selected) {
                drawRect(
                    color = AmberGold,
                    topLeft = Offset(faceLeft, faceTop),
                    size = Size(faceWidth, faceH),
                    style = Stroke(3f)
                )
            }

            // 3D Right beveled side face
            val sidePath = Path().apply {
                moveTo(faceLeft + faceWidth, faceTop)
                lineTo(faceLeft + faceWidth + depthDx, yTop)
                lineTo(faceLeft + faceWidth + depthDx, yTop + faceH)
                lineTo(faceLeft + faceWidth, faceTop + faceH)
                close()
            }
            drawPath(sidePath, botColor.copy(alpha = 0.92f))
            drawPath(sidePath, Color.Black.copy(alpha = 0.4f), style = Stroke(1.2f))

            // Draw interactive excavation spot markers on active stratum
            if (selected) {
                layer.spots.forEach { spot ->
                    val sx = faceLeft + spot.relX * faceWidth + depthDx * 0.45f
                    val sy = yTop + depthDy * 0.55f + spot.relY * faceH
                    drawCircle(
                        color = AmberGold.copy(alpha = 0.3f),
                        radius = 22f,
                        center = Offset(sx, sy)
                    )
                    drawCircle(
                        color = Color(0xFF141819),
                        radius = 12f,
                        center = Offset(sx, sy)
                    )
                    drawCircle(
                        color = JadeEmerald,
                        radius = 8f,
                        center = Offset(sx, sy)
                    )
                }
            }
        }
    }
}

private data class RockParticle(
    val x: Float,
    val y: Float,
    val vx: Float,
    val vy: Float,
    val size: Float,
    val life: Float
)

@Composable
fun HammerSwipeStage(
    site: DigSite,
    layer: StratumLayer,
    spot: StratumSpot,
    strikesDone: Int,
    strikesRequired: Int,
    lang: AppLanguage,
    onStrike: () -> Unit,
    onCancel: () -> Unit
) {
    var swipeAccumulator by remember { mutableFloatStateOf(0f) }
    var hammerSwingDir by remember { mutableIntStateOf(1) }
    val hammerAngle = remember { Animatable(-28f) }
    val shockwave = remember { Animatable(0f) }
    val particles = remember { mutableStateListOf<RockParticle>() }
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val swipeThresholdPx = with(density) { 64.dp.toPx() }

    LaunchedEffect(strikesDone) {
        if (strikesDone > 0) {
            particles.addAll(
                List(7) {
                    RockParticle(
                        x = 0.5f + Random.nextFloat() * 0.16f - 0.08f,
                        y = 0.52f + Random.nextFloat() * 0.1f - 0.05f,
                        vx = Random.nextFloat() * 0.06f - 0.03f,
                        vy = -Random.nextFloat() * 0.05f - 0.01f,
                        size = Random.nextFloat() * 8f + 5f,
                        life = 1f
                    )
                }
            )
            if (particles.size > 28) {
                repeat(particles.size - 28) { particles.removeAt(0) }
            }
        }
    }

    fun triggerStrikeAnimation() {
        hammerSwingDir *= -1
        onStrike()
        scope.launch {
            hammerAngle.snapTo(if (hammerSwingDir > 0) -35f else 35f)
            hammerAngle.animateTo(if (hammerSwingDir > 0) 18f else -18f, tween(110))
            hammerAngle.animateTo(-12f, tween(140))
        }
        scope.launch {
            shockwave.snapTo(0.1f)
            shockwave.animateTo(1f, tween(240))
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${site.name(lang)} · ${spot.label(lang)}",
                    style = MaterialTheme.typography.titleMedium,
                    color = AmberGold
                )
                Text(
                    text = "${layer.name(lang)} (${layer.hardness.label(lang)})",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            OutlinedButton(onClick = onCancel) {
                Text(Str.pick(lang, "返回剖面", "Back"))
            }
        }

        LinearProgressIndicator(
            progress = { strikesDone.toFloat() / strikesRequired.toFloat().coerceAtLeast(1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(RoundedCornerShape(5.dp)),
            color = AmberGold
        )
        Text(
            text = Str.pick(
                lang,
                "在下方岩石表面左右来回滑动（或轻击）挥动地质锤开凿：$strikesDone / $strikesRequired 次击打",
                "Swipe back & forth (or tap) across the rock face to swing your hammer: $strikesDone / $strikesRequired strikes"
            ),
            style = MaterialTheme.typography.bodyMedium
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(24.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(Color(layer.colorTopHex), Color(layer.colorBottomHex))
                    )
                )
                .testTag("hammer_swipe_surface")
                .pointerInput(strikesDone) {
                    detectDragGestures(
                        onDragEnd = { swipeAccumulator = 0f },
                        onDragCancel = { swipeAccumulator = 0f }
                    ) { change, dragAmount ->
                        change.consume()
                        swipeAccumulator += abs(dragAmount.x) + abs(dragAmount.y) * 0.6f
                        if (swipeAccumulator >= swipeThresholdPx) {
                            swipeAccumulator = 0f
                            triggerStrikeAnimation()
                        }
                    }
                }
                .pointerInput(strikesDone) {
                    detectTapGestures {
                        triggerStrikeAnimation()
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val frac = strikesDone.toFloat() / strikesRequired.toFloat().coerceAtLeast(1f)
                // Rock slab centerpiece
                val rockCenter = Offset(size.width * 0.5f, size.height * 0.55f)
                val rockW = size.width * 0.68f
                val rockH = size.height * 0.48f

                drawOval(
                    color = Color.Black.copy(alpha = 0.25f),
                    topLeft = Offset(rockCenter.x - rockW * 0.5f, rockCenter.y - rockH * 0.45f),
                    size = Size(rockW, rockH)
                )
                drawOval(
                    color = Color(layer.colorBottomHex).copy(alpha = 0.9f),
                    topLeft = Offset(rockCenter.x - rockW * 0.46f, rockCenter.y - rockH * 0.48f),
                    size = Size(rockW * 0.92f, rockH * 0.92f)
                )

                // Progressive cracks
                val crackCount = (frac * 8f).toInt().coerceAtLeast(1)
                for (i in 0 until crackCount) {
                    val angle = (i * 45.0) * PI / 180.0
                    val len = (0.18f + 0.72f * frac) * (rockW * 0.42f)
                    val midX = rockCenter.x + cos(angle).toFloat() * len * 0.5f + if (i % 2 == 0) 12f else -12f
                    val midY = rockCenter.y + sin(angle).toFloat() * len * 0.4f
                    val endX = rockCenter.x + cos(angle).toFloat() * len
                    val endY = rockCenter.y + sin(angle).toFloat() * len * 0.7f
                    val p = Path().apply {
                        moveTo(rockCenter.x, rockCenter.y)
                        lineTo(midX, midY)
                        lineTo(endX, endY)
                    }
                    drawPath(p, Color(0xFF12100E), style = Stroke(width = 4f, cap = StrokeCap.Round))
                    drawPath(p, AmberGold.copy(alpha = frac * 0.65f), style = Stroke(width = 1.5f))
                }

                // Shockwave ring
                if (shockwave.value in 0.05f..0.95f) {
                    drawCircle(
                        color = AmberGold.copy(alpha = 1f - shockwave.value),
                        radius = shockwave.value * rockW * 0.45f,
                        center = rockCenter,
                        style = Stroke(width = 5f)
                    )
                }

                // Rock chip particles
                particles.forEachIndexed { i, p ->
                    val offsetFactor = (i % 5 + 1) * 0.14f
                    val px = size.width * p.x + p.vx * size.width * offsetFactor * 5f
                    val py = size.height * p.y + p.vy * size.height * offsetFactor * 4f
                    drawCircle(
                        color = Color(0xFFD6CBB5).copy(alpha = 0.7f),
                        radius = p.size,
                        center = Offset(px, py)
                    )
                }

                // Animated Geo-Hammer
                val pivot = Offset(rockCenter.x + size.width * 0.16f, rockCenter.y - size.height * 0.08f)
                rotate(degrees = hammerAngle.value, pivot = pivot) {
                    // Handle
                    drawLine(
                        color = Color(0xFFB57C47),
                        start = pivot,
                        end = Offset(pivot.x - size.width * 0.18f, pivot.y - size.height * 0.16f),
                        strokeWidth = 18f,
                        cap = StrokeCap.Round
                    )
                    val headCenter = Offset(pivot.x - size.width * 0.18f, pivot.y - size.height * 0.16f)
                    // Steel hammer head + chisel point
                    drawRect(
                        color = Color(0xFFD0D7DB),
                        topLeft = Offset(headCenter.x - 44f, headCenter.y - 16f),
                        size = Size(88f, 32f)
                    )
                    drawLine(
                        color = AmberGold,
                        start = Offset(headCenter.x - 44f, headCenter.y),
                        end = Offset(headCenter.x - 62f, headCenter.y + 10f),
                        strokeWidth = 10f,
                        cap = StrokeCap.Round
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(50),
                color = Color(0xBB101414),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 14.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Gavel, contentDescription = null, tint = AmberGold, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = Str.pick(lang, "左右滑动挥锤开凿", "Swipe back & forth to swing hammer"),
                        style = MaterialTheme.typography.labelLarge,
                        color = Color(0xFFF3ECE0)
                    )
                }
            }
        }

        Button(
            onClick = { triggerStrikeAnimation() },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("hammer_tap_assist_button")
        ) {
            Icon(Icons.Filled.Gavel, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text(Str.pick(lang, "用力挥锤一次 ($strikesDone/$strikesRequired)", "Strike Once ($strikesDone/$strikesRequired)"))
        }
    }
}
