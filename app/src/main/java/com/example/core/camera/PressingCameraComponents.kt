package com.example.core.camera

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.ui.theme.TurquoiseTeal
import java.io.File

private const val TAG = "PressingCamera"

@Composable
fun CameraXCaptureViewfinder(
    flashOn: Boolean,
    onToggleFlash: (Boolean) -> Unit,
    onPhotoCaptured: (uriString: String, bitmap: Bitmap?) -> Unit,
    modifier: Modifier = Modifier,
    actionLabel: String = "Capturer la pièce",
    showScannerOverlay: Boolean = false,
    busy: Boolean = false,
    captureButtonTag: String = "camera_x_capture_button"
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var cameraError by remember { mutableStateOf<String?>(null) }
    var isCapturing by remember { mutableStateOf(false) }
    var boundCamera by remember { mutableStateOf<Camera?>(null) }
    val imageCapture = remember {
        ImageCapture.Builder()
            .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
            .build()
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
        if (!granted) {
            cameraError = "Autorisation caméra refusée. Utilisez la galerie ou accordez l'accès dans les paramètres."
        } else {
            cameraError = null
        }
    }

    LaunchedEffect(flashOn, boundCamera) {
        try {
            boundCamera?.cameraControl?.enableTorch(flashOn)
        } catch (e: Exception) {
            Log.w(TAG, "Torch toggle unavailable", e)
        }
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFF0E1B2B),
        modifier = modifier
            .fillMaxWidth()
            .height(260.dp)
            .clip(RoundedCornerShape(16.dp))
            .testTag("camera_x_viewfinder")
    ) {
        if (!hasCameraPermission) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = if (showScannerOverlay) Icons.Filled.QrCodeScanner else Icons.Filled.CameraAlt,
                    contentDescription = "Caméra native",
                    tint = TurquoiseTeal,
                    modifier = Modifier.size(40.dp)
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = if (showScannerOverlay) {
                        "Activez la caméra pour scanner les codes QR et étiquettes"
                    } else {
                        "Activez la caméra CameraX pour photographier le vêtement"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
                if (!cameraError.isNullOrBlank()) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = cameraError!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFFFB4AB),
                        textAlign = TextAlign.Center
                    )
                }
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("camera_permission_button")
                ) {
                    Icon(Icons.Filled.CameraAlt, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Autoriser la caméra")
                }
            }
        } else {
            var providerRef by remember { mutableStateOf<ProcessCameraProvider?>(null) }

            DisposableEffect(lifecycleOwner) {
                onDispose {
                    try {
                        providerRef?.unbindAll()
                    } catch (_: Exception) {
                    }
                }
            }

            Box(modifier = Modifier.fillMaxSize()) {
                AndroidView(
                    factory = { ctx ->
                        val previewView = PreviewView(ctx).apply {
                            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                            scaleType = PreviewView.ScaleType.FILL_CENTER
                        }
                        val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                        cameraProviderFuture.addListener({
                            try {
                                val provider = cameraProviderFuture.get()
                                providerRef = provider
                                val preview = Preview.Builder().build().also {
                                    it.surfaceProvider = previewView.surfaceProvider
                                }
                                val selector = when {
                                    provider.hasCamera(CameraSelector.DEFAULT_BACK_CAMERA) -> CameraSelector.DEFAULT_BACK_CAMERA
                                    provider.hasCamera(CameraSelector.DEFAULT_FRONT_CAMERA) -> CameraSelector.DEFAULT_FRONT_CAMERA
                                    else -> {
                                        cameraError = "Aucune caméra détectée sur cet appareil."
                                        return@addListener
                                    }
                                }
                                provider.unbindAll()
                                val cam = provider.bindToLifecycle(lifecycleOwner, selector, preview, imageCapture)
                                boundCamera = cam
                                cam.cameraControl.enableTorch(flashOn)
                                cameraError = null
                            } catch (e: Exception) {
                                Log.e(TAG, "CameraX bind failed", e)
                                cameraError = "Caméra indisponible : ${e.localizedMessage ?: "erreur matérielle"}"
                            }
                        }, ContextCompat.getMainExecutor(ctx))
                        previewView
                    },
                    modifier = Modifier.fillMaxSize()
                )

                if (showScannerOverlay) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(width = 210.dp, height = 128.dp)
                            .border(
                                border = BorderStroke(2.dp, TurquoiseTeal),
                                shape = RoundedCornerShape(14.dp)
                            )
                    )
                }

                if (!cameraError.isNullOrBlank()) {
                    Surface(
                        color = Color.Black.copy(alpha = 0.72f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(10.dp)
                    ) {
                        Text(
                            text = cameraError!!,
                            color = Color.White,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .background(Color.Black.copy(alpha = 0.45f))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilledTonalIconButton(
                        onClick = { onToggleFlash(!flashOn) },
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .testTag("camera_torch_toggle")
                    ) {
                        Icon(
                            imageVector = if (flashOn) Icons.Filled.FlashOn else Icons.Filled.FlashOff,
                            contentDescription = if (flashOn) "Désactiver la torche" else "Activer la torche"
                        )
                    }

                    Button(
                        enabled = !isCapturing && !busy && cameraError == null,
                        onClick = {
                            isCapturing = true
                            captureStillPhoto(
                                context = context,
                                imageCapture = imageCapture,
                                onSuccess = { uriString, bitmap ->
                                    isCapturing = false
                                    onPhotoCaptured(uriString, bitmap)
                                },
                                onError = { msg ->
                                    isCapturing = false
                                    cameraError = msg
                                }
                            )
                        },
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag(captureButtonTag)
                    ) {
                        if (isCapturing || busy) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("Traitement...")
                        } else {
                            Icon(
                                imageVector = if (showScannerOverlay) Icons.Filled.QrCodeScanner else Icons.Filled.CameraAlt,
                                contentDescription = null
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(actionLabel, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}

private fun captureStillPhoto(
    context: Context,
    imageCapture: ImageCapture,
    onSuccess: (uriString: String, bitmap: Bitmap?) -> Unit,
    onError: (String) -> Unit
) {
    try {
        val dir = File(context.cacheDir, "photos").apply { mkdirs() }
        val file = File(dir, "garment_${System.currentTimeMillis()}.jpg")
        val outputOptions = ImageCapture.OutputFileOptions.Builder(file).build()
        imageCapture.takePicture(
            outputOptions,
            ContextCompat.getMainExecutor(context),
            object : ImageCapture.OnImageSavedCallback {
                override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                    val uri = FileProvider.getUriForFile(
                        context,
                        "${context.packageName}.fileprovider",
                        file
                    )
                    val bmp = decodeScaledBitmap(file)
                    onSuccess(uri.toString(), bmp)
                }

                override fun onError(exception: ImageCaptureException) {
                    Log.e(TAG, "Image capture failed", exception)
                    onError("Échec prise de vue : ${exception.localizedMessage ?: "erreur"}")
                }
            }
        )
    } catch (e: Exception) {
        Log.e(TAG, "Unable to initiate capture", e)
        onError("Impossible de capturer : ${e.localizedMessage ?: "erreur"}")
    }
}

private fun decodeScaledBitmap(file: File, maxDimension: Int = 1024): Bitmap? {
    return try {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.absolutePath, bounds)
        var sample = 1
        while (bounds.outWidth / sample > maxDimension || bounds.outHeight / sample > maxDimension) {
            sample *= 2
        }
        val opts = BitmapFactory.Options().apply { inSampleSize = sample }
        BitmapFactory.decodeFile(file.absolutePath, opts)
    } catch (_: Exception) {
        null
    }
}
