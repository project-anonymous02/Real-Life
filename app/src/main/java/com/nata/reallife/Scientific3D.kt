package com.nata.reallife

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.sceneview.SceneView
import io.github.sceneview.rememberCameraManipulator
import io.github.sceneview.rememberCameraNode
import io.github.sceneview.rememberEngine
import io.github.sceneview.rememberMainLightNode
import io.github.sceneview.rememberMaterialLoader
import io.github.sceneview.math.Position
import kotlin.math.PI
import kotlin.math.acos
import kotlin.math.cos
import kotlin.math.ln
import kotlin.math.sin
import kotlin.math.sqrt

private data class PlanetSpec(val name:String,val orbitAu:Double,val periodDays:Double,val visualRadius:Float,val color:Color,val summary:String)
private val planets = listOf(
 PlanetSpec("Mercury",.387,87.969,.045f,Color(0xFF9A9690),"Smallest planet; a short 88-day orbit."),
 PlanetSpec("Venus",.723,224.701,.065f,Color(0xFFE5B978),"Dense atmosphere and extreme surface temperatures."),
 PlanetSpec("Earth",1.0,365.256,.068f,Color(0xFF4C9FE8),"Our home planet; one astronomical unit from the Sun."),
 PlanetSpec("Mars",1.524,686.980,.055f,Color(0xFFCF765B),"A cold rocky planet with a thin carbon-dioxide atmosphere."),
 PlanetSpec("Jupiter",5.203,4332.59,.145f,Color(0xFFD8B18A),"The largest planet; a gas giant with many moons."),
 PlanetSpec("Saturn",9.537,10759.2,.125f,Color(0xFFE8D39B),"A gas giant surrounded by a broad ring system."),
 PlanetSpec("Uranus",19.191,30688.5,.095f,Color(0xFF8ED8D8),"An ice giant with an unusually tilted rotation axis."),
 PlanetSpec("Neptune",30.07,60182.0,.092f,Color(0xFF527FE5),"A distant ice giant with very fast winds.")
)
private const val AU_METERS=149_597_870_700.0
private const val SOLAR_MASS_KG=1.98847e30

@Composable
fun Scientific3DScreen() {
 var mode by remember { mutableStateOf("Solar System") }
 Column(Modifier.fillMaxSize()) {
  Text("Interactive 3D Lab",color=Color.White,fontSize=27.sp,fontWeight=FontWeight.Bold)
  Text("A shared 3D workspace for scientific scenes and experiments.",color=Muted,fontSize=13.sp)
  Spacer(Modifier.height(12.dp))
  Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(8.dp)) {
   listOf("Solar System","Gravity Field","Atom","NASA Models").forEach { item ->
    FilterChip(selected=mode==item,onClick={mode=item},label={Text(item)},colors=FilterChipDefaults.filterChipColors(selectedContainerColor=Color(0xFF1C4655),selectedLabelColor=Cyan))
   }
  }
  Spacer(Modifier.height(8.dp))
  when(mode) {
   "Solar System" -> SolarSystem3DPanel()
   "Gravity Field" -> GravityField3DPanel()
   "Atom" -> Atom3DPanel()
   else -> NasaModelsScreen()
  }
 }
}

@Composable
private fun SolarSystem3DPanel() {
 var selectedPlanet by remember { mutableStateOf("Earth") }
 var running by remember { mutableStateOf(true) }
 var speedDaysPerSecond by remember { mutableFloatStateOf(20f) }
 var elapsedDays by remember { mutableFloatStateOf(0f) }
 val selected=planets.first { it.name==selectedPlanet }
 LaunchedEffect(running,speedDaysPerSecond) {
  var previous=0L
  while(running) {
   withFrameNanos { frame ->
    if(previous!=0L) elapsedDays=(elapsedDays+(frame-previous)/1_000_000_000f*speedDaysPerSecond)%36525f
    previous=frame
   }
  }
 }
 Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
  Text("SOLAR SYSTEM • 3D",color=Cyan,fontSize=10.sp,fontWeight=FontWeight.Bold,letterSpacing=1.2.sp)
  Text("Explore all eight planets in a live Newtonian orbital model.",color=Muted,fontSize=12.sp)
  Spacer(Modifier.height(10.dp))
  SolarSystemScene(elapsedDays)
  Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically) {
   Text("Simulation time: %.1f days".format(elapsedDays),color=Muted,fontSize=11.sp)
   Row(verticalAlignment=Alignment.CenterVertically) {
    TextButton(onClick={running=!running}) { Text(if(running)"Pause" else "Resume",color=Cyan) }
    TextButton(onClick={elapsedDays=0f;running=false}) { Text("Reset",color=Muted) }
   }
  }
  Slider(value=speedDaysPerSecond,onValueChange={speedDaysPerSecond=it},valueRange=1f..120f,colors=SliderDefaults.colors(thumbColor=Cyan,activeTrackColor=Cyan,inactiveTrackColor=Line))
  Text("Time speed: %.0f simulated days / real second".format(speedDaysPerSecond),color=Muted,fontSize=10.sp)
  Spacer(Modifier.height(8.dp))
  Text("SELECT A PLANET",color=Cyan,fontSize=10.sp,fontWeight=FontWeight.Bold)
  Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(7.dp)) {
   planets.forEach { p -> FilterChip(selected=selectedPlanet==p.name,onClick={selectedPlanet=p.name},label={Text(p.name)},colors=FilterChipDefaults.filterChipColors(selectedContainerColor=Color(0xFF1C4655),selectedLabelColor=Cyan)) }
  }
  Spacer(Modifier.height(8.dp))
  Surface(color=Panel,shape=RoundedCornerShape(16.dp),modifier=Modifier.fillMaxWidth()) {
   Column(Modifier.padding(13.dp)) {
    Text(selected.name,color=Color.White,fontSize=18.sp,fontWeight=FontWeight.Bold)
    Text(selected.summary,color=Muted,fontSize=11.sp,lineHeight=16.sp)
    Spacer(Modifier.height(9.dp))
    MetricRow("Mean orbital radius","%.3f AU".format(selected.orbitAu),"Distance from the Sun's center")
    MetricRow("Circular orbital speed","%.2f km/s".format(PhysicsEngine.circularOrbitSpeed(SOLAR_MASS_KG,selected.orbitAu*AU_METERS)/1000.0),"v = √(GM/r)")
    MetricRow("Orbital period","%.1f days".format(PhysicsEngine.circularOrbitPeriod(SOLAR_MASS_KG,selected.orbitAu*AU_METERS)/86400.0),"T = 2π√(r³/GM)")
   }
  }
  Spacer(Modifier.height(10.dp))
  Text("Scale note: orbital distances and planet sizes are compressed independently so the full system fits on a phone screen. Circular orbits and a fixed Sun are educational approximations; real planetary orbits are elliptical and mutually perturbed.",color=Muted,fontSize=10.sp,lineHeight=15.sp)
  Spacer(Modifier.height(18.dp))
 }
}

@Composable
private fun SolarSystemScene(elapsedDays:Float) {
 val engine=rememberEngine()
 val modelLoader=io.github.sceneview.rememberModelLoader(engine)
 val materialLoader=rememberMaterialLoader(engine)
 val sunMaterial=remember(materialLoader) { materialLoader.createColorInstance(Color(0xFFFFC76B)) }
 val orbitMaterial=remember(materialLoader) { materialLoader.createColorInstance(Color(0xFF42627D)) }
 val planetMaterials=remember(materialLoader) { planets.associate { it.name to materialLoader.createColorInstance(it.color) } }
 val orbitPaths=remember { planets.associate { p ->
  val r=(.38f+ln(p.orbitAu.toFloat()+1f)*.56f).coerceAtLeast(.45f)
  p.name to (0..96).map { i -> val a=i/96f*2f*PI.toFloat(); Position(cos(a)*r,0f,sin(a)*r) }
 } }
 Box(Modifier.fillMaxWidth().height(340.dp).background(Color(0xFF050A12),RoundedCornerShape(18.dp))) {
  SceneView(modifier=Modifier.fillMaxSize(),engine=engine,modelLoader=modelLoader,materialLoader=materialLoader,
   cameraNode=rememberCameraNode(engine) { position=Position(0f,3.2f,6.8f) },
   cameraManipulator=rememberCameraManipulator(),mainLightNode=rememberMainLightNode(engine) { intensity=100_000f }) {
   SphereNode(radius=.28f,materialInstance=sunMaterial,stacks=32,slices=32)
   planets.forEach { p ->
    val orbitRadius=(.38f+ln(p.orbitAu.toFloat()+1f)*.56f).coerceAtLeast(.45f)
    PathNode(points=orbitPaths.getValue(p.name),closed=true,materialInstance=orbitMaterial)
    val angle=(elapsedDays/p.periodDays.toFloat()*2f*PI.toFloat())%(2f*PI.toFloat())
    SphereNode(radius=p.visualRadius,materialInstance=planetMaterials.getValue(p.name),position=Position(cos(angle)*orbitRadius,0f,sin(angle)*orbitRadius),stacks=20,slices=20)
   }
  }
  Text("DRAG • ORBIT     PINCH • ZOOM",color=Color.White.copy(alpha=.75f),fontSize=9.sp,modifier=Modifier.align(Alignment.BottomCenter).padding(bottom=9.dp))
 }
}

@Composable
private fun GravityField3DPanel() {
 var massEarths by remember { mutableFloatStateOf(1f) }
 var distanceEarthRadii by remember { mutableFloatStateOf(1f) }
 val acceleration=PhysicsEngine.gravitationalAcceleration(massEarths.toDouble()*5.9722e24,distanceEarthRadii.toDouble()*6.371e6)
 Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
  Text("GRAVITY FIELD • 3D",color=Cyan,fontSize=10.sp,fontWeight=FontWeight.Bold,letterSpacing=1.2.sp)
  Text("Inspect a radial gravitational field around a spherical body.",color=Muted,fontSize=12.sp)
  Spacer(Modifier.height(10.dp))
  GravityFieldScene(massEarths, distanceEarthRadii)
  Spacer(Modifier.height(10.dp))
  ParameterSlider("Central mass",massEarths,.1f,10f,"Earth masses") { massEarths=it }
  ParameterSlider("Test-point distance",distanceEarthRadii,1f,10f,"Earth radii") { distanceEarthRadii=it }
  MetricRow("Field acceleration","%.4f m/s²".format(acceleration),"g(r) = GM/r²")
  MetricRow("Relative to Earth surface","%.4f×".format(acceleration/PhysicsEngine.STANDARD_GRAVITY),"g / 9.80665")
  Text("The central sphere and radial lines are a spatial visualization, not a metric-scale rendering. The calculation uses SI units and measures distance from the body's center.",color=Muted,fontSize=10.sp,lineHeight=15.sp)
  Spacer(Modifier.height(18.dp))
 }
}

@Composable
private fun GravityFieldScene(massEarths:Float, distanceEarthRadii:Float) {
 val engine=rememberEngine()
 val modelLoader=io.github.sceneview.rememberModelLoader(engine)
 val materialLoader=rememberMaterialLoader(engine)
 val bodyMaterial=remember(materialLoader) { materialLoader.createColorInstance(Color(0xFFDAA66B)) }
 val fieldMaterial=remember(materialLoader) { materialLoader.createColorInstance(Color(0xFF54D9E8)) }
 val probeMaterial=remember(materialLoader) { materialLoader.createColorInstance(Color(0xFF91E7C2)) }
 val probeDistance=(.72f+ln(distanceEarthRadii+.5f)*.78f).coerceIn(.8f,2.6f)
 val bodyRadius=(.35f+ln(massEarths+.5f)*.05f).coerceIn(.32f,.48f)
 Box(Modifier.fillMaxWidth().height(320.dp).background(Color(0xFF050A12),RoundedCornerShape(18.dp))) {
  SceneView(modifier=Modifier.fillMaxSize(),engine=engine,modelLoader=modelLoader,materialLoader=materialLoader,
   cameraNode=rememberCameraNode(engine) { position=Position(0f,2.6f,5.8f) },
   cameraManipulator=rememberCameraManipulator(),mainLightNode=rememberMainLightNode(engine) { intensity=90_000f }) {
   SphereNode(radius=bodyRadius,materialInstance=bodyMaterial,stacks=32,slices=32)
   val count=24
   for(i in 0 until count) {
    val phi=acos(1.0-2.0*(i+.5)/count); val theta=PI*(1.0+sqrt(5.0))*i
    val x=sin(phi)*cos(theta); val y=cos(phi); val z=sin(phi)*sin(theta)
    PathNode(points=listOf(Position((x*(bodyRadius+.05f)).toFloat(),(y*(bodyRadius+.05f)).toFloat(),(z*(bodyRadius+.05f)).toFloat()),Position((x*2.35).toFloat(),(y*2.35).toFloat(),(z*2.35).toFloat())),materialInstance=fieldMaterial)
   }
   SphereNode(radius=.085f,materialInstance=probeMaterial,position=Position(probeDistance,0f,0f),stacks=16,slices=16)
   PathNode(points=listOf(Position(bodyRadius+.06f,0f,0f),Position(probeDistance,0f,0f)),materialInstance=probeMaterial)
  }
  Text("FIELD LINES POINT TOWARD THE MASS",color=Color.White.copy(alpha=.75f),fontSize=9.sp,modifier=Modifier.align(Alignment.BottomCenter).padding(bottom=9.dp))
 }
}

private data class AtomSpec(val symbol:String,val name:String,val protons:Int,val neutrons:Int,val shells:List<Int>)

@Composable
private fun Atom3DPanel() {
 var selectedSymbol by remember { mutableStateOf("C") }
 val atom=when(selectedSymbol) { "H"->AtomSpec("H","Hydrogen",1,0,listOf(1)); "He"->AtomSpec("He","Helium",2,2,listOf(2)); else->AtomSpec("C","Carbon",6,6,listOf(2,4)) }
 Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
  Text("ATOMIC STRUCTURE • 3D",color=Cyan,fontSize=10.sp,fontWeight=FontWeight.Bold,letterSpacing=1.2.sp)
  Text("Explore a simplified nucleus and electron-shell diagram.",color=Muted,fontSize=12.sp)
  Spacer(Modifier.height(8.dp))
  Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
   listOf("H","He","C").forEach { symbol -> FilterChip(selected=selectedSymbol==symbol,onClick={selectedSymbol=symbol},label={Text(symbol)},colors=FilterChipDefaults.filterChipColors(selectedContainerColor=Color(0xFF1C4655),selectedLabelColor=Cyan)) }
  }
  Spacer(Modifier.height(8.dp))
  AtomScene(atom)
  Spacer(Modifier.height(8.dp))
  Surface(color=Panel,shape=RoundedCornerShape(16.dp),modifier=Modifier.fillMaxWidth()) {
   Column(Modifier.padding(13.dp)) {
    Text("${atom.name} (${atom.symbol})",color=Color.White,fontSize=18.sp,fontWeight=FontWeight.Bold)
    MetricRow("Protons",atom.protons.toString(),"Positive electric charge")
    MetricRow("Neutrons",atom.neutrons.toString(),"No electric charge")
    MetricRow("Electrons",atom.shells.sum().toString(),"Electron-shell occupancy")
   }
  }
  Spacer(Modifier.height(8.dp))
  Text("Scientific note: this is a Bohr-style teaching diagram. Electron dots are not literal planetary orbits; real electrons are described by quantum states and probability distributions. Nuclear spacing and particle sizes are not to scale.",color=Muted,fontSize=10.sp,lineHeight=15.sp)
  Spacer(Modifier.height(18.dp))
 }
}

@Composable
private fun AtomScene(atom:AtomSpec) {
 val engine=rememberEngine()
 val modelLoader=io.github.sceneview.rememberModelLoader(engine)
 val materialLoader=rememberMaterialLoader(engine)
 val protonMaterial=remember(materialLoader) { materialLoader.createColorInstance(Color(0xFFFF817B)) }
 val neutronMaterial=remember(materialLoader) { materialLoader.createColorInstance(Color(0xFF9AA9BA)) }
 val electronMaterial=remember(materialLoader) { materialLoader.createColorInstance(Color(0xFF54D9E8)) }
 val orbitMaterial=remember(materialLoader) { materialLoader.createColorInstance(Color(0xFF42627D)) }
 var phase by remember { mutableFloatStateOf(0f) }
 LaunchedEffect(Unit) {
  var previous=0L
  while(true) withFrameNanos { frame ->
   if(previous!=0L) phase=(phase+(frame-previous)/2_800_000_000f)%(2f*PI.toFloat())
   previous=frame
  }
 }
 Box(Modifier.fillMaxWidth().height(320.dp).background(Color(0xFF050A12),RoundedCornerShape(18.dp))) {
  SceneView(modifier=Modifier.fillMaxSize(),engine=engine,modelLoader=modelLoader,materialLoader=materialLoader,
   cameraNode=rememberCameraNode(engine) { position=Position(0f,2.2f,4.8f) },
   cameraManipulator=rememberCameraManipulator(),mainLightNode=rememberMainLightNode(engine) { intensity=85_000f }) {
   SphereNode(radius=.18f,materialInstance=neutronMaterial,stacks=24,slices=24)
   val nucleons=atom.protons+atom.neutrons
   for(i in 0 until nucleons) {
    val phi=acos(1.0-2.0*(i+.5)/nucleons); val theta=PI*(1.0+sqrt(5.0))*i
    val x=(sin(phi)*cos(theta)*.15).toFloat(); val y=(cos(phi)*.15).toFloat(); val z=(sin(phi)*sin(theta)*.15).toFloat()
    SphereNode(radius=.075f,materialInstance=if(i<atom.protons)protonMaterial else neutronMaterial,position=Position(x,y,z),stacks=16,slices=16)
   }
   val shellRadii=listOf(.78f,1.35f)
   atom.shells.forEachIndexed { shellIndex,electronCount ->
    val radius=shellRadii[shellIndex.coerceAtMost(1)]
    val orbitPoints=(0..72).map { step ->
     val a=step/72f*2f*PI.toFloat()
     if(shellIndex==0) Position(cos(a)*radius,sin(a)*radius,0f) else Position(cos(a)*radius,0f,sin(a)*radius)
    }
    PathNode(points=orbitPoints,closed=true,materialInstance=orbitMaterial)
    for(e in 0 until electronCount) {
     val a=phase+e*(2f*PI.toFloat()/electronCount)
     val pos=if(shellIndex==0) Position(cos(a)*radius,sin(a)*radius,0f) else Position(cos(a)*radius,0f,sin(a)*radius)
     SphereNode(radius=.055f,materialInstance=electronMaterial,position=pos,stacks=14,slices=14)
    }
   }
  }
  Text("DRAG • ROTATE     PINCH • ZOOM",color=Color.White.copy(alpha=.75f),fontSize=9.sp,modifier=Modifier.align(Alignment.BottomCenter).padding(bottom=9.dp))
 }
}

