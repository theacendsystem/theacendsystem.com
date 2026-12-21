package com.example.ui.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.border
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.FaceRetouchingNatural
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.PhotoLibrary
import com.example.data.createTempCameraUri
import com.example.data.scaleBitmapForAi
import com.example.ui.components.systemVoidGrid
import com.example.ui.theme.AccentViolet
import com.example.ui.theme.AccentVioletDim
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CatalogData
import com.example.ui.components.ObsidianCard
import com.example.ui.components.TagBadge
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentCoral
import com.example.ui.theme.AccentCoralDim
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.AccentVolt
import com.example.ui.theme.AccentVoltDim
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.OnAccentVolt
import com.example.ui.theme.OutlineSubtle
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceHigh

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(
    onComplete: (
        name: String,
        age: Int,
        isInSchool: Boolean,
        schoolClassOrStatus: String,
        heightCm: Int,
        weightKg: Int,
        fitnessLevel: String,
        goals: List<String>,
        currencySymbol: String,
        isAllowanceUnder18: Boolean,
        budgetAmount: Int,
        budgetPeriod: String,
        dailyStepTarget: Int,
        onboardingFaceBitmap: Bitmap?
    ) -> Unit
) {
    val context = LocalContext.current
    var step by remember { mutableIntStateOf(0) }
    var faceBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var pendingCamUri by remember { mutableStateOf<Uri?>(null) }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    val decoded = BitmapFactory.decodeStream(stream)
                    if (decoded != null) faceBitmap = scaleBitmapForAi(decoded, 1024)
                }
            }
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { ok ->
        val uri = pendingCamUri
        if (ok && uri != null) {
            runCatching {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    val decoded = BitmapFactory.decodeStream(stream)
                    if (decoded != null) faceBitmap = scaleBitmapForAi(decoded, 1024)
                }
            }
        }
    }
    var name by remember { mutableStateOf("") }
    var ageText by remember { mutableStateOf("17") }
    var selectedSchoolStatus by remember { mutableStateOf("Class 11") }

    var heightText by remember { mutableStateOf("170") }
    var weightText by remember { mutableStateOf("62") }
    var fitnessLevel by remember { mutableStateOf("Beginner") }

    val selectedGoals = remember { mutableStateListOf("Daily Discipline", "Calisthenics Skills") }

    var currencySymbol by remember { mutableStateOf("₹") }
    var budgetPeriod by remember { mutableStateOf("Weekly") }
    var budgetText by remember { mutableStateOf("300") }
    var dailyStepsTarget by remember { mutableIntStateOf(10000) }

    val parsedAge = ageText.toIntOrNull()?.coerceIn(10, 90) ?: 17
    val isUnder18 = parsedAge < 18
    val isInSchool = selectedSchoolStatus != "Not in school"

    val canAdvance = when (step) {
        0 -> name.trim().isNotEmpty() && ageText.toIntOrNull() in 10..90
        1 -> (heightText.toIntOrNull() ?: 0) in 100..230 && (weightText.toIntOrNull() ?: 0) in 25..220
        2 -> selectedGoals.isNotEmpty()
        3 -> (budgetText.toIntOrNull() ?: 0) >= 0
        else -> true
    }

    BackHandler(enabled = step > 0) {
        step -= 1
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = AccentVolt,
        unfocusedBorderColor = OutlineSubtle,
        focusedContainerColor = SurfaceCard,
        unfocusedContainerColor = SurfaceCard,
        cursorColor = AccentVolt,
        focusedLabelColor = AccentVolt
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .systemVoidGrid()
    ) {
        // Atmospheric hero banner anchored to top
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
        ) {
            Image(
                painter = painterResource(R.drawable.img_onboarding_hero),
                contentDescription = stringResource(R.string.cd_onboarding_hero),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                ObsidianBg.copy(alpha = 0.25f),
                                ObsidianBg.copy(alpha = 0.72f),
                                ObsidianBg
                            )
                        )
                    )
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 580.dp)
                    .weight(1f)
            ) {
                // Top progress bar & brand row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (step > 0) {
                            IconButton(
                                onClick = { step -= 1 },
                                modifier = Modifier.testTag("onboarding_back_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = stringResource(R.string.cd_back),
                                    tint = MaterialTheme.colorScheme.onBackground
                                )
                            }
                        }
                        Text(
                            text = "[ SYSTEM ]",
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                            color = AccentCyan
                        )
                    }
                    TagBadge(
                        text = "STEP ${step + 1} / 5",
                        color = AccentVolt,
                        background = AccentVoltDim
                    )
                }

                LinearProgressIndicator(
                    progress = { (step + 1) / 5f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .height(5.dp)
                        .clip(RoundedCornerShape(50)),
                    color = AccentVolt,
                    trackColor = SurfaceHigh
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 20.dp)
                ) {
                    AnimatedContent(
                        targetState = step,
                        transitionSpec = {
                            if (targetState > initialState) {
                                (slideInHorizontally { it / 3 } + fadeIn()) togetherWith
                                    (slideOutHorizontally { -it / 3 } + fadeOut())
                            } else {
                                (slideInHorizontally { -it / 3 } + fadeIn()) togetherWith
                                    (slideOutHorizontally { it / 3 } + fadeOut())
                            }
                        },
                        label = "onboarding_step"
                    ) { currentStep ->
                        Column {
                            when (currentStep) {
                                0 -> {
                                    Text(
                                        text = "Build your profile.",
                                        style = MaterialTheme.typography.displaySmall,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = "Saved privately on your device with Room database. No account needed.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(Modifier.height(24.dp))

                                    OutlinedTextField(
                                        value = name,
                                        onValueChange = { name = it },
                                        label = { Text("Your name or callsign") },
                                        placeholder = { Text("e.g. Aarav") },
                                        leadingIcon = {
                                            Icon(Icons.Rounded.Person, contentDescription = null, tint = AccentVolt)
                                        },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                                        colors = fieldColors,
                                        shape = RoundedCornerShape(16.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("onboarding_name_input")
                                    )

                                    Spacer(Modifier.height(14.dp))

                                    OutlinedTextField(
                                        value = ageText,
                                        onValueChange = { if (it.length <= 2) ageText = it.filter(Char::isDigit) },
                                        label = { Text("Age (years)") },
                                        placeholder = { Text("17") },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        colors = fieldColors,
                                        shape = RoundedCornerShape(16.dp),
                                        supportingText = {
                                            Text(
                                                text = if (isUnder18) "Under 18: we'll ask for your allowance to match snacks."
                                                else "18+: we'll tailor treats to your personal food budget.",
                                                color = AccentCyan
                                            )
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("onboarding_age_input")
                                    )

                                    Spacer(Modifier.height(18.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            Icons.Rounded.School,
                                            contentDescription = null,
                                            tint = AccentVolt,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = "Class / School Status",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onBackground
                                        )
                                    }
                                    Spacer(Modifier.height(10.dp))

                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        CatalogData.schoolClassOptions.forEach { option ->
                                            val selected = selectedSchoolStatus == option
                                            FilterChip(
                                                selected = selected,
                                                onClick = { selectedSchoolStatus = option },
                                                label = { Text(option) },
                                                colors = FilterChipDefaults.filterChipColors(
                                                    selectedContainerColor = AccentVoltDim,
                                                    selectedLabelColor = AccentVolt,
                                                    containerColor = SurfaceCard
                                                ),
                                                border = FilterChipDefaults.filterChipBorder(
                                                    enabled = true,
                                                    selected = selected,
                                                    selectedBorderColor = AccentVolt,
                                                    borderColor = OutlineSubtle
                                                ),
                                                modifier = Modifier.testTag("class_chip_${option.lowercase().replace(" ", "_")}")
                                            )
                                        }
                                    }
                                }

                                1 -> {
                                    Text(
                                        text = "Tune your body specs.",
                                        style = MaterialTheme.typography.displaySmall,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = "Used by our AI coach to generate skill tutorials customized to your exact build.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(Modifier.height(24.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        OutlinedTextField(
                                            value = heightText,
                                            onValueChange = { if (it.length <= 3) heightText = it.filter(Char::isDigit) },
                                            label = { Text("Height (cm)") },
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            singleLine = true,
                                            colors = fieldColors,
                                            shape = RoundedCornerShape(16.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("onboarding_height_input")
                                        )
                                        OutlinedTextField(
                                            value = weightText,
                                            onValueChange = { if (it.length <= 3) weightText = it.filter(Char::isDigit) },
                                            label = { Text("Weight (kg)") },
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            singleLine = true,
                                            colors = fieldColors,
                                            shape = RoundedCornerShape(16.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("onboarding_weight_input")
                                        )
                                    }

                                    Spacer(Modifier.height(22.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            Icons.Rounded.FitnessCenter,
                                            contentDescription = null,
                                            tint = AccentCyan,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = "Current Fitness Level",
                                            style = MaterialTheme.typography.titleSmall
                                        )
                                    }
                                    Spacer(Modifier.height(10.dp))

                                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        val descs = mapOf(
                                            "Beginner" to "Just starting out or getting back into consistency.",
                                            "Intermediate" to "Can do solid push-ups, squats, and active workouts.",
                                            "Advanced" to "Strong base ready for tough calisthenics & skills."
                                        )
                                        CatalogData.fitnessLevels.forEach { lvl ->
                                            val selected = fitnessLevel == lvl
                                            Surface(
                                                onClick = { fitnessLevel = lvl },
                                                shape = RoundedCornerShape(16.dp),
                                                color = if (selected) AccentVoltDim else SurfaceCard,
                                                border = BorderStroke(
                                                    1.dp,
                                                    if (selected) AccentVolt else OutlineSubtle
                                                ),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .testTag("fitness_${lvl.lowercase()}")
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(14.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text(
                                                            text = lvl,
                                                            style = MaterialTheme.typography.titleSmall,
                                                            color = if (selected) AccentVolt else MaterialTheme.colorScheme.onBackground
                                                        )
                                                        Text(
                                                            text = descs[lvl].orEmpty(),
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                                        )
                                                    }
                                                    if (selected) {
                                                        Icon(
                                                            Icons.Rounded.Check,
                                                            contentDescription = null,
                                                            tint = AccentVolt
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                2 -> {
                                    Text(
                                        text = "Pick your mission goals.",
                                        style = MaterialTheme.typography.displaySmall,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = "Select one or more. We'll craft your starting daily tasks around them.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(Modifier.height(22.dp))

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            Icons.Rounded.Flag,
                                            contentDescription = null,
                                            tint = AccentVolt,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = "${selectedGoals.size} selected",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = AccentVolt
                                        )
                                    }
                                    Spacer(Modifier.height(12.dp))

                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        CatalogData.availableGoals.forEach { goal ->
                                            val selected = goal in selectedGoals
                                            FilterChip(
                                                selected = selected,
                                                onClick = {
                                                    if (selected) selectedGoals.remove(goal)
                                                    else selectedGoals.add(goal)
                                                },
                                                label = { Text(goal) },
                                                leadingIcon = if (selected) {
                                                    {
                                                        Icon(
                                                            Icons.Rounded.Check,
                                                            contentDescription = null,
                                                            modifier = Modifier.size(16.dp)
                                                        )
                                                    }
                                                } else null,
                                                colors = FilterChipDefaults.filterChipColors(
                                                    selectedContainerColor = AccentVoltDim,
                                                    selectedLabelColor = AccentVolt,
                                                    selectedLeadingIconColor = AccentVolt,
                                                    containerColor = SurfaceCard
                                                ),
                                                border = FilterChipDefaults.filterChipBorder(
                                                    enabled = true,
                                                    selected = selected,
                                                    selectedBorderColor = AccentVolt,
                                                    borderColor = OutlineSubtle
                                                ),
                                                modifier = Modifier.testTag("goal_${goal.lowercase().replace(" ", "_")}")
                                            )
                                        }
                                    }
                                }

                                3 -> {
                                    Text(
                                        text = if (isUnder18) "Set your allowance." else "Set your treat budget.",
                                        style = MaterialTheme.typography.displaySmall,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = if (isUnder18) {
                                            "Because you're under 18, we match foods you can actually buy with your allowance—like Maggi, chips, momos, and fries."
                                        } else {
                                            "We match reward foods to your spending budget—from Maggi & chips to momos, fries, and café treats."
                                        },
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(Modifier.height(20.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        listOf("₹" to "INR (₹)", "$" to "USD ($)").forEach { (sym, label) ->
                                            val sel = currencySymbol == sym
                                            FilterChip(
                                                selected = sel,
                                                onClick = {
                                                    currencySymbol = sym
                                                    budgetText = if (sym == "$") "15" else "300"
                                                },
                                                label = { Text(label) },
                                                colors = FilterChipDefaults.filterChipColors(
                                                    selectedContainerColor = AccentVoltDim,
                                                    selectedLabelColor = AccentVolt,
                                                    containerColor = SurfaceCard
                                                ),
                                                border = FilterChipDefaults.filterChipBorder(
                                                    enabled = true,
                                                    selected = sel,
                                                    selectedBorderColor = AccentVolt,
                                                    borderColor = OutlineSubtle
                                                )
                                            )
                                        }
                                        Spacer(Modifier.width(4.dp))
                                        listOf("Weekly", "Monthly").forEach { period ->
                                            val sel = budgetPeriod == period
                                            FilterChip(
                                                selected = sel,
                                                onClick = { budgetPeriod = period },
                                                label = { Text(period) },
                                                colors = FilterChipDefaults.filterChipColors(
                                                    selectedContainerColor = AccentCyan.copy(alpha = 0.16f),
                                                    selectedLabelColor = AccentCyan,
                                                    containerColor = SurfaceCard
                                                ),
                                                border = FilterChipDefaults.filterChipBorder(
                                                    enabled = true,
                                                    selected = sel,
                                                    selectedBorderColor = AccentCyan,
                                                    borderColor = OutlineSubtle
                                                )
                                            )
                                        }
                                    }

                                    Spacer(Modifier.height(12.dp))
                                    OutlinedTextField(
                                        value = budgetText,
                                        onValueChange = { if (it.length <= 6) budgetText = it.filter(Char::isDigit) },
                                        label = {
                                            Text(
                                                if (isUnder18) "$budgetPeriod allowance ($currencySymbol)"
                                                else "$budgetPeriod food reward budget ($currencySymbol)"
                                            )
                                        },
                                        leadingIcon = {
                                            Icon(Icons.Rounded.AccountBalanceWallet, contentDescription = null, tint = AccentAmber)
                                        },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        singleLine = true,
                                        colors = fieldColors,
                                        shape = RoundedCornerShape(16.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("onboarding_budget_input")
                                    )

                                    Spacer(Modifier.height(20.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            Icons.Rounded.DirectionsWalk,
                                            contentDescription = null,
                                            tint = AccentVolt,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = "Usual Daily Step Goal",
                                            style = MaterialTheme.typography.titleSmall
                                        )
                                    }
                                    Spacer(Modifier.height(8.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        listOf(6000, 8000, 10000, 12000).forEach { target ->
                                            val sel = dailyStepsTarget == target
                                            FilterChip(
                                                selected = sel,
                                                onClick = { dailyStepsTarget = target },
                                                label = { Text("${target / 1000}k") },
                                                colors = FilterChipDefaults.filterChipColors(
                                                    selectedContainerColor = AccentVoltDim,
                                                    selectedLabelColor = AccentVolt,
                                                    containerColor = SurfaceCard
                                                ),
                                                border = FilterChipDefaults.filterChipBorder(
                                                    enabled = true,
                                                    selected = sel,
                                                    selectedBorderColor = AccentVolt,
                                                    borderColor = OutlineSubtle
                                                )
                                            )
                                        }
                                    }

                                    Spacer(Modifier.height(18.dp))
                                    ObsidianCard(
                                        containerColor = AccentCoralDim,
                                        borderColor = AccentCoral.copy(alpha = 0.45f),
                                        contentPadding = 14.dp
                                    ) {
                                        Row(verticalAlignment = Alignment.Top) {
                                            Icon(
                                                Icons.Rounded.WarningAmber,
                                                contentDescription = null,
                                                tint = AccentCoral,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Spacer(Modifier.width(10.dp))
                                            Column {
                                                Text(
                                                    text = "The Iron Rule",
                                                    style = MaterialTheme.typography.titleSmall,
                                                    color = AccentCoral
                                                )
                                                Spacer(Modifier.height(2.dp))
                                                Text(
                                                    text = "Leaving a day inactive adds +10,000 penalty steps and resets all unspent points to 0. Your unlocked AI skills are kept forever.",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.88f)
                                                )
                                            }
                                        }
                                    }
                                }

                                else -> {
                                    Text(
                                        text = "Initial Face Scan.",
                                        style = MaterialTheme.typography.displaySmall,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = "Upload or capture a clear face photo in good lighting so the System can reveal Pros, Cons, and Con → Pro glow-up tutorials.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(Modifier.height(18.dp))
                                    ObsidianCard(
                                        borderColor = AccentViolet,
                                        headerTitle = "Biometric Input",
                                        headerIcon = Icons.Rounded.FaceRetouchingNatural
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(190.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(ObsidianBg)
                                                .border(
                                                    1.2.dp,
                                                    if (faceBitmap != null) AccentVolt else AccentViolet.copy(alpha = 0.6f),
                                                    RoundedCornerShape(8.dp)
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            val bm = faceBitmap
                                            if (bm != null) {
                                                Image(
                                                    bitmap = bm.asImageBitmap(),
                                                    contentDescription = stringResource(R.string.cd_face_preview),
                                                    contentScale = ContentScale.Crop,
                                                    modifier = Modifier.fillMaxSize()
                                                )
                                            } else {
                                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                    Icon(
                                                        Icons.Rounded.FaceRetouchingNatural,
                                                        contentDescription = null,
                                                        tint = AccentCyan,
                                                        modifier = Modifier.size(48.dp)
                                                    )
                                                    Spacer(Modifier.height(8.dp))
                                                    Text(
                                                        text = "Good lighting · Neutral face",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }
                                        }
                                        Spacer(Modifier.height(12.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Button(
                                                onClick = {
                                                    val uri = createTempCameraUri(context)
                                                    pendingCamUri = uri
                                                    cameraLauncher.launch(uri)
                                                },
                                                shape = RoundedCornerShape(8.dp),
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = AccentVolt,
                                                    contentColor = OnAccentVolt
                                                ),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(48.dp)
                                                    .testTag("onboarding_camera_button")
                                            ) {
                                                Icon(Icons.Rounded.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                                                Spacer(Modifier.width(6.dp))
                                                Text("Capture")
                                            }
                                            Surface(
                                                onClick = {
                                                    galleryLauncher.launch(
                                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                                    )
                                                },
                                                shape = RoundedCornerShape(8.dp),
                                                color = AccentVioletDim,
                                                border = BorderStroke(1.dp, AccentViolet),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(48.dp)
                                                    .testTag("onboarding_gallery_button")
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.Center
                                                ) {
                                                    Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, tint = AccentCyan, modifier = Modifier.size(18.dp))
                                                    Spacer(Modifier.width(6.dp))
                                                    Text("Gallery", color = AccentCyan, style = MaterialTheme.typography.labelLarge)
                                                }
                                            }
                                        }
                                        Spacer(Modifier.height(8.dp))
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Rounded.LightMode, contentDescription = null, tint = AccentAmber, modifier = Modifier.size(15.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text(
                                                text = "Optional now—you can always scan or re-scan inside the Face tab.",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Bottom action button
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 16.dp)
                ) {
                    Button(
                        onClick = {
                            if (step < 4) {
                                step += 1
                            } else {
                                onComplete(
                                    name.trim(),
                                    parsedAge,
                                    isInSchool,
                                    selectedSchoolStatus,
                                    heightText.toIntOrNull()?.coerceIn(100, 230) ?: 170,
                                    weightText.toIntOrNull()?.coerceIn(25, 220) ?: 62,
                                    fitnessLevel,
                                    selectedGoals.toList(),
                                    currencySymbol,
                                    isUnder18,
                                    budgetText.toIntOrNull()?.coerceAtLeast(0) ?: 300,
                                    budgetPeriod,
                                    dailyStepsTarget,
                                    faceBitmap
                                )
                            }
                        },
                        enabled = canAdvance,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AccentVolt,
                            contentColor = OnAccentVolt,
                            disabledContainerColor = SurfaceHigh,
                            disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("onboarding_continue_button")
                    ) {
                        Text(
                            text = when {
                                step < 4 -> "Continue"
                                faceBitmap != null -> "Awaken & Scan Face (+200 pts)"
                                else -> "Awaken Player (+160 pts)"
                            },
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                        )
                        Spacer(Modifier.width(8.dp))
                        Icon(
                            imageVector = if (step < 4) Icons.AutoMirrored.Rounded.ArrowForward else Icons.Rounded.Check,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}
