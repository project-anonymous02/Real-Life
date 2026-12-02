package com.nata.reallife

import android.os.Bundle
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.*

val Ink = Color(0xFF080D18)
val Panel = Color(0xFF111B2B)
val Line = Color(0xFF24344A)
val Cyan = Color(0xFF54D9E8)
val Mint = Color(0xFF91E7C2)
val Muted = Color(0xFF91A2B8)

data class ExperimentRecord(
    val id: String,
    val title: String,
    val question: String,
    val observation: String,
    val updatedAt: Long
)

private fun loadExperiments(prefs: android.content.SharedPreferences): List<ExperimentRecord> {
    val raw = prefs.getString("experiments", "[]") ?: "[]"
    return try {
        val array = JSONArray(raw)
        buildList {
            for (index in 0 until array.length()) {
                val item = array.getJSONObject(index)
                add(ExperimentRecord(
                    id = item.getString("id"),
                    title = item.optString("title"),
                    question = item.optString("question"),
                    observation = item.optString("observation"),
                    updatedAt = item.optLong("updatedAt")
                ))
            }
        }.sortedByDescending { it.updatedAt }
    } catch (_: Exception) {
        // Keep the original payload recoverable before the normal save effect writes a clean list.
        if (raw.isNotBlank() && raw != "[]") {
            prefs.edit()
                .putString("experiments_corrupt_backup", raw)
                .putBoolean("experiments_recovery_needed", true)
                .apply()
        }
        emptyList()
    }
}

private fun saveExperiments(prefs: android.content.SharedPreferences, experiments: List<ExperimentRecord>) {
    val array = JSONArray()
    experiments.forEach { experiment ->
        array.put(JSONObject().apply {
            put("id", experiment.id)
            put("title", experiment.title)
            put("question", experiment.question)
            put("observation", experiment.observation)
            put("updatedAt", experiment.updatedAt)
        })
    }
    prefs.edit().putString("experiments", array.toString()).apply()
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { RealLifeApp() }
    }
}

@Composable
fun RealLifeApp() {
    var tab by remember { mutableStateOf(0) }
    var selected by remember { mutableStateOf("Gravity") }
    var gravity by remember { mutableFloatStateOf(9.8f) }
    var mass by remember { mutableFloatStateOf(5f) }
    var speed by remember { mutableFloatStateOf(3f) }
    var running by remember { mutableStateOf(true) }
    val context = LocalContext.current
    val notebookPrefs = remember(context) {
        context.getSharedPreferences("real_life_notebook", android.content.Context.MODE_PRIVATE)
    }
    var noteQuestion by remember { mutableStateOf(notebookPrefs.getString("question", "") ?: "") }
    var noteObservation by remember { mutableStateOf(notebookPrefs.getString("observation", "") ?: "") }
    var experiments by remember { mutableStateOf(loadExperiments(notebookPrefs)) }
    LaunchedEffect(experiments) { saveExperiments(notebookPrefs, experiments) }
    LaunchedEffect(noteQuestion, noteObservation) {
        notebookPrefs.edit()
            .putString("question", noteQuestion)
            .putString("observation", noteObservation)
            .apply()
    }
    MaterialTheme(colorScheme = darkColorScheme(background = Ink, surface = Panel, primary = Cyan, secondary = Mint)) {
        Scaffold(containerColor = Ink, bottomBar = {
            NavigationBar(containerColor = Panel, contentColor = Muted) {
                val labels = listOf("Explore", "Lab", "Orbit", "Theory", "Notes", "3D")
                val icons = listOf(Icons.Default.Explore, Icons.Default.Science, Icons.Default.Public, Icons.Default.AutoStories, Icons.Default.MenuBook, Icons.Default.Explore)
                labels.forEachIndexed { i, label ->
                    NavigationBarItem(selected = tab == i, onClick = { tab = i },
                        icon = { Icon(icons[i], null) },
                        label = { Text(label, fontSize = 9.sp) }, colors = NavigationBarItemDefaults.colors(selectedIconColor = Cyan, selectedTextColor = Cyan, indicatorColor = Color(0xFF20384A)))
                }
            }
        }) { pad ->
            Column(Modifier.fillMaxSize().padding(pad).background(Brush.verticalGradient(listOf(Color(0xFF0D1A2A), Ink))).padding(horizontal = 18.dp)) {
                Row(Modifier.fillMaxWidth().padding(top = 18.dp, bottom = 18.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(38.dp).background(Color(0xFF153345), RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) { Icon(Icons.Default.BubbleChart, null, tint = Cyan) }
                    Spacer(Modifier.width(10.dp))
                    Column { Text("REAL LIFE", fontWeight = FontWeight.Black, letterSpacing = 2.sp, color = Color.White); Text("A universe on your fingertips", fontSize = 11.sp, color = Muted) }
                    Spacer(Modifier.weight(1f))
                    Text("v1.1", color = Muted, fontSize = 11.sp)
                }
                when (tab) {
                    0 -> ExploreScreen(onLab = { tab = 1 }, onTheory = { tab = 3 })
                    1 -> LabScreen(selected, { selected = it }, gravity, { gravity = it }, mass, { mass = it }, speed, { speed = it }, running, { running = it })
                    2 -> UniverseSimulatorScreen()
                    3 -> TheoryScreen()
                    4 -> NotesScreen(
                        question = noteQuestion,
                        onQuestionChange = { noteQuestion = it },
                        observation = noteObservation,
                        onObservationChange = { noteObservation = it },
                        experiments = experiments,
                        onSaveExperiment = { id, title ->
                            val record = ExperimentRecord(id ?: UUID.randomUUID().toString(), title.trim(), noteQuestion.trim(), noteObservation.trim(), System.currentTimeMillis())
                            experiments = (experiments.filterNot { it.id == record.id } + record).sortedByDescending { it.updatedAt }
                        },
                        onDeleteExperiment = { id -> experiments = experiments.filterNot { it.id == id } },
                        onEditExperiment = { record -> noteQuestion = record.question; noteObservation = record.observation }
                    )
                    5 -> Scientific3DScreen()
                }
            }
        }
    }
}

@Composable
fun ExploreScreen(onLab: () -> Unit, onTheory: () -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Text("Understand the\nunobservable.", fontSize = 31.sp, lineHeight = 36.sp, fontWeight = FontWeight.Bold, color = Color.White)
        Spacer(Modifier.height(10.dp))
        Text("Build experiments, bend parameters, and explore where established physics meets open questions.", color = Muted, fontSize = 14.sp, lineHeight = 21.sp)
        Spacer(Modifier.height(20.dp))
        Box(Modifier.fillMaxWidth().height(190.dp).background(Brush.linearGradient(listOf(Color(0xFF153B52), Color(0xFF18233F), Color(0xFF251D43))), RoundedCornerShape(24.dp))) {
            Canvas(Modifier.fillMaxSize()) {
                val c = Offset(size.width * .72f, size.height * .48f)
                for (i in 1..5) drawCircle(Cyan.copy(alpha = .10f), size.minDimension * i * .105f, c, style = androidx.compose.ui.graphics.drawscope.Stroke(1.dp.toPx()))
                drawCircle(Color(0xFFFFD58A), 19.dp.toPx(), c)
                drawCircle(Cyan, 4.dp.toPx(), Offset(size.width*.28f,size.height*.25f))
                drawCircle(Mint, 3.dp.toPx(), Offset(size.width*.43f,size.height*.78f))
                drawCircle(Color.White.copy(alpha=.8f), 2.dp.toPx(), Offset(size.width*.12f,size.height*.62f))
            }
            Column(Modifier.align(Alignment.BottomStart).padding(18.dp)) {
                Text("THE EXPERIMENTAL PLAYGROUND", color = Cyan, fontSize = 9.sp, letterSpacing = 1.5.sp, fontWeight = FontWeight.Bold)
                Text("Reality is a model.\nStart testing it.", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold, lineHeight = 24.sp)
            }
        }
        Spacer(Modifier.height(22.dp))
        SectionTitle("START EXPLORING", "Choose a dimension")
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            FeatureTile("2D LAB", "Motion & fields", Icons.Default.Science, Modifier.weight(1f), onLab)
            FeatureTile("THEORY SPACE", "Open hypotheses", Icons.Default.AllInclusive, Modifier.weight(1f), onTheory)
        }
        Spacer(Modifier.height(20.dp))
        SectionTitle("CURATED EXPERIMENTS", "From tangible to theoretical")
        ExperimentCard("01", "Atomic structure", "Explore probability clouds and energy levels", "QUANTUM")
        ExperimentCard("02", "Gravity playground", "Change mass and gravitational acceleration", "CLASSICAL")
        ExperimentCard("03", "Double-slit model", "See how interference patterns emerge", "QUANTUM")
        ExperimentCard("04", "Multiverse explorer", "Compare branching-universe toy models", "SPECULATIVE")
        Spacer(Modifier.height(18.dp))
        Text("Models are educational approximations. A simulation is not evidence that a hypothesis is true.", color = Muted, fontSize = 11.sp, lineHeight = 16.sp)
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
fun LabScreen(selected: String, onSelect: (String)->Unit, gravity: Float, setGravity:(Float)->Unit, mass:Float,setMass:(Float)->Unit,speed:Float,setSpeed:(Float)->Unit,running:Boolean,setRunning:(Boolean)->Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Text("Experiment lab", color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.Bold)
        Text("Change variables. Observe the model.", color = Muted, fontSize = 13.sp)
        Spacer(Modifier.height(14.dp))
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Gravity","Atom","Double slit","Multiverse","Projectile","Pendulum","Gravity field","Escape velocity").forEach { item ->
                FilterChip(selected == item, { onSelect(item) }, label = { Text(item) }, colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Color(0xFF1C4655), selectedLabelColor = Cyan))
            }
        }
        Spacer(Modifier.height(12.dp))
        if (selected in listOf("Gravity", "Atom", "Double slit", "Multiverse")) {
        Surface(color = Panel, shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) { Text(selected.uppercase(), color = Cyan, fontWeight = FontWeight.Bold, letterSpacing = 1.sp, fontSize = 11.sp); Spacer(Modifier.weight(1f)); Text("LIVE MODEL", color = Mint, fontSize = 9.sp) }
                Spacer(Modifier.height(8.dp))
                SimulationCanvas(selected, gravity, mass, speed, running, Modifier.fillMaxWidth().height(220.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(if (running) "Simulation running" else "Simulation paused", color = Muted, fontSize = 11.sp)
                    TextButton(onClick = { setRunning(!running) }) { Icon(if(running) Icons.Default.Pause else Icons.Default.PlayArrow, null); Text(if(running) "Pause" else "Resume") }
                }
            }
        }
        }
        Spacer(Modifier.height(14.dp))
        when(selected) {
            "Gravity" -> {
                ParameterSlider("Gravitational acceleration", gravity, 0f, 25f, "m/s²", setGravity)
                ParameterSlider("Test mass", mass, 0.5f, 20f, "kg", setMass)
                ParameterSlider("Initial velocity", speed, 0f, 15f, "m/s", setSpeed)
                val force = mass * gravity
                MetricRow("Weight force", "%.2f N".format(force), "F = m × g")
                MetricRow("Free-fall distance after 2 s", "%.2f m".format(.5f*gravity*4f), "s = ½gt²")
            }
            "Atom" -> { MetricRow("Representation", "Probability cloud", "Illustrative orbital model"); MetricRow("Core concept", "Quantized energy", "Energy levels are discrete") }
            "Double slit" -> { MetricRow("Pattern", "Interference", "Wave amplitude model"); MetricRow("Interpretation", "Probability", "Not a which-path detector") }
            "Projectile" -> ProjectilePlayground()
            "Pendulum" -> PendulumPlayground()
            "Gravity field" -> GravityFieldPlayground()
            "Escape velocity" -> EscapeVelocityPlayground()
            else -> { MetricRow("Scenario", "Branching model", "Hypothetical visualization"); MetricRow("Evidence status", "Unconfirmed", "No direct multiverse observation") }
        }
        Spacer(Modifier.height(14.dp))
        Text("MODEL NOTES", color = Cyan, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
        Text("This is a simplified learning model, not a precision research instrument. Change one parameter at a time and compare the predicted outcomes.", color = Muted, fontSize = 12.sp, lineHeight = 18.sp)
        Spacer(Modifier.height(20.dp))
    }
}

@Composable
private fun ProjectilePlayground() {
    var speed by remember { mutableFloatStateOf(30f) }
    var angle by remember { mutableFloatStateOf(45f) }
    var gravity by remember { mutableFloatStateOf(PhysicsEngine.STANDARD_GRAVITY.toFloat()) }
    val result = remember(speed, angle, gravity) {
        PhysicsEngine.projectileSummary(speed.toDouble(), Math.toRadians(angle.toDouble()), gravity.toDouble())
    }
    Text("PROJECTILE MOTION", color = Cyan, fontSize = 10.sp, fontWeight = FontWeight.Bold)
    Text("Ideal launch and landing at equal height. Air resistance is omitted.", color = Muted, fontSize = 11.sp)
    Spacer(Modifier.height(8.dp))
    ProjectileTrajectory(speed, angle, gravity)
    ParameterSlider("Initial speed", speed, 1f, 100f, "m/s") { speed = it }
    ParameterSlider("Launch angle", angle, 1f, 89f, "°") { angle = it }
    ParameterSlider("Gravity", gravity, 0.1f, 25f, "m/s²") { gravity = it }
    MetricRow("Flight time", "%.2f s".format(result.flightTime), "t = 2v₀ sin(θ) / g")
    MetricRow("Horizontal range", "%.2f m".format(result.range), "R = v₀² sin(2θ) / g")
    MetricRow("Maximum height", "%.2f m".format(result.maxHeight), "H = v₀² sin²(θ) / 2g")
}

@Composable
private fun ProjectileTrajectory(speed: Float, angle: Float, gravity: Float) {
    val result = remember(speed, angle, gravity) {
        PhysicsEngine.projectileSummary(speed.toDouble(), Math.toRadians(angle.toDouble()), gravity.toDouble())
    }
    Canvas(Modifier.fillMaxWidth().height(150.dp).background(Color(0xFF0A1422), RoundedCornerShape(14.dp))) {
        val left = 14.dp.toPx(); val right = size.width - 14.dp.toPx()
        val base = size.height - 18.dp.toPx(); val top = 14.dp.toPx()
        drawLine(Muted.copy(alpha = .65f), Offset(left, base), Offset(right, base), 1.dp.toPx())
        drawLine(Muted.copy(alpha = .35f), Offset(left, base), Offset(left, top), 1.dp.toPx())
        val maxH = result.maxHeight.coerceAtLeast(0.01)
        val maxR = result.range.coerceAtLeast(0.01)
        val pts = (0..64).map { i ->
            val t = result.flightTime * i / 64.0
            val state = PhysicsEngine.projectileAt(t, speed.toDouble() * cos(Math.toRadians(angle.toDouble())), speed.toDouble() * sin(Math.toRadians(angle.toDouble())), gravity.toDouble())
            Offset(left + ((right-left) * (state.x / maxR).toFloat()), base - ((base-top) * (state.y / maxH).toFloat()))
        }
        for (i in 0 until pts.lastIndex) drawLine(Cyan, pts[i], pts[i+1], 2.5.dp.toPx())
        drawCircle(Mint, 4.dp.toPx(), pts.first())
        drawCircle(Color(0xFFFFD58A), 4.dp.toPx(), pts.last())
    }
}

@Composable
private fun PendulumPlayground() {
    var length by remember { mutableFloatStateOf(1f) }
    var gravity by remember { mutableFloatStateOf(PhysicsEngine.STANDARD_GRAVITY.toFloat()) }
    var angle by remember { mutableFloatStateOf(20f) }
    val period = remember(length, gravity) { PhysicsEngine.pendulumPeriod(length.toDouble(), gravity.toDouble()) }
    Text("SIMPLE PENDULUM", color = Cyan, fontSize = 10.sp, fontWeight = FontWeight.Bold)
    Text("Small-angle period approximation. Ideal string, point mass, no damping.", color = Muted, fontSize = 11.sp)
    Spacer(Modifier.height(8.dp))
    PendulumDiagram(length, angle)
    ParameterSlider("String length", length, 0.1f, 10f, "m") { length = it }
    ParameterSlider("Gravity", gravity, 0.1f, 25f, "m/s²") { gravity = it }
    ParameterSlider("Displacement angle", angle, 1f, 45f, "°") { angle = it }
    MetricRow("Period", "%.3f s".format(period), "T ≈ 2π√(L/g)")
    MetricRow("Frequency", "%.3f Hz".format(1.0 / period), "f = 1/T")
}

@Composable
private fun PendulumDiagram(length: Float, angle: Float) {
    Canvas(Modifier.fillMaxWidth().height(150.dp).background(Color(0xFF0A1422), RoundedCornerShape(14.dp))) {
        val pivot = Offset(size.width * .5f, 18.dp.toPx())
        val rope = (length / 10f * 80f + 30f).dp.toPx()
        val rad = Math.toRadians(angle.toDouble())
        val bob = Offset(pivot.x + sin(rad).toFloat() * rope, pivot.y + cos(rad).toFloat() * rope)
        drawCircle(Muted, 4.dp.toPx(), pivot)
        drawLine(Cyan, pivot, bob, 2.dp.toPx())
        drawCircle(Mint, 12.dp.toPx(), bob)
        drawLine(Muted.copy(alpha=.35f), pivot, Offset(pivot.x, pivot.y + rope + 12.dp.toPx()), 1.dp.toPx())
    }
}

@Composable
private fun GravityFieldPlayground() {
    var mass by remember { mutableFloatStateOf(5.972e24f) }
    var distance by remember { mutableFloatStateOf(6.371e6f) }
    val acceleration = remember(mass, distance) { PhysicsEngine.gravitationalAcceleration(mass.toDouble(), distance.toDouble()) }
    Text("GRAVITATIONAL FIELD", color = Cyan, fontSize = 10.sp, fontWeight = FontWeight.Bold)
    Text("Newtonian field strength outside a spherical mass.", color = Muted, fontSize = 11.sp)
    ParameterSlider("Central mass", mass / 1e24f, 0.1f, 20f, "×10²⁴ kg") { mass = it * 1e24f }
    ParameterSlider("Distance from center", distance / 1e6f, 0.1f, 100f, "×10⁶ m") { distance = it * 1e6f }
    MetricRow("Field acceleration", "%.4f m/s²".format(acceleration), "g(r) = GM/r²")
    MetricRow("Relative to Earth g", "%.4f×".format(acceleration / PhysicsEngine.STANDARD_GRAVITY), "g / 9.80665")
    Text("Distance is measured from the body's center, not from its surface.", color = Muted, fontSize = 10.sp)
}

@Composable
private fun EscapeVelocityPlayground() {
    var mass by remember { mutableFloatStateOf(5.972e24f) }
    var radius by remember { mutableFloatStateOf(6.371e6f) }
    val velocity = remember(mass, radius) { PhysicsEngine.escapeVelocity(mass.toDouble(), radius.toDouble()) }
    Text("ESCAPE VELOCITY", color = Cyan, fontSize = 10.sp, fontWeight = FontWeight.Bold)
    Text("Ideal minimum speed from a spherical body's surface, ignoring atmosphere and rotation.", color = Muted, fontSize = 11.sp)
    ParameterSlider("Body mass", mass / 1e24f, 0.1f, 20f, "×10²⁴ kg") { mass = it * 1e24f }
    ParameterSlider("Body radius", radius / 1e6f, 0.1f, 100f, "×10⁶ m") { radius = it * 1e6f }
    MetricRow("Escape velocity", "%.3f km/s".format(velocity / 1000.0), "vₑ = √(2GM/R)")
    MetricRow("Schwarzschild radius", "%.6f m".format(PhysicsEngine.schwarzschildRadius(mass.toDouble())), "rₛ = 2GM/c²")
}

@Composable
fun SimulationCanvas(type:String,g:Float,m:Float,v:Float,running:Boolean,modifier:Modifier=Modifier) {
    var phase by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(running) {
        if (running) {
            var previousFrame = 0L
            while (true) {
                withFrameNanos { frameTime ->
                    if (previousFrame != 0L) phase = (phase + (frameTime - previousFrame) / 5_000_000_000f) % 1f
                    previousFrame = frameTime
                }
            }
        }
    }
    Canvas(modifier.background(Color(0xFF0A1422), RoundedCornerShape(16.dp))) {
        val w=size.width; val h=size.height
        for(i in 0..8) for(j in 0..5) drawCircle(Color(0xFF26384C),1.2.dp.toPx(),Offset(w*i/8f,h*j/5f))
        when(type) {
            "Gravity" -> {
                val cx=w*.5f; val floor=h*.84f
                drawLine(Color.White.copy(alpha=.45f),Offset(w*.12f,floor),Offset(w*.88f,floor),2.dp.toPx())
                val t=phase*1.5f
                val fallMeters=(v*t + .5f*g*t*t).coerceAtLeast(0f)
                val y=(h*.18f + fallMeters*2.2f.dp.toPx()).coerceAtMost(floor-12.dp.toPx())
                drawCircle(Color(0xFFFFD58A), (8f + m*.35f).dp.toPx(),Offset(cx,y))
                val forceLength=(m*g*.035f).coerceIn(8f,70f).dp.toPx()
                drawLine(Cyan,Offset(cx,y+12.dp.toPx()),Offset(cx,y+12.dp.toPx()+forceLength),3.dp.toPx())
                drawLine(Cyan,Offset(cx-5.dp.toPx(),y+forceLength+7.dp.toPx()),Offset(cx,y+forceLength+12.dp.toPx()),2.dp.toPx())
                drawLine(Cyan,Offset(cx+5.dp.toPx(),y+forceLength+7.dp.toPx()),Offset(cx,y+forceLength+12.dp.toPx()),2.dp.toPx())
            }
            "Atom" -> {
                val c=Offset(w/2,h/2)
                drawCircle(Color(0xFFFFD58A),9.dp.toPx(),c)
                for(i in 0..2) rotate(i*60f,c) { drawOval(Cyan.copy(alpha=.55f),topLeft=Offset(c.x-105.dp.toPx(),c.y-35.dp.toPx()),size=androidx.compose.ui.geometry.Size(210.dp.toPx(),70.dp.toPx()),style=androidx.compose.ui.graphics.drawscope.Stroke(1.5.dp.toPx())) }
                for(i in 0..34) { val a=i*2.399f; val r=(18+(i%9)*8).dp.toPx(); drawCircle(Mint.copy(alpha=.35f),2.dp.toPx(),Offset(c.x+cos(a)*r,c.y+sin(a)*r*.55f)) }
            }
            "Double slit" -> {
                val x=w*.38f
                drawLine(Muted,Offset(x,h*.18f),Offset(x,h*.44f),8.dp.toPx()); drawLine(Muted,Offset(x,h*.56f),Offset(x,h*.82f),8.dp.toPx())
                for(i in 0..5) drawCircle(Cyan.copy(alpha=.35f), (28+i*18).dp.toPx(),Offset(w*.75f,h*.5f),style=androidx.compose.ui.graphics.drawscope.Stroke(1.dp.toPx()))
                for(i in 0..50) { val yy=(i/50f)*h; val intensity=(.5f+.5f*cos((yy-h*.5f)/h*45)).pow(2); drawLine(Mint.copy(alpha=intensity*.8f),Offset(w*.82f,yy),Offset(w*.82f+intensity*25,yy),2.dp.toPx()) }
            }
            else -> {
                val c=Offset(w*.5f,h*.5f)
                drawCircle(Cyan,8.dp.toPx(),c)
                for(i in 0..5) {
                    val a=i*PI.toFloat()/3f
                    val p=Offset(c.x+cos(a)*w*.28f,c.y+sin(a)*h*.28f)
                    drawLine(Cyan.copy(alpha=.5f),c,p,1.5.dp.toPx())
                    drawCircle(if(i%2==0) Mint else Color(0xFFFFD58A),10.dp.toPx(),p)
                    drawCircle(Cyan.copy(alpha=.18f),22.dp.toPx(),p,style=androidx.compose.ui.graphics.drawscope.Stroke(1.dp.toPx()))
                }
            }
        }
    }
}

@Composable
fun TheoryScreen() {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Text("Theory space", color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.Bold)
        Text("Explore ideas at the edge of current knowledge.", color = Muted, fontSize = 13.sp)
        Spacer(Modifier.height(16.dp))
        TheoryCard("MULTIVERSE", "Eternal inflation", "Some inflationary models allow inflation to continue in distant regions while ending locally in bubble-like regions. This is a theoretical consequence of particular models, not an observed map of other universes.", "SPECULATIVE COSMOLOGY")
        TheoryCard("QUANTUM", "Many-worlds interpretation", "An interpretation of quantum mechanics in which the universal wavefunction evolves without collapse. It is conceptually distinct from inflationary bubble universes and is not a spatial galaxy catalogue.", "QUANTUM INTERPRETATION")
        TheoryCard("EXTRA DIMENSIONS", "Brane-world scenarios", "Some high-dimensional theories model our observable universe as a lower-dimensional brane. Other branes or sectors are hypothetical and have no measured positions or distances.", "THEORETICAL FRAMEWORK")
        TheoryCard("COSMOLOGY", "Cosmic inflation", "A very early period of accelerated expansion proposed to explain large-scale properties of the observable universe. Inflation is a research framework; its detailed mechanism remains under study.", "RESEARCH AREA")
        TheoryCard("GRAVITY", "Quantum gravity", "Research seeks a consistent description of gravity at quantum scales. String theory and loop quantum gravity are prominent approaches.", "OPEN PROBLEM")
        TheoryCard("PARTICLES", "Standard Model limits", "The Standard Model describes known elementary particles and three interactions, but does not include a quantum theory of gravity or explain dark matter.", "ESTABLISHED + GAPS")
        TheoryCard("SPACETIME", "Wormholes", "Mathematical solutions in general relativity can contain bridge-like geometries. Traversable wormholes remain hypothetical.", "THEORETICAL")
        Spacer(Modifier.height(12.dp))
        Text("Multiverse proposals are separate theoretical frameworks. They are not interchangeable, and no other universe has a measured position, distance, or confirmed observational detection.", color = Muted, fontSize = 11.sp)
    }
}

@Composable
fun NotesScreen(
    question: String,
    onQuestionChange: (String) -> Unit,
    observation: String,
    onObservationChange: (String) -> Unit,
    experiments: List<ExperimentRecord>,
    onSaveExperiment: (String?, String) -> Unit,
    onDeleteExperiment: (String) -> Unit,
    onEditExperiment: (ExperimentRecord) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var editingId by remember { mutableStateOf<String?>(null) }
    var pendingDelete by remember { mutableStateOf<ExperimentRecord?>(null) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Text("Research notebook", color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.Bold)
        Text("Save, revisit, and refine your experiments.", color = Muted, fontSize = 13.sp)
        Spacer(Modifier.height(14.dp))
        OutlinedTextField(title, { title = it }, label = { Text("Experiment title") }, modifier = Modifier.fillMaxWidth(), colors = fieldColors(), singleLine = true)
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(question, onQuestionChange, label = { Text("Research question") }, modifier = Modifier.fillMaxWidth(), colors = fieldColors())
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(observation, onObservationChange, label = { Text("Observation / hypothesis") }, modifier = Modifier.fillMaxWidth().height(125.dp), colors = fieldColors())
        Spacer(Modifier.height(10.dp))
        Button(
            onClick = {
                onSaveExperiment(editingId, title.ifBlank { "Untitled experiment" })
                title = ""
                editingId = null
                onQuestionChange("")
                onObservationChange("")
            },
            enabled = question.isNotBlank() || observation.isNotBlank(),
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF174B59), contentColor = Cyan)
        ) {
            Icon(Icons.Default.Save, null)
            Spacer(Modifier.width(8.dp))
            Text(if (editingId == null) "Save experiment" else "Update experiment")
        }
        if (editingId != null) {
            TextButton(onClick = { editingId = null; title = ""; onQuestionChange(""); onObservationChange("") }) { Text("Cancel editing", color = Muted) }
        }
        Spacer(Modifier.height(18.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("SAVED EXPERIMENTS", color = Cyan, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            Spacer(Modifier.weight(1f))
            Text("${experiments.size}", color = Mint, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(8.dp))
        if (experiments.isEmpty()) {
            Surface(color = Panel, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                Text("No saved experiments yet. Add a title, question, and observation, then save it here.", color = Muted, fontSize = 12.sp, lineHeight = 18.sp, modifier = Modifier.padding(14.dp))
            }
        } else {
            experiments.forEach { experiment ->
                Surface(color = Panel, shape = RoundedCornerShape(15.dp), modifier = Modifier.fillMaxWidth().padding(bottom = 9.dp)) {
                    Column(Modifier.padding(13.dp)) {
                        Text(experiment.title, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(5.dp))
                        Text(experiment.question.ifBlank { "No research question" }, color = Cyan, fontSize = 12.sp)
                        Spacer(Modifier.height(4.dp))
                        Text(experiment.observation.ifBlank { "No observation recorded" }, color = Muted, fontSize = 11.sp, lineHeight = 16.sp)
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            TextButton(onClick = {
                                title = experiment.title
                                editingId = experiment.id
                                onEditExperiment(experiment)
                            }) { Icon(Icons.Default.Edit, null); Text("Edit") }
                            TextButton(onClick = { pendingDelete = experiment }) { Icon(Icons.Default.DeleteOutline, null, tint = Color(0xFFFF9B9B)); Text("Delete", color = Color(0xFFFF9B9B)) }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        Text("Autosaved locally. Saved experiments remain on this device after restarting the app.", color = Mint, fontSize = 11.sp)
        Spacer(Modifier.height(16.dp))
        Text("SCIENTIFIC METHOD", color = Cyan, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        listOf("1. Ask a focused question", "2. State a testable hypothesis", "3. Change one variable", "4. Record the result", "5. Compare with the model").forEach { Text(it, color = Color.White, fontSize = 13.sp, modifier = Modifier.padding(vertical = 6.dp)) }
    }
    pendingDelete?.let { experiment ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("Delete experiment?") },
            text = { Text("\"${experiment.title}\" will be removed from this device.") },
            confirmButton = { TextButton(onClick = { onDeleteExperiment(experiment.id); pendingDelete = null }) { Text("Delete", color = Color(0xFFFF9B9B)) } },
            dismissButton = { TextButton(onClick = { pendingDelete = null }) { Text("Cancel") } },
            containerColor = Panel,
            titleContentColor = Color.White,
            textContentColor = Muted
        )
    }
}

@Composable
fun fieldColors() = OutlinedTextFieldDefaults.colors(focusedBorderColor=Cyan, unfocusedBorderColor=Line, focusedLabelColor=Cyan, unfocusedLabelColor=Muted, focusedTextColor=Color.White, unfocusedTextColor=Color.White)

@Composable
fun SectionTitle(kicker:String,title:String) { Column { Text(kicker,color=Cyan,fontSize=9.sp,fontWeight=FontWeight.Bold,letterSpacing=1.4.sp); Text(title,color=Color.White,fontSize=18.sp,fontWeight=FontWeight.Bold) }; Spacer(Modifier.height(10.dp)) }

@Composable
fun FeatureTile(title:String,subtitle:String,icon:androidx.compose.ui.graphics.vector.ImageVector,modifier:Modifier,onClick:()->Unit) {
    Surface(modifier.clickable(onClick=onClick),color=Panel,shape=RoundedCornerShape(18.dp)) { Column(Modifier.padding(14.dp)) { Icon(icon,null,tint=Cyan,modifier=Modifier.size(24.dp)); Spacer(Modifier.height(12.dp)); Text(title,color=Color.White,fontWeight=FontWeight.Bold,fontSize=12.sp); Text(subtitle,color=Muted,fontSize=10.sp) } }
}

@Composable
fun ExperimentCard(number:String,title:String,description:String,tag:String) {
    Surface(color=Panel,shape=RoundedCornerShape(15.dp),modifier=Modifier.fillMaxWidth().padding(bottom=8.dp)) {
        Row(Modifier.padding(13.dp),verticalAlignment=Alignment.CenterVertically) {
            Text(number,color=Cyan,fontSize=13.sp,fontWeight=FontWeight.Bold)
            Spacer(Modifier.width(13.dp))
            Column(Modifier.weight(1f)) { Text(title,color=Color.White,fontWeight=FontWeight.SemiBold,fontSize=13.sp); Text(description,color=Muted,fontSize=10.sp) }
            Text(tag,color=Mint,fontSize=8.sp,fontWeight=FontWeight.Bold)
        }
    }
}

@Composable
fun TheoryCard(tag:String,title:String,description:String,status:String) {
    Surface(color=Panel,shape=RoundedCornerShape(17.dp),modifier=Modifier.fillMaxWidth().padding(bottom=10.dp)) {
        Column(Modifier.padding(15.dp)) {
            Row(verticalAlignment=Alignment.CenterVertically) { Text(tag,color=Cyan,fontSize=9.sp,fontWeight=FontWeight.Bold,letterSpacing=1.sp); Spacer(Modifier.weight(1f)); Text(status,color=Mint,fontSize=8.sp,fontWeight=FontWeight.Bold) }
            Spacer(Modifier.height(7.dp)); Text(title,color=Color.White,fontSize=17.sp,fontWeight=FontWeight.Bold)
            Spacer(Modifier.height(5.dp)); Text(description,color=Muted,fontSize=12.sp,lineHeight=18.sp)
        }
    }
}

@Composable
fun ParameterSlider(label:String,value:Float,min:Float,max:Float,unit:String,onChange:(Float)->Unit) {
    Column(Modifier.padding(vertical=5.dp)) {
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween) { Text(label,color=Color.White,fontSize=12.sp); Text("%.1f %s".format(value,unit),color=Cyan,fontSize=12.sp,fontWeight=FontWeight.Bold) }
        Slider(value,onChange,valueRange=min..max,colors=SliderDefaults.colors(thumbColor=Cyan,activeTrackColor=Cyan,inactiveTrackColor=Line))
    }
}

@Composable
fun MetricRow(label:String,value:String,formula:String) {
    Surface(color=Panel,shape=RoundedCornerShape(12.dp),modifier=Modifier.fillMaxWidth().padding(vertical=4.dp)) {
        Row(Modifier.padding(12.dp),verticalAlignment=Alignment.CenterVertically) { Column(Modifier.weight(1f)) { Text(label,color=Muted,fontSize=10.sp); Text(formula,color=Muted,fontSize=9.sp) }; Text(value,color=Mint,fontSize=14.sp,fontWeight=FontWeight.Bold) }
    }
}
