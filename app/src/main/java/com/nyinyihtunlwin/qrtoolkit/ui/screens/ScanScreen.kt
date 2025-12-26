package com.nyinyihtunlwin.qrtoolkit.ui.screens

import android.Manifest
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.google.accompanist.permissions.*
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.common.InputImage
import com.nyinyihtunlwin.qrtoolkit.data.QrHistoryEntity
import com.nyinyihtunlwin.qrtoolkit.data.QrRepository
import com.nyinyihtunlwin.qrtoolkit.data.QrType
import com.nyinyihtunlwin.qrtoolkit.ui.components.ResultSheet
import com.nyinyihtunlwin.qrtoolkit.ui.components.glassCard
import com.nyinyihtunlwin.qrtoolkit.util.stableId
import kotlinx.coroutines.launch
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

@OptIn(ExperimentalPermissionsApi::class, ExperimentalMaterial3Api::class)
@Composable
fun ScanScreen(repo: QrRepository) {
    val permission = rememberPermissionState(Manifest.permission.CAMERA)
    val scope = rememberCoroutineScope()

    var sheetValue by remember { mutableStateOf<String?>(null) }
    var sheetFav by remember { mutableStateOf(false) }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    if (sheetValue != null) {
        ModalBottomSheet(
            onDismissRequest = { sheetValue = null },
            sheetState = sheetState
        ) {
            ResultSheet(
                value = sheetValue!!,
                isFavorite = sheetFav,
                onToggleFavorite = {
                    scope.launch {
                        val id = stableId("SCANNED", sheetValue!!.trim())
                        sheetFav = !sheetFav
                        repo.setFavorite(id, sheetFav)
                    }
                },
                onClose = { sheetValue = null }
            )
        }
    }

    when {
        permission.status.isGranted -> {
            Box(Modifier.fillMaxSize()) {
                ScanCameraPreview(
                    modifier = Modifier.fillMaxSize(),
                    onScanned = { raw ->
                        val value = raw.trim()
                        if (value.isBlank()) return@ScanCameraPreview

                        scope.launch {
                            val id = stableId("SCANNED", value)
                            repo.upsert(
                                QrHistoryEntity(
                                    id = id,
                                    type = QrType.SCANNED,
                                    rawValue = value,
                                    format = "QR_CODE",
                                    createdAt = System.currentTimeMillis(),
                                    isFavorite = false
                                )
                            )
                            sheetFav = false
                            sheetValue = value
                        }
                    }
                )

                // Viewfinder overlay (simple + clean)
                Box(
                    Modifier.align(Alignment.Center)
                        .size(260.dp)
                        .glassCard()
                )

                Surface(
                    Modifier
                        .padding(16.dp)
                        .fillMaxWidth()
                        .glassCard()
                        .padding(14.dp)
                        .align(Alignment.TopCenter),
                    color = androidx.compose.ui.graphics.Color.Transparent
                ) {
                    Column {
                        Text("Scan (စကန်)", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Align QR inside the frame.\n(QR ကို box ထဲမှာထား)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        permission.status.shouldShowRationale -> {
            PermissionScreen(onRequest = { permission.launchPermissionRequest() })
        }

        else -> {
            PermissionScreen(onRequest = { permission.launchPermissionRequest() })
        }
    }
}

@Composable
private fun PermissionScreen(onRequest: () -> Unit) {
    Column(
        Modifier.fillMaxSize().padding(20.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text("Camera permission needed", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(8.dp))
        Text("QR စကန်ဖို့ Camera ခွင့်ပြုချက်လိုပါတယ်။")
        Spacer(Modifier.height(16.dp))
        Button(onClick = onRequest, modifier = Modifier.fillMaxWidth()) {
            Text("Allow Camera (ခွင့်ပြု)")
        }
    }
}

@Composable
private fun ScanCameraPreview(
    modifier: Modifier,
    onScanned: (String) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    // Burmese: analyzer thread ကို remember လုပ်ပြီး screen ပျက်သွားရင် shutdown လုပ်
    val executor = remember { Executors.newSingleThreadExecutor() }
    DisposableEffect(Unit) {
        onDispose { executor.shutdown() }
    }

    // Guards to reduce spam + CPU
    val lastValue = remember { mutableStateOf<String?>(null) }
    val lastScanAt = remember { mutableStateOf(0L) }

    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            val previewView = PreviewView(ctx).apply {
                scaleType = PreviewView.ScaleType.FILL_CENTER
            }

            val providerFuture = ProcessCameraProvider.getInstance(ctx)
            providerFuture.addListener({
                val cameraProvider = providerFuture.get()

                val preview = Preview.Builder().build().also {
                    it.setSurfaceProvider(previewView.surfaceProvider)
                }

                val analysis = ImageAnalysis.Builder()
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build()

                analysis.setAnalyzer(executor, MlKitAnalyzer { raw ->
                    val now = System.currentTimeMillis()
                    if (now - lastScanAt.value < 1200) return@MlKitAnalyzer // cooldown

                    if (raw == lastValue.value) return@MlKitAnalyzer
                    lastValue.value = raw
                    lastScanAt.value = now
                    onScanned(raw)
                })

                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(
                    lifecycleOwner,
                    CameraSelector.DEFAULT_BACK_CAMERA,
                    preview,
                    analysis
                )

            }, ContextCompat.getMainExecutor(ctx))

            previewView
        }
    )
}

private class MlKitAnalyzer(
    private val onResult: (String) -> Unit
) : ImageAnalysis.Analyzer {

    private val scanner = BarcodeScanning.getClient()
    private val processing = AtomicBoolean(false)

    @OptIn(ExperimentalGetImage::class)
    override fun analyze(imageProxy: ImageProxy) {
        val mediaImage = imageProxy.image
        if (mediaImage == null) {
            imageProxy.close()
            return
        }

        // Burmese: MLKit task တပြိုင်နက်တည်း အများကြီးမပြေးအောင် gate
        if (!processing.compareAndSet(false, true)) {
            imageProxy.close()
            return
        }

        val input = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)

        scanner.process(input)
            .addOnSuccessListener { list ->
                val first = list.firstOrNull()
                val raw = first?.rawValue
                if (!raw.isNullOrBlank()) onResult(raw)
            }
            .addOnCompleteListener {
                processing.set(false)
                imageProxy.close()
            }
    }
}