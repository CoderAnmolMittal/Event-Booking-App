package com.example.eventapp.ui.admin.scan

import android.Manifest
import androidx.camera.core.CameraSelector
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.example.eventapp.ui.state.UiState
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.PermissionStatus
import com.google.accompanist.permissions.rememberPermissionState
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun ScanTicketScreen(
    viewModel: ScanViewModel
) {
    val cameraPermission = rememberPermissionState(Manifest.permission.CAMERA)
    val scanState by viewModel.state.collectAsState()
    var processing by remember { mutableStateOf(false) }
    val lifecycleOwner = LocalLifecycleOwner.current

    // Request permission once
    LaunchedEffect(Unit) {
        if (cameraPermission.status !is PermissionStatus.Granted) {
            cameraPermission.launchPermissionRequest()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text("Scan Ticket", style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(8.dp))

        if (cameraPermission.status is PermissionStatus.Granted) {
            AndroidView(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                factory = { ctx ->
                    val previewView = PreviewView(ctx)

                    val cameraController = LifecycleCameraController(ctx).apply {
                        cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA
                    }

                    val scanner = BarcodeScanning.getClient()

                    cameraController.setImageAnalysisAnalyzer(
                        ContextCompat.getMainExecutor(ctx)
                    ) { proxy ->
                        val mediaImage = proxy.image
                        if (mediaImage != null && !processing) {
                            processing = true

                            val image = InputImage.fromMediaImage(
                                mediaImage,
                                proxy.imageInfo.rotationDegrees
                            )

                            scanner.process(image)
                                .addOnSuccessListener { barcodes ->
                                    val qr = barcodes.firstOrNull {
                                        it.format == Barcode.FORMAT_QR_CODE
                                    }
                                    val raw = qr?.rawValue
                                    if (raw != null) {
                                        viewModel.validate(raw)
                                    } else {
                                        processing = false
                                    }
                                }
                                .addOnFailureListener {
                                    processing = false
                                }
                                .addOnCompleteListener {
                                    proxy.close()
                                }
                        } else {
                            proxy.close()
                        }
                    }

                    previewView.controller = cameraController

                    cameraController.bindToLifecycle(lifecycleOwner)


                    previewView
                }
            )
        } else {
            Text("Camera permission is required to scan tickets.")
            Spacer(modifier = Modifier.height(8.dp))
            Button(onClick = {
                cameraPermission.launchPermissionRequest()
            }) {
                Text("Grant Camera Permission")
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        when (scanState) {
            UiState.Idle -> Text("Point camera at QR")
            UiState.Loading -> Text("Validating ticket...")
            is UiState.Error -> {
                Text(
                    text = (scanState as UiState.Error).message,
                    color = MaterialTheme.colorScheme.error
                )
                Spacer(modifier = Modifier.height(8.dp))
                Button(onClick = {
                    processing = false
                    viewModel.reset()
                }) {
                    Text("Scan Again")
                }
            }
            is UiState.Success -> {
                Text(
                    text = "Access Granted for ${(scanState as UiState.Success).data.email}",
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Button(onClick = {
                    processing = false
                    viewModel.reset()
                }) {
                    Text("Scan Next")
                }
            }
        }
    }
}
