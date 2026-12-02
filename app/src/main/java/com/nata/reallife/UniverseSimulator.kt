package com.nata.reallife

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val UniverseBg = Color(0xFF0A1422)
private val UniverseCyan = Color(0xFF54D9E8)
private val UniverseMuted = Color(0xFF91A2B8)
private val UniversePanel = Color(0xFF111B2B)

@Composable
fun UniverseSimulatorScreen() {
    var centralMass by remember { mutableFloatStateOf(1.0f) }
    var orbitRadius by remember { mutableFloatStateOf(1.0f) }
    var timeScale by remember { mutableFloatStateOf(1.0f) }
    var expansion by remember { mutableFloatStateOf(0.5f) }
    var paused by remember { mutableStateOf(false) }
    var mode by remember { mutableStateOf("Orbit") }

    val massKg = centralMass.toDouble() * 1.989e30
    val radiusM = orbitRadius.toDouble() * 1.496e11
    val orbitPeriodDays = runCatching {
        PhysicsEngine.circularOrbitPeriod(massKg, radiusM) / 86400.0
    }.getOrDefault(0.0)
    val orbitalSpeed = runCatching {
        PhysicsEngine.circularOrbitSpeed(massKg, radiusM) / 1000.0
    }.getOrDefault(0.0)

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Text("Universe simulator", color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.Bold)
        Text("A parameter-driven toy universe. Change the rules and watch the model respond.", color = UniverseMuted, fontSize = 13.sp, lineHeight = 19.sp)
        Spacer(Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Orbit", "Expansion").forEach { option ->
                FilterChip(selected = mode == option, onClick = { mode = option }, label = { Text(option) },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Color(0xFF1C4655), selectedLabelColor = UniverseCyan))
            }
        }
        Spacer(Modifier.height(10.dp))
        Surface(color = UniversePanel, shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(if (mode == "Orbit") "TWO-BODY ORBIT MODEL" else "HOMOGENEOUS EXPANSION TOY MODEL",
                        color = UniverseCyan, fontWeight = FontWeight.Bold, fontSize = 10.sp, letterSpacing = 1.sp)
                    Spacer(Modifier.weight(1f))
                    TextButton(onClick = { paused = !paused }) { Text(if (paused) "Resume" else "Pause") }
                }
                UniverseCanvas(mode, centralMass, orbitRadius, expansion, timeScale, paused, Modifier.fillMaxWidth().height(220.dp))
                Text(if (mode == "Orbit") "Circular orbit • Newtonian approximation • no perturbations" else "A homogeneous comoving grid expands without a central point",
                    color = UniverseMuted, fontSize = 10.sp)
            }
        }
        Spacer(Modifier.height(14.dp))
        if (mode == "Orbit") {
            UniverseSlider("Central mass", centralMass, 0.25f, 3f, "solar masses") { centralMass = it }
            UniverseSlider("Orbital radius", orbitRadius, 0.4f, 3f, "AU") { orbitRadius = it }
            UniverseSlider("Simulation speed", timeScale, 0.2f, 3f, "×") { timeScale = it }
            UniverseMetric("Orbital speed", "%.2f km/s".format(orbitalSpeed), "v = √(GM/r)")
            UniverseMetric("Orbital period", "%.1f days".format(orbitPeriodDays), "T = 2π√(r³/GM)")
        } else {
            UniverseSlider("Expansion rate (visual)", expansion, 0.1f, 2.5f, "×") { expansion = it }
            UniverseSlider("Simulation speed", timeScale, 0.2f, 3f, "×") { timeScale = it }
            UniverseMetric("Model type", "Toy model", "Not a fitted cosmological solution")
            UniverseMetric("Expansion parameter", "%.2f".format(expansion), "User-defined visual rate")
        }
        Spacer(Modifier.height(14.dp))
        Text("EXPERIMENT IDEAS", color = UniverseCyan, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
        Text("• Double the central mass. What happens to orbital speed and period?\n• Keep mass fixed and move the orbit outward.\n• In Expansion mode, compare the separation of neighbouring comoving points.", color = Color.White, fontSize = 12.sp, lineHeight = 19.sp)
        Spacer(Modifier.height(12.dp))
        Text("Scientific boundary: the orbit mode uses Newtonian circular two-body equations. Expansion mode is a homogeneous-grid analogy: every comoving point separates from its neighbours, and the screen has no physical centre. It does not solve the Friedmann equations or use measured cosmological parameters. Neither mode is a full cosmological simulation.", color = UniverseMuted, fontSize = 11.sp, lineHeight = 17.sp)
        Spacer(Modifier.height(18.dp))
    }
}

@Composable
private fun UniverseCanvas(
    mode: String, mass: Float, radius: Float, expansion: Float, timeScale: Float, paused: Boolean, modifier: Modifier
) {
    var phase by remember { mutableFloatStateOf(0f) }
    var expansionProgress by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(paused, timeScale, mode, expansion) {
        if (mode == "Expansion") expansionProgress = 0f
        var previous = 0L
        while (!paused) {
            withFrameNanos { now ->
                if (previous != 0L) {
                    val delta = (now - previous) / 1_000_000_000f
                    if (mode == "Orbit") {
                        phase = (phase + delta * timeScale * 0.18f) % (2f * PI.toFloat())
                    } else if (expansionProgress < 1f) {
                        expansionProgress = (expansionProgress + delta * timeScale * 0.04f).coerceAtMost(1f)
                    }
                }
                previous = now
            }
        }
    }
    Canvas(modifier.background(UniverseBg, RoundedCornerShape(14.dp))) {
        val w = size.width
        val h = size.height
        for (i in 0..48) {
            val x = ((i * 73) % 997) / 997f * w
            val y = ((i * 137) % 991) / 991f * h
            drawCircle(Color.White.copy(alpha = 0.25f + (i % 4) * 0.12f), 1.2.dp.toPx(), Offset(x, y))
        }
        if (mode == "Orbit") {
            val center = Offset(w * 0.5f, h * 0.5f)
            val orbit = (minOf(w, h) * 0.34f) * (0.65f + radius * 0.12f)
            drawCircle(Color(0xFFFFD58A), (8f + mass * 3f).dp.toPx(), center)
            drawCircle(UniverseCyan.copy(alpha = 0.65f), orbit, center, style = androidx.compose.ui.graphics.drawscope.Stroke(1.dp.toPx()))
            val planet = Offset(center.x + cos(phase) * orbit, center.y + sin(phase) * orbit * 0.62f)
            drawLine(UniverseCyan.copy(alpha = 0.35f), center, planet, 1.dp.toPx())
            drawCircle(Color(0xFF91E7C2), 5.dp.toPx(), planet)
        } else {
            // A uniform comoving lattice: the viewport centre is only a drawing origin,
            // not a physical centre from which the universe expands.
            val scale = 0.48f + expansionProgress * 0.22f * expansion
            val center = Offset(w * 0.5f, h * 0.5f)
            val spacing = minOf(w, h) * 0.12f * scale
            val points = ArrayList<Offset>(25)
            for (row in 0..4) {
                for (column in 0..4) {
                    points += Offset(
                        center.x + (column - 2) * spacing,
                        center.y + (row - 2) * spacing
                    )
                }
            }
            for (row in 0..4) {
                for (column in 0..4) {
                    val index = row * 5 + column
                    if (column < 4) drawLine(UniverseCyan.copy(alpha = 0.18f), points[index], points[index + 1], 1.dp.toPx())
                    if (row < 4) drawLine(UniverseCyan.copy(alpha = 0.18f), points[index], points[index + 5], 1.dp.toPx())
                    drawCircle(if ((row + column) % 2 == 0) Color(0xFFFFD58A) else Color(0xFF91E7C2), 4.dp.toPx(), points[index])
                }
            }
        }
    }
}

@Composable
private fun UniverseSlider(label: String, value: Float, min: Float, max: Float, unit: String, onChange: (Float) -> Unit) {
    Column(Modifier.padding(vertical = 5.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, color = Color.White, fontSize = 12.sp)
            Text("%.2f %s".format(value, unit), color = UniverseCyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
        Slider(value = value, onValueChange = onChange, valueRange = min..max,
            colors = SliderDefaults.colors(thumbColor = UniverseCyan, activeTrackColor = UniverseCyan, inactiveTrackColor = Color(0xFF24344A)))
    }
}

@Composable
private fun UniverseMetric(label: String, value: String, formula: String) {
    Surface(color = UniversePanel, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(label, color = UniverseMuted, fontSize = 10.sp)
                Text(formula, color = UniverseMuted, fontSize = 9.sp)
            }
            Text(value, color = Color(0xFF91E7C2), fontSize = 14.sp, fontWeight = FontWeight.Bold)
        }
    }
}
