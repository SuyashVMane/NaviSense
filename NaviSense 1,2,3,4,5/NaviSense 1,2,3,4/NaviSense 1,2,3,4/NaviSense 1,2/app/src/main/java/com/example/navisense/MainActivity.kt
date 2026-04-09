package com.example.navisense

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.example.navisense.haptics.HapticEngine
import com.example.navisense.haptics.PhoneVibrationAdapter
import com.example.navisense.navigation.NavigationEngine
import com.example.navisense.navigation.NavigationStep
import com.example.navisense.ui.theme.NaviSenseTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import java.util.Locale

class MainActivity : ComponentActivity() {

    private lateinit var hapticEngine: HapticEngine
    private lateinit var speechRecognizer: SpeechRecognizer
    private lateinit var speechIntent: Intent

    // ✅ Proper permission launcher
    private val audioPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            if (isGranted) {
                initializeSpeech()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        // Camera permission
        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.CAMERA
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(arrayOf(Manifest.permission.CAMERA), 100)
        }

        // Initialize haptics
        val phoneAdapter = PhoneVibrationAdapter(this)
        hapticEngine = HapticEngine(phoneAdapter)

        // Microphone permission check
        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            initializeSpeech()
        } else {
            audioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }

        val navigationEngine = NavigationEngine(hapticEngine, demoMode = true)

        setContent {
            NaviSenseTheme {
                val scope = rememberCoroutineScope()
                NaviSenseUI(
                    navigationEngine,
                    scope
                )
            }
        }
    }

    private fun initializeSpeech() {
        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this)
        speechIntent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
            )
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (::speechRecognizer.isInitialized) {
            speechRecognizer.destroy()
        }
    }

    @Composable
    fun NaviSenseUI(
        navigationEngine: NavigationEngine,
        scope: CoroutineScope
    ) {
        var recognizedText by remember { mutableStateOf("") }
        var currentStep by remember { mutableStateOf<NavigationStep?>(null) }
        var systemStatus by remember { mutableStateOf("System Idle") }

        // Speech Listener
        LaunchedEffect(Unit) {
            if (::speechRecognizer.isInitialized) {
                speechRecognizer.setRecognitionListener(object : RecognitionListener {

                    override fun onResults(results: Bundle?) {
                        val matches =
                            results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        recognizedText = matches?.get(0) ?: ""
                        systemStatus =
                            if (recognizedText.isNotEmpty()) "Destination received"
                            else "No result"
                    }

                    override fun onError(error: Int) {
                        systemStatus = "Speech error: $error"
                    }

                    override fun onReadyForSpeech(params: Bundle?) {}
                    override fun onBeginningOfSpeech() {}
                    override fun onRmsChanged(rmsdB: Float) {}
                    override fun onBufferReceived(buffer: ByteArray?) {}
                    override fun onEndOfSpeech() {}
                    override fun onPartialResults(partialResults: Bundle?) {}
                    override fun onEvent(eventType: Int, params: Bundle?) {}
                })
            }
        }

        Scaffold { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
                    .padding(padding)
                    .padding(24.dp),
                verticalArrangement = Arrangement.Top,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                // ✅ Camera Preview
                CameraPreview()

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        if (::speechRecognizer.isInitialized) {
                            systemStatus = "Listening..."
                            speechRecognizer.startListening(speechIntent)
                        } else {
                            systemStatus = "Microphone permission not granted"
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Yellow,
                        contentColor = Color.Black
                    )
                ) {
                    Text("🎤 Speak Destination")
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        if (recognizedText.isNotEmpty()) {
                            systemStatus = "Navigating..."
                            scope.launch {
                                navigationEngine.startNavigationTo(recognizedText)
                                    .collect { step ->
                                        currentStep = step
                                    }
                            }
                        } else {
                            systemStatus = "Speak destination first"
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .semantics {
                            contentDescription =
                                "Start navigation to the spoken destination"
                        },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Yellow,
                        contentColor = Color.Black
                    )
                ) {
                    Text("Start Navigation")
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text("Destination: $recognizedText", color = Color.White)

                Spacer(modifier = Modifier.height(16.dp))

                Text("Status: $systemStatus", color = Color.Cyan)

                Spacer(modifier = Modifier.height(32.dp))

                Text(
                    text = when (currentStep) {
                        NavigationStep.Left -> "⬅ Turn Left"
                        NavigationStep.Right -> "Turn Right ➡"
                        NavigationStep.Straight -> "⬆ Go Straight"
                        NavigationStep.Stop -> "🛑 Stop"
                        null -> "Waiting..."
                    },
                    style = MaterialTheme.typography.headlineLarge,
                    color = Color.White
                )
            }
        }
    }

    @Composable
    fun CameraPreview() {
        val context = LocalContext.current

        AndroidView(
            factory = { ctx ->
                val previewView = PreviewView(ctx)
                val cameraProviderFuture =
                    ProcessCameraProvider.getInstance(ctx)

                cameraProviderFuture.addListener({
                    val cameraProvider = cameraProviderFuture.get()

                    val preview = Preview.Builder().build().also {
                        it.setSurfaceProvider(previewView.surfaceProvider)
                    }

                    val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA

                    cameraProvider.unbindAll()
                    cameraProvider.bindToLifecycle(
                        context as ComponentActivity,
                        cameraSelector,
                        preview
                    )
                }, ContextCompat.getMainExecutor(ctx))

                previewView
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(250.dp)
        )
    }
}