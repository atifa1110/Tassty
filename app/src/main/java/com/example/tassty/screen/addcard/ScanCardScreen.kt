package com.example.tassty.screen.addcard

import android.Manifest
import android.content.pm.PackageManager
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.OptIn
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import  androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.example.core.domain.utils.parseCardText
import com.example.tassty.R
import com.example.tassty.component.AddCardCameraTopAppBar
import com.example.tassty.component.CameraCardFrame
import com.example.tassty.component.CircleImageIcon
import com.example.tassty.ui.theme.LocalCustomTypography
import com.example.tassty.ui.theme.Neutral10
import com.example.tassty.ui.theme.Neutral100
import com.example.tassty.ui.theme.Orange500
import com.example.tassty.ui.theme.TasstyTheme
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import java.util.concurrent.Executors

@Composable
fun ScanCardScreen(
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(
                Manifest.permission.CAMERA
            )
        }
    }

    if (hasCameraPermission) {
        CameraPreview(
            onTextDetected = { text ->
                Log.d(
                    "CARD_OCR",
                    "Detected: $text"
                )
            },
            onNavigateBack = onNavigateBack
        )
    }
}

@OptIn(ExperimentalGetImage::class)
@Composable
fun CameraPreview(
    onTextDetected: (String) -> Unit,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val previewView = remember {
        PreviewView(context)
    }

    val cameraExecutor = remember {
        Executors.newSingleThreadExecutor()
    }

    DisposableEffect(Unit) {
        onDispose {
            cameraExecutor.shutdown()
        }
    }

    LaunchedEffect(Unit) {

        val cameraProviderFuture =
            ProcessCameraProvider.getInstance(context)

        cameraProviderFuture.addListener({

            val cameraProvider = cameraProviderFuture.get()

            // Preview
            val preview = Preview.Builder()
                .build()
                .also {
                    it.surfaceProvider =
                        previewView.surfaceProvider
                }

            // OCR analyzer
            val imageAnalysis = ImageAnalysis.Builder()
                .setBackpressureStrategy(
                    ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST
                )
                .build()

            imageAnalysis.setAnalyzer(cameraExecutor) { imageProxy ->
                val mediaImage = imageProxy.image
                if (mediaImage != null) {
                    val image = InputImage.fromMediaImage(
                        mediaImage,
                        imageProxy.imageInfo.rotationDegrees
                    )

                    val recognizer =
                        TextRecognition.getClient(
                            TextRecognizerOptions.DEFAULT_OPTIONS
                        )

                    recognizer.process(image)
                        .addOnSuccessListener { result ->
                            val rawText = result.text
                            Log.d("CARD_RAW", rawText)
                            val cardInfo = parseCardText(rawText)
                            if (cardInfo.cardNumber != null || cardInfo.expiryDate != null) {
                                Log.d("CARD_PARSED", "No: ${cardInfo.cardNumber}, Exp: ${cardInfo.expiryDate}, Name: ${cardInfo.cardHolder}")
                                // Kirim data gabungan atau langsung panggil callback jika data sudah valid
                                onTextDetected("No: ${cardInfo.cardNumber} | Exp: ${cardInfo.expiryDate} | Name: ${cardInfo.cardHolder}")
                            }
                        }
                        .addOnCompleteListener {
                            imageProxy.close()
                        }
                } else {
                    imageProxy.close()
                }
            }

            try {

                cameraProvider.unbindAll()

                cameraProvider.bindToLifecycle(
                    lifecycleOwner,
                    CameraSelector.DEFAULT_BACK_CAMERA,
                    preview,
                    imageAnalysis
                )

            } catch (e: Exception) {
                Log.e(
                    "CameraPreview",
                    "Camera binding failed",
                    e
                )
            }

        }, ContextCompat.getMainExecutor(context))
    }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {

        AndroidView(
            factory = {
                previewView
            },
            modifier = Modifier.fillMaxSize()
        )

        Canvas(modifier = Modifier.fillMaxSize()) {
            val canvasWidth = size.width
            val canvasHeight = size.height

            val boxWidth = canvasWidth - 48.dp.toPx()
            val boxHeight = 210.dp.toPx()
            val cornerRadius = 16.dp.toPx()

            val top = canvasHeight * 0.42f
            val left = (canvasWidth - boxWidth) / 2

            val overlayColor = Neutral100.copy(alpha = 0.6f)

            drawRect(color = overlayColor)

            drawRoundRect(
                color = Color.Transparent,
                topLeft = Offset(left, top),
                size = Size(boxWidth, boxHeight),
                cornerRadius = CornerRadius(cornerRadius, cornerRadius),
                blendMode = BlendMode.Clear
            )
        }


        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Surface(
                color = Neutral10.copy(alpha = 0.3f),
                shape = RoundedCornerShape(50.dp),
                modifier = Modifier.wrapContentSize()
            ) {
                Text(
                    text = stringResource(R.string.align_the_card_within_the_box_to_scan),
                    color = Color.White,
                    style = LocalCustomTypography.current.bodyMediumRegular,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .padding(horizontal = 20.dp, vertical = 10.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
            ){
                CameraCardFrame()
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 80.dp),
            contentAlignment = Alignment.BottomCenter
        ) {

            CircleImageIcon(
                boxColor = Orange500,
                icon = R.drawable.scan,
                iconSize = 44.dp,
                iconColor = Neutral10,
                contentDescription = "scan icon",
                modifier = Modifier
                    .size(80.dp)
                    .clickable(onClick = {})
            )
        }

        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            AddCardCameraTopAppBar(
                onBackClick = onNavigateBack
            )
        }
    }
}


//@androidx.compose.ui.tooling.preview.Preview(showBackground = true)
@Composable
fun ScanCardPreview(){
    TasstyTheme() {
    }
}