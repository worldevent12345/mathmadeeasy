package com.example.ui.solver

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.example.R
import com.example.ai.ChatMessage
import com.example.ai.GeminiMathService
import com.example.ai.SolverResponse
import com.example.data.Localization
import com.example.model.AppLanguage
import com.example.ui.components.AdMobBanner
import com.example.ui.components.GeometryDiagramViewer
import com.example.ui.components.MathToolbar
import com.example.ui.theme.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiSolverScreen(
    currentLanguage: AppLanguage,
    onSaveSolution: (String, String, String, String, String) -> Unit = { _, _, _, _, _ -> },
    initialQuestion: String? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val geminiService = remember { GeminiMathService() }

    var questionText by remember { mutableStateOf(initialQuestion ?: "Solve 2x + 5 = 15") }
    var explanationLevel by remember { mutableStateOf("Normal") } // "Simple", "Normal", "Advanced"

    var capturedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var photoUri by remember { mutableStateOf<Uri?>(null) }

    var isLoading by remember { mutableStateOf(false) }
    var currentResponse by remember { mutableStateOf<SolverResponse?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    // Follow-up AI Tutor Chat state
    var tutorQuery by remember { mutableStateOf("") }
    var tutorChatMessages by remember { mutableStateOf(listOf<ChatMessage>()) }
    var isTutorReplying by remember { mutableStateOf(false) }

    // Edit Recognized Question Modal Dialog
    var showEditRecognizedDialog by remember { mutableStateOf(false) }
    var editedRecognizedText by remember { mutableStateOf("") }

    fun analyzeBitmap(bitmap: Bitmap) {
        capturedBitmap = bitmap
        coroutineScope.launch {
            isLoading = true
            errorMessage = null
            currentResponse = null
            try {
                val resp = geminiService.recognizeAndSolvePhoto(
                    bitmap = bitmap,
                    level = explanationLevel,
                    languageCode = currentLanguage.code
                )
                currentResponse = resp
                if (resp.originalQuestion.isNotBlank()) {
                    questionText = resp.originalQuestion
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("AiSolverScreen", "Failed to analyze photo/screenshot", e)
                errorMessage = e.localizedMessage
                    ?: "Failed to analyze the screenshot. Please check your connection and try again."
            } finally {
                isLoading = false
            }
        }
    }

    fun handleImageUri(uri: Uri, sourceLabel: String) {
        coroutineScope.launch {
            isLoading = true
            errorMessage = null
            try {
                val bitmap = decodeUriToSoftwareBitmap(context, uri)
                analyzeBitmap(bitmap)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                isLoading = false
                Log.e("AiSolverScreen", "Could not decode $sourceLabel image", e)
                errorMessage = "Could not load $sourceLabel image: ${e.localizedMessage ?: "Unsupported format"}"
            }
        }
    }

    // Zero-permission Android Photo Picker for screenshots and gallery images
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            handleImageUri(uri, "screenshot")
        }
    }

    // Camera Capture Launcher
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val uri = photoUri
        if (success && uri != null) {
            handleImageUri(uri, "camera")
        }
    }

    fun launchCameraCapture() {
        try {
            val file = File(context.cacheDir, "camera_photos_${System.currentTimeMillis()}.jpg")
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            photoUri = uri
            cameraLauncher.launch(uri)
        } catch (e: Exception) {
            Log.e("AiSolverScreen", "Failed to start camera", e)
            errorMessage = "Could not open camera: ${e.localizedMessage ?: "Camera unavailable. Try uploading a screenshot instead."}"
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            launchCameraCapture()
        } else {
            errorMessage = "Camera permission is required to take a photo. You can also tap Upload to select a screenshot."
        }
    }

    fun takeCameraPhoto() {
        val hasPermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
        if (hasPermission) {
            launchCameraCapture()
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    fun solveCurrent(actionPrompt: String? = null) {
        if (questionText.isBlank()) return
        coroutineScope.launch {
            isLoading = true
            errorMessage = null
            try {
                val resp = geminiService.solveMathQuestion(
                    question = questionText,
                    level = explanationLevel,
                    languageCode = currentLanguage.code,
                    actionPrompt = actionPrompt
                )
                currentResponse = resp
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("AiSolverScreen", "Error solving question", e)
                errorMessage = e.localizedMessage ?: "Error solving problem. Please try again."
            } finally {
                isLoading = false
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // EYE-CATCHING HERO HEADER BANNER
        if (currentResponse == null) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .shadow(8.dp, RoundedCornerShape(22.dp))
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_ai_solver_art),
                        contentDescription = "Holographic Math Solver",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        Color(0xFF090D16).copy(alpha = 0.88f),
                                        Color(0xFF1E1B4B).copy(alpha = 0.65f),
                                        Color.Transparent
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.Center
                    ) {
                        Surface(
                            color = NeonCyan.copy(alpha = 0.25f),
                            shape = RoundedCornerShape(8.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, NeonCyan.copy(alpha = 0.5f))
                        ) {
                            Text(
                                text = "VISION & SYMBOLIC ENGINE",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "AI Mathematical Problem Solver",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Recognizes handwritten notes, textbook photos & diagrams",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        // INPUT CARD WITH GRADIENT CONTROLS
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(4.dp, RoundedCornerShape(22.dp)),
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                // Input mode buttons: Photo & Upload
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        onClick = { takeCameraPhoto() },
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.8f),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("btn_camera_capture")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(Icons.Default.CameraAlt, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Take Photo", fontWeight = FontWeight.SemiBold, fontSize = 13.5.sp, color = MaterialTheme.colorScheme.onPrimaryContainer)
                        }
                    }

                    Surface(
                        onClick = {
                            imagePickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.8f),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("btn_upload_image")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize().padding(horizontal = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(Icons.Default.PhotoLibrary, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Screenshot / Photo", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, maxLines = 1, color = MaterialTheme.colorScheme.onSecondaryContainer)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Display captured image preview if available
                if (capturedBitmap != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(170.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .border(1.5.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(16.dp))
                    ) {
                        Image(
                            bitmap = capturedBitmap!!.asImageBitmap(),
                            contentDescription = "Captured Question",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                        IconButton(
                            onClick = {
                                capturedBitmap = null
                                photoUri = null
                            },
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(8.dp)
                                .background(Color.Black.copy(alpha = 0.6f), shape = CircleShape)
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Clear Image", tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                }

                // Question Text Field with soft rounded corners
                OutlinedTextField(
                    value = questionText,
                    onValueChange = { questionText = it },
                    label = { Text("Math Question, Equation or Expression") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("math_question_input"),
                    minLines = 2,
                    shape = RoundedCornerShape(16.dp)
                )

                // Math symbol toolbar
                MathToolbar(
                    onSymbolClick = { symbol ->
                        questionText += symbol
                    },
                    modifier = Modifier.padding(top = 4.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Explanation Level selector: Simple, Normal, Advanced
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Explanation Depth:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Simple" to "🌱 Simple", "Normal" to "📘 Normal", "Advanced" to "🎓 Advanced").forEach { (lvlKey, lvlLabel) ->
                            FilterChip(
                                selected = explanationLevel == lvlKey,
                                onClick = { explanationLevel = lvlKey },
                                label = { Text(lvlLabel, fontSize = 11.5.sp, fontWeight = if (explanationLevel == lvlKey) FontWeight.Bold else FontWeight.Normal) },
                                shape = RoundedCornerShape(10.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // EYE-CATCHING PRIMARY GRADIENT SOLVE BUTTON
                Surface(
                    onClick = { solveCurrent() },
                    enabled = !isLoading && questionText.isNotBlank(),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .shadow(8.dp, RoundedCornerShape(16.dp), spotColor = MaterialTheme.colorScheme.primary)
                        .testTag("solve_math_button")
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                if (!isLoading && questionText.isNotBlank()) PrimaryGradient else Brush.linearGradient(listOf(Color.Gray, Color.DarkGray))
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isLoading) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp), strokeWidth = 2.5.dp)
                                Spacer(modifier = Modifier.width(10.dp))
                                Text("Analyzing & Solving...", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 15.sp)
                            }
                        } else {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Solve with AI & Verify Step by Step", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 15.sp)
                            }
                        }
                    }
                }
            }
        }

        if (errorMessage != null) {
            Spacer(modifier = Modifier.height(12.dp))
            Surface(
                color = MaterialTheme.colorScheme.errorContainer,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("solver_error_banner")
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = errorMessage!!,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    if (capturedBitmap != null && !isLoading) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = { analyzeBitmap(capturedBitmap!!) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.error,
                                contentColor = MaterialTheme.colorScheme.onError
                            ),
                            modifier = Modifier.testTag("retry_photo_button")
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Retry Screenshot Solve")
                        }
                    }
                }
            }
        }

        // SOLUTION DISPLAY SECTION
        if (currentResponse != null) {
            val resp = currentResponse!!
            Spacer(modifier = Modifier.height(20.dp))

            // Offline notice indicator
            if (resp.isOfflineEngine) {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.8f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.OfflinePin, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = Localization.getString("offline_notice", currentLanguage),
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
            }

            // Solution Card
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(6.dp, RoundedCornerShape(24.dp))
                    .testTag("solution_card"),
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                border = androidx.compose.foundation.BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    // Header with save and share
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                                modifier = Modifier.size(36.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                                }
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Verified Solution",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        Row {
                            IconButton(onClick = {
                                onSaveSolution(
                                    resp.originalQuestion,
                                    resp.steps.joinToString("\n") { "${it.stepNumber}. ${it.title}: ${it.explanation}" },
                                    resp.finalAnswer,
                                    "General Math",
                                    explanationLevel
                                )
                            }) {
                                Icon(Icons.Default.BookmarkBorder, contentDescription = "Save Solution", tint = MaterialTheme.colorScheme.primary)
                            }
                            IconButton(onClick = {
                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_SUBJECT, "Math Solution: ${resp.originalQuestion}")
                                    putExtra(Intent.EXTRA_TEXT, "${resp.originalQuestion}\n\nAnswer: ${resp.finalAnswer}\n\nVerification: ${resp.verification}\n\nSolved with Math Made Easy!")
                                }
                                context.startActivity(Intent.createChooser(shareIntent, "Share Math Solution"))
                            }) {
                                Icon(Icons.Default.Share, contentDescription = "Share", tint = MaterialTheme.colorScheme.secondary)
                            }
                        }
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

                    // Original Question with Edit button
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Question Detected:", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(resp.originalQuestion, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                        TextButton(onClick = {
                            editedRecognizedText = resp.originalQuestion
                            showEditRecognizedDialog = true
                        }) {
                            Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Edit")
                        }
                    }

                    // Diagram & extracted measurements if detected
                    if (resp.detectedDiagramType != null && !resp.detectedDiagramType.equals("None", ignoreCase = true)) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("📐 Detected Diagram: ${resp.detectedDiagramType}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(6.dp))
                        GeometryDiagramViewer(
                            diagramType = if (resp.detectedDiagramType.contains("Triangle", ignoreCase = true)) "RightTriangle" else "Circle",
                            labelA = "Base",
                            labelB = "Height",
                            labelC = "Hypotenuse"
                        )
                    }
                    if (resp.detectedMeasurements.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text("Detected Measurements:", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                resp.detectedMeasurements.forEach { (label, value) ->
                                    Text("• $label: $value", style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Given Information & What to Find
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text("GIVEN", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(resp.givenInfo, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text("TO FIND", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(resp.whatToFind, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }

                    if (resp.formulaUsed.isNotBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(
                                text = "Formula: ${resp.formulaUsed}",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Steps
                    Text("Step-by-Step Derivation:", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))

                    resp.steps.forEach { step ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Surface(
                                        color = MaterialTheme.colorScheme.primary,
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = "Step ${step.stepNumber}",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onPrimary,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(step.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                }

                                if (step.mathExpression.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Surface(
                                        color = MaterialTheme.colorScheme.surface,
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = step.mathExpression,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(step.explanation, style = MaterialTheme.typography.bodySmall, lineHeight = 18.sp)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // RADIANT FINAL ANSWER BANNER
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(6.dp, RoundedCornerShape(18.dp), spotColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(PrimaryGradient)
                                .padding(18.dp)
                        ) {
                            Column {
                                Text("FINAL RESULT", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Color.White.copy(alpha = 0.85f))
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = resp.finalAnswer,
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Verification badge
                    val verificationBg = if (resp.isVerified) EmeraldLight.copy(alpha = 0.6f) else MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.6f)
                    val verificationBorder = if (resp.isVerified) EmeraldGreen.copy(alpha = 0.4f) else MaterialTheme.colorScheme.tertiary.copy(alpha = 0.4f)
                    val verificationTint = if (resp.isVerified) EmeraldGreen else MaterialTheme.colorScheme.tertiary
                    val verificationTitle = when {
                        resp.isOfflineEngine && resp.isVerified -> "Verified by Mathematical Symbolic Engine"
                        resp.isVerified -> "AI Solution Verification Check"
                        else -> "Could Not Fully Verify"
                    }
                    Surface(
                        color = verificationBg,
                        shape = RoundedCornerShape(14.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, verificationBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                if (resp.isVerified) Icons.Default.Verified else Icons.Default.Info,
                                contentDescription = null,
                                tint = verificationTint,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    verificationTitle,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (resp.isVerified) Color(0xFF065F46) else MaterialTheme.colorScheme.onTertiaryContainer
                                )
                                Text(
                                    resp.verification,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (resp.isVerified) Color(0xFF047857) else MaterialTheme.colorScheme.onTertiaryContainer
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // ACTION BUTTONS (EXPLAIN SIMPLY, ANOTHER METHOD, ETC.)
                    Text("Deeper Understanding:", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))

                    val actionButtons = listOf(
                        "Explain More Simply" to "Explain this more simply using intuitive everyday analogies and simpler steps.",
                        "Show Another Method" to "Show an alternative mathematical method or approach to solve this problem.",
                        "Explain Step by Step" to "Break down the steps in even more granular detail.",
                        "Give an Example" to "Give an additional real-world worked example applying this exact mathematical principle.",
                        "Why Is This Step Necessary?" to "Explain in depth why the main algebraic or geometric step is logically necessary.",
                        "Give Me a Similar Question" to "Provide a similar practice question with step-by-step answer for me to solve."
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        actionButtons.chunked(2).forEach { rowPair ->
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                rowPair.forEach { (label, prompt) ->
                                    OutlinedButton(
                                        onClick = { solveCurrent(actionPrompt = prompt) },
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(12.dp),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
                                    ) {
                                        Text(label, fontSize = 11.5.sp, maxLines = 1)
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // MULTI-TURN AI TUTOR CHAT
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.Default.School, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                    }
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text("AI Math Tutor (Multi-turn)", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                                    Text("Ask any follow-up question or doubt:", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            // Chat messages thread
                            tutorChatMessages.forEach { msg ->
                                val isUser = msg.role == "user"
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
                                ) {
                                    Surface(
                                        color = if (isUser) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                                        shape = RoundedCornerShape(16.dp),
                                        modifier = Modifier
                                            .widthIn(max = 280.dp)
                                            .shadow(2.dp, RoundedCornerShape(16.dp))
                                    ) {
                                        Text(
                                            text = msg.content,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = if (isUser) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.padding(12.dp)
                                        )
                                    }
                                }
                            }

                            if (isTutorReplying) {
                                Row(modifier = Modifier.padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Tutor is thinking...", style = MaterialTheme.typography.bodySmall)
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            // Tutor input row with rounded shape
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = tutorQuery,
                                    onValueChange = { tutorQuery = it },
                                    placeholder = { Text("Ask follow-up question...", fontSize = 13.sp) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("tutor_input_field"),
                                    singleLine = true,
                                    shape = RoundedCornerShape(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Surface(
                                    onClick = {
                                        if (tutorQuery.isNotBlank()) {
                                            val q = tutorQuery
                                            tutorQuery = ""
                                            val userMsg = ChatMessage(role = "user", content = q)
                                            tutorChatMessages = tutorChatMessages + userMsg
                                            isTutorReplying = true
                                            coroutineScope.launch {
                                                val reply = geminiService.askTutorFollowUp(
                                                    userMessage = q,
                                                    currentProblem = resp.originalQuestion,
                                                    currentSolution = resp.finalAnswer,
                                                    languageCode = currentLanguage.code
                                                )
                                                tutorChatMessages = tutorChatMessages + ChatMessage(role = "model", content = reply)
                                                isTutorReplying = false
                                            }
                                        }
                                    },
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primary,
                                    enabled = tutorQuery.isNotBlank() && !isTutorReplying,
                                    modifier = Modifier.size(46.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send", tint = Color.White, modifier = Modifier.size(20.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
        AdMobBanner()
    }

    // Edit Recognized Question Modal Dialog
    if (showEditRecognizedDialog) {
        AlertDialog(
            onDismissRequest = { showEditRecognizedDialog = false },
            title = { Text(Localization.getString("edit_recognized", currentLanguage)) },
            text = {
                Column {
                    Text("Correct any misrecognized numbers, equations, or geometric labels:")
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = editedRecognizedText,
                        onValueChange = { editedRecognizedText = it },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3,
                        shape = RoundedCornerShape(12.dp)
                    )
                    MathToolbar(onSymbolClick = { editedRecognizedText += it })
                }
            },
            confirmButton = {
                Button(onClick = {
                    showEditRecognizedDialog = false
                    questionText = editedRecognizedText
                    solveCurrent()
                }) {
                    Text("Update & Solve")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditRecognizedDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

private suspend fun decodeUriToSoftwareBitmap(
    context: Context,
    uri: Uri,
    maxDim: Int = 1600
): Bitmap = withContext(Dispatchers.IO) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        val source = ImageDecoder.createSource(context.contentResolver, uri)
        ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
            decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            decoder.isMutableRequired = false
            val w = info.size.width
            val h = info.size.height
            val largest = maxOf(w, h)
            if (largest > maxDim) {
                val scale = maxDim.toFloat() / largest
                decoder.setTargetSize(
                    (w * scale).toInt().coerceAtLeast(1),
                    (h * scale).toInt().coerceAtLeast(1)
                )
            }
        }
    } else {
        val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, boundsOpts)
        } ?: throw IllegalStateException("Unable to open image stream.")

        var sampleSize = 1
        val largest = maxOf(boundsOpts.outWidth, boundsOpts.outHeight)
        while (largest / sampleSize > maxDim) {
            sampleSize *= 2
        }

        val decodeOpts = BitmapFactory.Options().apply {
            inSampleSize = sampleSize
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        val decoded = context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, decodeOpts)
        } ?: throw IllegalStateException("Unable to decode image.")
        decoded
    }
}
