package com.nata.reallife

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.sceneview.SceneView
import io.github.sceneview.rememberCameraManipulator
import io.github.sceneview.rememberEngine
import io.github.sceneview.rememberModelInstance
import kotlinx.coroutines.delay
import io.github.sceneview.rememberModelLoader

private data class NasaPlanetModel(
    val name: String,
    val url: String,
    val source: String,
    val detail: String
)

private val nasaModels = listOf(
    NasaPlanetModel(
        name = "Earth",
        url = "https://assets.science.nasa.gov/content/dam/science/psd/solar/2023/09/e/Earth_1_12756.glb",
        source = "NASA / JPL-Caltech",
        detail = "Earth surface model · GLB · 12.32 MB"
    ),
    NasaPlanetModel(
        name = "Moon",
        url = "https://svs.gsfc.nasa.gov/vis/a010000/a014900/a014959/moon_small.glb",
        source = "NASA Goddard · Lunar Reconnaissance Orbiter",
        detail = "Lunar color model · GLB · 13.2 MB"
    ),
    NasaPlanetModel(
        name = "Mars",
        url = "https://assets.science.nasa.gov/content/dam/science/psd/mars/resources/gltf_files/24881_Mars_1_6792.glb",
        source = "NASA / JPL-Caltech",
        detail = "Mars surface model · GLB · 3.85 MB"
    )
)

@Composable
fun NasaModelsScreen() {
    var selectedName = androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf("Earth") }
    val selected = nasaModels.first { it.name == selectedName.value }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Text("3D Space Explorer", color = Color.White, fontSize = 27.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
        Text("Real planetary meshes from NASA. Drag to orbit, pinch to zoom, and inspect the surface.", color = Muted, fontSize = 13.sp, lineHeight = 19.sp)
        Spacer(Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            nasaModels.forEach { model ->
                FilterChip(
                    selected = selectedName.value == model.name,
                    onClick = { selectedName.value = model.name },
                    label = { Text(model.name) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color(0xFF1C4655),
                        selectedLabelColor = Cyan
                    )
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        Surface(color = Panel, shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(10.dp)) {
                Box(
                    Modifier.fillMaxWidth().height(330.dp).background(Color(0xFF050A12), RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    key(selected.url) {
                        NasaGlbScene(modelUrl = selected.url)
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text(selected.name, color = Color.White, fontSize = 19.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                Text(selected.detail, color = Cyan, fontSize = 11.sp)
                Text("Model source: ${selected.source}", color = Muted, fontSize = 10.sp)
            }
        }
        Spacer(Modifier.height(12.dp))
        Text("CONTROLS", color = Cyan, fontSize = 10.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
        Text("• One finger: rotate the 3D model\n• Pinch: zoom\n• Two fingers: pan", color = Muted, fontSize = 12.sp, lineHeight = 19.sp)
        Spacer(Modifier.height(10.dp))
        Text("Scientific note: these are NASA visualization assets, not live measurements. Planet sizes and textures are model representations; orbital and physical behavior is handled separately by the simulation engine.", color = Muted, fontSize = 11.sp, lineHeight = 17.sp)
        Spacer(Modifier.height(18.dp))
    }
}

@Composable
private fun NasaGlbScene(modelUrl: String) {
    val engine = rememberEngine()
    val modelLoader = rememberModelLoader(engine)
    val retryState = remember(modelUrl) { mutableIntStateOf(0) }
    val retryToken = retryState.intValue
    val timeoutState = remember(modelUrl, retryToken) { mutableStateOf(false) }
    val loadTimedOut = timeoutState.value
    val modelInstance = key(retryToken) { rememberModelInstance(modelLoader, modelUrl) }
    LaunchedEffect(modelUrl, retryToken, modelInstance) {
        if (modelInstance == null) {
            delay(25_000)
            if (modelInstance == null) timeoutState.value = true
        } else {
            timeoutState.value = false
        }
    }

    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        SceneView(
            modifier = Modifier.fillMaxSize(),
            engine = engine,
            modelLoader = modelLoader,
            cameraManipulator = rememberCameraManipulator()
        ) {
            modelInstance?.let { instance ->
                ModelNode(modelInstance = instance, scaleToUnits = 1.6f)
            }
        }
        if (modelInstance == null) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    if (loadTimedOut) "Model belum berhasil dimuat. Periksa koneksi atau coba lagi." else "Loading NASA 3D model…",
                    color = Muted, fontSize = 12.sp
                )
                if (loadTimedOut) {
                    TextButton(onClick = { timeoutState.value = false; retryState.intValue++ }) {
                        Text("Coba lagi", color = Cyan)
                    }
                } else {
                    Text("Internet connection required", color = Muted, fontSize = 10.sp)
                }
            }
        }
    }
}
