package com.expirebuddy.app.presentation.scan

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.expirebuddy.app.util.MedicineLabelParser
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.TextRecognizer
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import java.util.Locale
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

/** Result of a guided label scan; dates are yyyy-MM-dd strings. */
data class GuidedScanResult(
    val name: String? = null,
    val mfgYmd: String? = null,
    val expiryYmd: String? = null,
    val quantity: String? = null,
    val unit: String? = null,
)

enum class GuidedScanStep(val title: String, val instruction: String) {
    NAME("Name", "Align the medicine name inside the box"),
    MFG_DATE("Mfg", "Align the MFG / manufacturing date line"),
    EXP_DATE("Expiry", "Align the EXP / expiry date line"),
    QUANTITY("Count", "Align the pack size line (e.g. 10 tablets)"),
}

// Only text whose center falls inside this horizontal band of the frame is considered,
// mirroring the clear window drawn by the overlay below.
private const val ROI_TOP = 0.38f
private const val ROI_BOTTOM = 0.62f

// A value locks in only after the same text is read on this many consecutive frames.
private const val STABLE_FRAMES = 3

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GuidedScanScreen(
    onBack: () -> Unit,
    onComplete: (GuidedScanResult) -> Unit,
) {
    val context = LocalContext.current
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA,
            ) == PackageManager.PERMISSION_GRANTED,
        )
    }
    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        hasCameraPermission = granted
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Scan label") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
    ) { innerPadding ->
        if (!hasCameraPermission) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = "Camera permission is required to scan labels.",
                    style = MaterialTheme.typography.bodyLarge,
                )
                Button(
                    onClick = { cameraPermissionLauncher.launch(Manifest.permission.CAMERA) },
                    modifier = Modifier.padding(top = 16.dp),
                ) {
                    Text("Grant permission")
                }
            }
        } else {
            GuidedScanContent(
                modifier = Modifier.padding(innerPadding),
                onComplete = onComplete,
            )
        }
    }
}

@Composable
private fun GuidedScanContent(
    modifier: Modifier = Modifier,
    onComplete: (GuidedScanResult) -> Unit,
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    val context = LocalContext.current
    val previewView = remember { PreviewView(context) }
    val cameraExecutor = remember { Executors.newSingleThreadExecutor() }
    val recognizer = remember { TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS) }
    val processing = remember { AtomicBoolean(false) }

    val steps = GuidedScanStep.entries
    var stepIndex by remember { mutableIntStateOf(0) }
    val captured = remember { mutableStateMapOf<GuidedScanStep, String>() }
    var candidate by remember { mutableStateOf<String?>(null) }
    var candidateUnit by remember { mutableStateOf<String?>(null) }
    var capturedUnit by remember { mutableStateOf<String?>(null) }
    var stableCount by remember { mutableIntStateOf(0) }
    var finished by remember { mutableStateOf(false) }

    fun buildResult() = GuidedScanResult(
        name = captured[GuidedScanStep.NAME],
        mfgYmd = captured[GuidedScanStep.MFG_DATE],
        expiryYmd = captured[GuidedScanStep.EXP_DATE],
        quantity = captured[GuidedScanStep.QUANTITY],
        unit = capturedUnit,
    )

    fun advanceOrFinish() {
        if (stepIndex == steps.lastIndex) {
            finished = true
            onComplete(buildResult())
        } else {
            stepIndex++
            candidate = null
            candidateUnit = null
            stableCount = 0
        }
    }

    fun lockCurrent() {
        val value = candidate ?: return
        captured[steps[stepIndex]] = value
        if (steps[stepIndex] == GuidedScanStep.QUANTITY) {
            capturedUnit = candidateUnit
        }
        advanceOrFinish()
    }

    fun onRoiLines(texts: List<String>) {
        if (finished || texts.isEmpty()) return
        var unitForCandidate: String? = null
        val next = when (steps[stepIndex]) {
            GuidedScanStep.NAME -> MedicineLabelParser.extractName(texts)
            GuidedScanStep.MFG_DATE -> MedicineLabelParser.extractMfgDate(texts)
            GuidedScanStep.EXP_DATE -> MedicineLabelParser.extractExpiryDate(texts)
            GuidedScanStep.QUANTITY -> MedicineLabelParser.extractQuantity(texts)
                ?.also { unitForCandidate = it.unit }
                ?.count
        } ?: return
        val norm = next.normalizedForCompare()
        if (norm == candidate?.normalizedForCompare()) {
            stableCount++
        } else {
            candidate = next
            candidateUnit = unitForCandidate
            stableCount = 1
        }
        if (stableCount >= STABLE_FRAMES) {
            lockCurrent()
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            cameraExecutor.shutdown()
            recognizer.close()
        }
    }

    LaunchedEffect(Unit) {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
        val preview = Preview.Builder().build().also {
            it.setSurfaceProvider(previewView.surfaceProvider)
        }
        val analyzer = ImageAnalysis.Builder()
            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
            .build()
        analyzer.setAnalyzer(cameraExecutor) { imageProxy ->
            processFrameForRoiLines(
                imageProxy = imageProxy,
                recognizer = recognizer,
                processing = processing,
                onRoiLines = { texts -> onRoiLines(texts) },
            )
        }
        cameraProviderFuture.addListener(
            {
                val cameraProvider = cameraProviderFuture.get()
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(
                    lifecycleOwner,
                    CameraSelector.DEFAULT_BACK_CAMERA,
                    preview,
                    analyzer,
                )
            },
            ContextCompat.getMainExecutor(context),
        )
    }

    val step = steps[stepIndex]
    val scrim = Color(0x99000000)

    Box(modifier = modifier.fillMaxSize()) {
        AndroidView(
            factory = { previewView },
            modifier = Modifier.fillMaxSize(),
        )
        Column(modifier = Modifier.fillMaxSize()) {
            // Top scrim: step chips + instruction, sitting just above the clear window.
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(ROI_TOP)
                    .background(scrim),
                verticalArrangement = Arrangement.Bottom,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    steps.forEachIndexed { index, s ->
                        StepChip(
                            label = s.title,
                            value = captured[s],
                            isActive = index == stepIndex,
                        )
                    }
                }
                Text(
                    text = "Step ${stepIndex + 1} of ${steps.size}: ${step.instruction}",
                    style = MaterialTheme.typography.titleSmall,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(12.dp),
                )
            }
            // Clear scan window.
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(ROI_BOTTOM - ROI_TOP)
                    .padding(horizontal = 24.dp)
                    .border(2.dp, Color.White, RoundedCornerShape(12.dp)),
            )
            // Bottom scrim: live candidate + controls.
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f - ROI_BOTTOM)
                    .background(scrim)
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xCC1E1E1E),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = candidate?.let { c ->
                                if (step == GuidedScanStep.QUANTITY && candidateUnit != null) {
                                    "$c $candidateUnit"
                                } else {
                                    c
                                }
                            } ?: "Looking for ${step.title.lowercase(Locale.ROOT)}…",
                            style = MaterialTheme.typography.bodyLarge,
                            color = Color.White,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { stableCount / STABLE_FRAMES.toFloat() },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (stepIndex > 0) {
                        TextButton(onClick = {
                            stepIndex--
                            captured.remove(steps[stepIndex])
                            candidate = null
                            candidateUnit = null
                            stableCount = 0
                        }) {
                            Text("Previous", color = Color.White)
                        }
                    }
                    OutlinedButton(onClick = { advanceOrFinish() }) {
                        Text("Skip", color = Color.White)
                    }
                    Button(
                        onClick = { lockCurrent() },
                        enabled = candidate != null,
                    ) {
                        Text("Use")
                    }
                }
            }
        }
    }
}

@Composable
private fun StepChip(label: String, value: String?, isActive: Boolean) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = when {
            isActive -> MaterialTheme.colorScheme.primary
            value != null -> Color(0xCC2E7D32)
            else -> Color(0x66FFFFFF)
        },
    ) {
        Text(
            text = if (value != null) "$label ✓" else label,
            style = MaterialTheme.typography.labelMedium,
            color = Color.White,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
    }
}

private fun String.normalizedForCompare(): String =
    trim().replace(Regex("\\s+"), " ").uppercase(Locale.ROOT)

@OptIn(ExperimentalGetImage::class)
private fun processFrameForRoiLines(
    imageProxy: ImageProxy,
    recognizer: TextRecognizer,
    processing: AtomicBoolean,
    onRoiLines: (List<String>) -> Unit,
) {
    val mediaImage = imageProxy.image
    if (mediaImage == null || !processing.compareAndSet(false, true)) {
        imageProxy.close()
        return
    }
    val rotation = imageProxy.imageInfo.rotationDegrees
    val image = InputImage.fromMediaImage(mediaImage, rotation)
    recognizer.process(image)
        .addOnSuccessListener { visionText ->
            // ML Kit bounding boxes are in the upright image's coordinate space, whose height is
            // the buffer width when the frame is rotated 90/270.
            val uprightHeight = if (rotation == 90 || rotation == 270) image.width else image.height
            val roiTexts = visionText.textBlocks
                .asSequence()
                .flatMap { it.lines.asSequence() }
                .mapNotNull { line ->
                    val box = line.boundingBox ?: return@mapNotNull null
                    val centerFraction = box.exactCenterY() / uprightHeight
                    if (centerFraction in ROI_TOP..ROI_BOTTOM) line.text else null
                }
                .toList()
            onRoiLines(roiTexts)
        }
        .addOnCompleteListener {
            processing.set(false)
            imageProxy.close()
        }
}
