package com.example.ui.screens

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.FaceRetouchingNatural
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.FaceScanCodec
import com.example.data.FaceTutorialItem
import com.example.data.ProgressionMath
import com.example.data.createTempCameraUri
import com.example.ui.FaceScanUiState
import com.example.ui.MainUiState
import com.example.ui.components.ObsidianCard
import com.example.ui.components.PointsPill
import com.example.ui.components.SystemStatBar
import com.example.ui.components.TagBadge
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentAmberDim
import com.example.ui.theme.AccentCoral
import com.example.ui.theme.AccentCoralDim
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.AccentCyanDim
import com.example.ui.theme.AccentViolet
import com.example.ui.theme.AccentVioletDim
import com.example.ui.theme.AccentVolt
import com.example.ui.theme.AccentVoltDim
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.OnAccentVolt
import com.example.ui.theme.OutlineSubtle
import com.example.ui.theme.SurfaceCard
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun FaceMaxingScreen(
    uiState: MainUiState,
    faceScanState: FaceScanUiState,
    onAnalyzeUri: (Uri) -> Unit,
    onDismissError: () -> Unit,
    onLogRoutineDone: () -> Unit,
    onAddSuggestedQuest: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val profile = uiState.profile ?: return
    val latestScan = uiState.latestFaceScan

    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onAnalyzeUri(uri)
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val uri = pendingCameraUri
        if (success && uri != null) {
            onAnalyzeUri(uri)
        }
    }

    fun launchCamera() {
        val uri = createTempCameraUri(context)
        pendingCameraUri = uri
        cameraLauncher.launch(uri)
    }

    fun launchGallery() {
        galleryLauncher.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        )
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Hero Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(175.dp)
            ) {
                Image(
                    painter = painterResource(R.drawable.img_face_scan_banner),
                    contentDescription = stringResource(R.string.cd_face_hero),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    ObsidianBg.copy(alpha = 0.2f),
                                    ObsidianBg.copy(alpha = 0.72f),
                                    ObsidianBg
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            TagBadge(
                                text = "[ FACE SCAN SYSTEM ]",
                                color = AccentViolet,
                                background = AccentVioletDim
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "Face Maxing",
                                style = MaterialTheme.typography.displaySmall,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                        PointsPill(points = profile.totalPoints)
                    }
                }
            }
        }

        // Capture / Upload Action System Window
        item {
            ObsidianCard(
                modifier = Modifier.padding(horizontal = 16.dp),
                borderColor = AccentViolet,
                headerTitle = "Scan Input",
                headerIcon = Icons.Rounded.FaceRetouchingNatural
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Rounded.LightMode, contentDescription = null, tint = AccentAmber, modifier = Modifier.size(16.dp))
                    Text(
                        text = "Use bright front lighting, neutral face, camera at eye level.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { launchCamera() },
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AccentVolt,
                            contentColor = OnAccentVolt
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("face_capture_button")
                    ) {
                        Icon(Icons.Rounded.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Camera", style = MaterialTheme.typography.labelLarge)
                    }
                    OutlinedButton(
                        onClick = { launchGallery() },
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, AccentViolet),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("face_gallery_button")
                    ) {
                        Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, tint = AccentCyan, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Gallery", color = AccentCyan, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        if (latestScan == null) {
            item {
                ObsidianCard(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    borderColor = OutlineSubtle,
                    headerTitle = "Awaiting First Scan"
                ) {
                    Text(
                        text = "Upload or capture a clear selfie to unlock your AI System Report:",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(Modifier.height(8.dp))
                    listOf(
                        "• Current Rating & Potential Rank (C-Rank → S-Rank)",
                        "• Detailed PROS (your strongest features)",
                        "• Fixable CONS & What Can Be Better",
                        "• Step-by-step Con → Pro Glow-Up Tutorials",
                        "• +40 Bonus Points & +60 XP on every scan"
                    ).forEach { line ->
                        Text(
                            text = line,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 2.dp)
                        )
                    }
                }
            }
        } else {
            val pros = FaceScanCodec.decodeStrings(latestScan.prosJson)
            val cons = FaceScanCodec.decodeStrings(latestScan.consJson)
            val actions = FaceScanCodec.decodeStrings(latestScan.actionPlanJson)
            val tutorials = FaceScanCodec.decodeTutorials(latestScan.tutorialsJson)
            val questSuggestions = FaceScanCodec.decodeStrings(latestScan.questSuggestionsJson)

            // Status Report & Photo Preview Window
            item {
                val previewBitmap = remember(latestScan.imagePath) {
                    val f = File(latestScan.imagePath)
                    if (f.exists()) BitmapFactory.decodeFile(f.absolutePath) else null
                }

                ObsidianCard(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    borderColor = AccentVolt,
                    headerTitle = "Biometric Status",
                    headerIcon = Icons.Rounded.AutoAwesome
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(92.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(ObsidianBg)
                                .border(1.5.dp, AccentCyan, RoundedCornerShape(8.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            if (previewBitmap != null) {
                                Image(
                                    bitmap = previewBitmap.asImageBitmap(),
                                    contentDescription = stringResource(R.string.cd_face_preview),
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Icon(
                                    Icons.Rounded.FaceRetouchingNatural,
                                    contentDescription = null,
                                    tint = AccentCyan,
                                    modifier = Modifier.size(36.dp)
                                )
                            }
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            TagBadge(
                                text = latestScan.rankLabel.uppercase(),
                                color = AccentAmber,
                                background = AccentAmberDim
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "${latestScan.overallScore} → ${latestScan.potentialScore}",
                                style = MaterialTheme.typography.headlineMedium,
                                color = AccentCyan
                            )
                            Text(
                                text = "Current / Max Potential",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    SystemStatBar(
                        label = "NOW",
                        valueText = "${latestScan.overallScore} / 100",
                        progress = latestScan.overallScore / 100f,
                        color = AccentVolt
                    )
                    Spacer(Modifier.height(6.dp))
                    SystemStatBar(
                        label = "POTENT",
                        valueText = "${latestScan.potentialScore} / 100",
                        progress = latestScan.potentialScore / 100f,
                        color = AccentViolet
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = latestScan.summary,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Lighting: ${latestScan.lightingQuality}",
                        style = MaterialTheme.typography.labelSmall,
                        color = AccentAmber
                    )
                }
            }

            // PROS Window
            item {
                ObsidianCard(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    borderColor = AccentVolt,
                    headerTitle = "Strengths (Pros)",
                    headerIcon = Icons.Rounded.CheckCircle
                ) {
                    pros.forEach { pro ->
                        Row(
                            modifier = Modifier.padding(vertical = 4.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = AccentVolt,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(pro, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }

            // CONS Window
            item {
                ObsidianCard(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    borderColor = AccentCoral,
                    containerColor = AccentCoralDim.copy(alpha = 0.45f),
                    headerTitle = "Upgrade Targets (Cons)",
                    headerIcon = Icons.Rounded.WarningAmber
                ) {
                    cons.forEach { con ->
                        Row(
                            modifier = Modifier.padding(vertical = 4.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                Icons.Rounded.WarningAmber,
                                contentDescription = null,
                                tint = AccentCoral,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(con, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }

            // What Can Be Better Checklist
            if (actions.isNotEmpty()) {
                item {
                    ObsidianCard(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        borderColor = AccentAmber,
                        headerTitle = "What Can Be Better",
                        headerIcon = Icons.Rounded.TrendingUp
                    ) {
                        actions.forEachIndexed { idx, act ->
                            Row(
                                modifier = Modifier.padding(vertical = 3.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Text(
                                    text = "0${idx + 1}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = AccentAmber,
                                    modifier = Modifier.width(26.dp)
                                )
                                Text(act, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            }

            // Con -> Pro Tutorials Section Header
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "[ CON → PRO TUTORIALS ]",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.2.sp
                        ),
                        color = AccentCyan
                    )
                    TagBadge(
                        text = "${tutorials.size} GUIDES",
                        color = AccentViolet,
                        background = AccentVioletDim
                    )
                }
            }

            items(tutorials) { tutorial ->
                FaceTutorialCard(
                    tutorial = tutorial,
                    onLogDone = onLogRoutineDone,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            // Suggested Daily Quests from Scan
            if (questSuggestions.isNotEmpty()) {
                item {
                    ObsidianCard(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        borderColor = AccentCyan,
                        headerTitle = "Add to Daily Quests"
                    ) {
                        questSuggestions.forEach { suggestion ->
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = SurfaceCard,
                                border = BorderStroke(1.dp, OutlineSubtle),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = suggestion,
                                        style = MaterialTheme.typography.bodySmall,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    OutlinedButton(
                                        onClick = { onAddSuggestedQuest(suggestion) },
                                        shape = RoundedCornerShape(6.dp),
                                        border = BorderStroke(1.dp, AccentVolt),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                                        modifier = Modifier.height(48.dp)
                                    ) {
                                        Icon(Icons.Rounded.Add, contentDescription = null, tint = AccentVolt, modifier = Modifier.size(16.dp))
                                        Text("Add", color = AccentVolt, style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Scan History Progress Log
            if (uiState.faceScanHistory.size > 1) {
                item {
                    val fmt = SimpleDateFormat("MMM d · h:mm a", Locale.getDefault())
                    ObsidianCard(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        borderColor = OutlineSubtle,
                        headerTitle = "Scan Evolution Log",
                        headerIcon = Icons.Rounded.History
                    ) {
                        uiState.faceScanHistory.take(5).forEach { entry ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = fmt.format(Date(entry.timestampMillis)),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "${entry.overallScore}/100 · ${entry.rankLabel}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = AccentCyan
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (faceScanState is FaceScanUiState.Analyzing) {
        AlertDialog(
            onDismissRequest = {},
            containerColor = SurfaceCard,
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(
                        color = AccentCyan,
                        strokeWidth = 3.dp,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Text("[ SYSTEM SCANNING ]", color = AccentCyan)
                }
            },
            text = {
                Text(
                    "Analyzing lighting, facial balance, strengths, upgrade areas, and generating Con → Pro tutorials...",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {}
        )
    }

    if (faceScanState is FaceScanUiState.Error) {
        AlertDialog(
            onDismissRequest = onDismissError,
            containerColor = SurfaceCard,
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = AccentCoral)
                    Spacer(Modifier.width(8.dp))
                    Text("Scan Error", color = AccentCoral)
                }
            },
            text = {
                Text(faceScanState.message, style = MaterialTheme.typography.bodyMedium)
            },
            confirmButton = {
                Button(
                    onClick = onDismissError,
                    colors = ButtonDefaults.buttonColors(containerColor = AccentVolt, contentColor = OnAccentVolt)
                ) {
                    Text("OK")
                }
            }
        )
    }
}

@Composable
private fun FaceTutorialCard(
    tutorial: FaceTutorialItem,
    onLogDone: () -> Unit,
    modifier: Modifier = Modifier
) {
    ObsidianCard(
        modifier = modifier,
        borderColor = AccentViolet
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            TagBadge(
                text = "FIX: ${tutorial.targetCon.take(22)}",
                color = AccentCoral,
                background = AccentCoralDim
            )
            TagBadge(
                text = "${tutorial.dailyMinutes}m · ${tutorial.expectedTimeframe}",
                color = AccentCyan,
                background = AccentCyanDim
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = tutorial.tutorialTitle,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(Modifier.height(8.dp))
        tutorial.routineSteps.forEachIndexed { idx, step ->
            Row(
                modifier = Modifier.padding(vertical = 3.dp),
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = "${idx + 1}.",
                    style = MaterialTheme.typography.labelMedium,
                    color = AccentViolet,
                    modifier = Modifier.width(20.dp)
                )
                Text(step, style = MaterialTheme.typography.bodySmall)
            }
        }
        if (tutorial.scienceOrTip.isNotBlank()) {
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Pro Tip: ${tutorial.scienceOrTip}",
                style = MaterialTheme.typography.bodySmall,
                color = AccentAmber
            )
        }
        Spacer(Modifier.height(10.dp))
        Button(
            onClick = onLogDone,
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.buttonColors(containerColor = AccentVolt, contentColor = OnAccentVolt),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("log_face_routine_button")
        ) {
            Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text(
                "Complete Routine (+${ProgressionMath.FACE_ROUTINE_POINTS} pts · +${ProgressionMath.FACE_ROUTINE_XP} XP)",
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}
