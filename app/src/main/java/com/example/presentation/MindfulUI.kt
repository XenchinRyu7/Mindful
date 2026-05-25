package com.example.presentation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.domain.model.ChatMessage
import com.example.domain.model.Exercise
import com.example.domain.model.MoodLog
import com.example.domain.model.Reflection
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun MindfulApp(viewModel: MainViewModel) {
    val onboardingCompleted by viewModel.onboardingCompleted.collectAsStateWithLifecycle()
    val isDarkMode by viewModel.isDarkMode.collectAsStateWithLifecycle()

    MyApplicationTheme(darkTheme = isDarkMode) {
        if (!onboardingCompleted) {
            OnboardingScreen(
                viewModel = viewModel,
                onComplete = { viewModel.completeOnboarding() }
            )
        } else {
            val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
            val userName by viewModel.userName.collectAsStateWithLifecycle()
            val progressPercentage by viewModel.progressPercentage.collectAsStateWithLifecycle()
            
            var showBreatheDialog by remember { mutableStateOf(false) }

            Scaffold(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("app_scaffold"),
                containerColor = MaterialTheme.colorScheme.background,
                bottomBar = {
                    MindfulBottomNavigation(
                        selectedTab = selectedTab,
                        onTabSelected = { index -> viewModel.onTabSelected(index) }
                    )
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    when (selectedTab) {
                        0 -> HomeScreen(
                            viewModel = viewModel,
                            userName = userName,
                            progressPercentage = progressPercentage,
                            onStartBreathe = { showBreatheDialog = true }
                        )
                        1 -> ExercisesScreen(
                            viewModel = viewModel,
                            onStartBreathe = { showBreatheDialog = true }
                        )
                        2 -> ReflectionsHistoryScreen(
                            viewModel = viewModel
                        )
                        3 -> SupportChatScreen(
                            viewModel = viewModel
                        )
                        4 -> ProfileScreen(
                            viewModel = viewModel
                        )
                    }
                }
            }

            if (showBreatheDialog) {
                BreatheAndGroundDialog(
                    onDismiss = { showBreatheDialog = false }
                )
            }
        }
    }
}

@Composable
fun AppHeader(userName: String, onAvatarClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = "Good morning, $userName",
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.Black,
                    letterSpacing = (-0.5).sp,
                    color = MaterialTheme.colorScheme.onBackground
                )
            )
            Text(
                text = "Let's check in with your mind.",
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = SleekSecondaryText
                )
            )
        }
        
        // Profile Avatar Button
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(SleekSkyBlue)
                .border(2.dp, SleekSkyBlue, CircleShape)
                .clickable { onAvatarClick() }
                .testTag("avatar_button"),
            contentAlignment = Alignment.Center
        ) {
            val randomInitial = if (userName.isNotEmpty()) userName.take(1).uppercase() else "A"
            Text(
                text = randomInitial,
                fontWeight = FontWeight.Bold,
                color = SleekOnSkyBlue,
                fontSize = 18.sp
            )
        }
    }
}

@Composable
fun InteractiveCalendar(
    selectedDate: String,
    onDateSelected: (String) -> Unit
) {
    val calendarList = remember {
        val sdfKey = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val sdfDay = SimpleDateFormat("EEE", Locale.getDefault())
        val sdfNum = SimpleDateFormat("d", Locale.getDefault())
        
        (0..6).map { offset ->
            val cal = Calendar.getInstance()
            cal.add(Calendar.DAY_OF_YEAR, -offset)
            Triple(
                sdfKey.format(cal.time), // Key: "yyyy-MM-dd"
                sdfDay.format(cal.time), // "Mon", "Tue", etc.
                sdfNum.format(cal.time)  // "25", "26", etc.
            )
        }.reversed() // Show chronologically
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Daily Calendar",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            calendarList.forEach { (dateKey, dayName, dayNum) ->
                val isSelected = dateKey == selectedDate
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 2.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (isSelected) MaterialTheme.colorScheme.primary 
                            else SleekSurface
                        )
                        .clickable { onDateSelected(dateKey) }
                        .padding(vertical = 10.dp, horizontal = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = dayName,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isSelected) Color.White else SleekSecondaryText
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = dayNum,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) Color.White else MaterialTheme.colorScheme.onBackground
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddActivityDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, Int, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Practices") }
    var durationStr by remember { mutableStateOf("15") }
    var selectedColorIndex by remember { mutableStateOf(0) }
    
    val colors = listOf(
        "#D1E4FF" to "Blue",
        "#FBDDB2" to "Orange",
        "#C2ECE4" to "Teal",
        "#F9CFCF" to "Pink",
        "#E2F1AF" to "Lime"
    )
    
    val categories = listOf("Practices", "Breathing", "Fitness", "Meditation")

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Add Daily Custom Activity",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground
                )

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Activity Title") },
                    placeholder = { Text("e.g. Morning Mindfulness Walk") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                // Category Selector
                Column {
                    Text("Category", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold), color = SleekSecondaryText)
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        categories.forEach { cat ->
                            val isSel = cat == category
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSel) MaterialTheme.colorScheme.primary else SleekSurface)
                                    .clickable { category = cat }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = cat,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isSel) Color.White else SleekSecondaryText
                                )
                            }
                        }
                    }
                }

                // Duration Field
                OutlinedTextField(
                    value = durationStr,
                    onValueChange = { durationStr = it },
                    label = { Text("Duration (minutes)") },
                    placeholder = { Text("e.g. 15") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                // Color Selection
                Column {
                    Text("Card Color Accent", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold), color = SleekSecondaryText)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        colors.forEachIndexed { index, (hex, _) ->
                            val isSel = index == selectedColorIndex
                            val parsedColor = remember(hex) {
                                try { Color(android.graphics.Color.parseColor(hex)) } catch(e: Exception) { Color.LightGray }
                            }
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(parsedColor)
                                    .border(
                                        width = if (isSel) 3.dp else 0.dp,
                                        color = if (isSel) MaterialTheme.colorScheme.primary else Color.Transparent,
                                        shape = CircleShape
                                    )
                                    .clickable { selectedColorIndex = index }
                            )
                        }
                    }
                }

                // Dialog Actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val mins = durationStr.toIntOrNull() ?: 15
                            onSave(title.ifBlank { "Daily Routine" }, category, mins, colors[selectedColorIndex].first)
                        },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Save")
                    }
                }
            }
        }
    }
}

@Composable
fun HomeScreen(
    viewModel: MainViewModel,
    userName: String,
    progressPercentage: Int,
    onStartBreathe: () -> Unit
) {
    val reflectionInput by viewModel.reflectionInput.collectAsStateWithLifecycle()
    val isAnalyzing by viewModel.isAnalyzingReflection.collectAsStateWithLifecycle()
    val moodHistory by viewModel.moodHistory.collectAsStateWithLifecycle()
    val reflectionsList by viewModel.reflections.collectAsStateWithLifecycle()
    val exercisesList by viewModel.exercises.collectAsStateWithLifecycle()
    val selectedDate by viewModel.selectedDate.collectAsStateWithLifecycle()
    
    var showAddActivityDialog by remember { mutableStateOf(false) }
    
    val filteredExercises = remember(exercisesList, selectedDate) {
        exercisesList.filter { it.dateString == "" || it.dateString == selectedDate }
    }
    
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        // AppHeader only in HomeScreen
        item {
            AppHeader(
                userName = userName,
                onAvatarClick = { viewModel.onTabSelected(4) }
            )
        }

        // Interactive Calendar Row
        item {
            InteractiveCalendar(
                selectedDate = selectedDate,
                onDateSelected = { viewModel.selectDate(it) }
            )
        }
        
        // Progress Card (Weekly Plan)
        item {
            WeeklyProgressCard(percentage = progressPercentage)
        }

        // Daily Reflection
        item {
            DailyReflectionInputCard(
                text = reflectionInput,
                isAnalyzing = isAnalyzing,
                onTextChange = { viewModel.updateReflectionInput(it) },
                onSubmit = { viewModel.submitReflection() }
            )
        }
        
        // Display AI response card if a reflection was parsed recently
        item {
            val latestReflection = reflectionsList.firstOrNull()
            if (latestReflection != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = SleekSurface),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Daily Mind Insights",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            )
                            Badge(
                                containerColor = when (latestReflection.sentiment.lowercase()) {
                                    "happy" -> PastelGold
                                    "calm" -> PastelGreen
                                    "stressed" -> PastelPeach
                                    "anxious" -> PastelLavender
                                    else -> SleekSkyBlue
                                }
                            ) {
                                Text(
                                    text = latestReflection.sentiment,
                                    color = SleekOnSkyBlue,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "\"${latestReflection.text}\"",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                            color = SleekSecondaryText,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = latestReflection.aiResponse,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }
            }
        }

        // Daily Mood Tracker Selection
        item {
            DailyMoodTrackerSector(
                latestLoggedMood = moodHistory.firstOrNull(),
                onMoodSelect = { emoji, label, colorHex ->
                    viewModel.logMood(emoji, label, colorHex)
                }
            )
        }

        // Breathe & Ground Session Banner
        item {
            BreatheGroundBannerCard(onStart = onStartBreathe)
        }

        // Quick Sleep Score Insight
        item {
            val sleepScore by viewModel.sleepScore.collectAsStateWithLifecycle()
            QuickInsightsRow(sleepScore = sleepScore)
        }

        // Section header for custom activities
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "My Activities & Habits",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    val sdfDisplay = remember(selectedDate) {
                        try {
                            val sdfKey = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                            val sdfOut = SimpleDateFormat("EEE, dd MMM", Locale.getDefault())
                            sdfKey.parse(selectedDate)?.let { sdfOut.format(it) } ?: selectedDate
                        } catch (e: Exception) {
                            selectedDate
                        }
                    }
                    Text(
                        text = "Scheduled for $sdfDisplay",
                        style = MaterialTheme.typography.bodySmall.copy(color = SleekSecondaryText)
                    )
                }
                
                Button(
                    onClick = { showAddActivityDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier
                        .height(34.dp)
                        .testTag("add_activity_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Add custom daily activity",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Add", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Mapped list of daily activities
        if (filteredExercises.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp)
                        .border(1.dp, SleekBorder, RoundedCornerShape(16.dp))
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No custom activities scheduled for this day.\nTap Add to schedule some habit routines!",
                        textAlign = TextAlign.Center,
                        fontSize = 12.sp,
                        color = SleekSecondaryText
                    )
                }
            }
        } else {
            items(filteredExercises) { exercise ->
                ExerciseGridItem(
                    exercise = exercise,
                    onToggleComplete = { completed ->
                        viewModel.toggleExercise(exercise.id, completed)
                    }
                )
            }
        }
    }
    
    if (showAddActivityDialog) {
        AddActivityDialog(
            onDismiss = { showAddActivityDialog = false },
            onSave = { title, category, duration, colorHex ->
                viewModel.addCustomActivity(title, category, duration, colorHex)
                showAddActivityDialog = false
            }
        )
    }
}

@Composable
fun ExercisesScreen(viewModel: MainViewModel, onStartBreathe: () -> Unit) {
    val exercisesList by viewModel.exercises.collectAsStateWithLifecycle()
    
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Exercises Based on Your Needs",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Black,
                    letterSpacing = (-0.5).sp,
                    color = MaterialTheme.colorScheme.onBackground
                )
            )
            Text(
                text = "Curated mental health practices targeting well-being.",
                style = MaterialTheme.typography.bodySmall.copy(
                    color = SleekSecondaryText
                )
            )
            Spacer(modifier = Modifier.height(10.dp))
        }

        items(exercisesList) { exercise ->
            ExerciseGridItem(
                exercise = exercise,
                onToggleComplete = { completed ->
                    viewModel.toggleExercise(exercise.id, completed)
                }
            )
        }
    }
}

@Composable
fun ReflectionsHistoryScreen(viewModel: MainViewModel) {
    val reflections by viewModel.reflections.collectAsStateWithLifecycle()
    val moods by viewModel.moodHistory.collectAsStateWithLifecycle()

    var editingReflection by remember { mutableStateOf<Reflection?>(null) }
    var deletingReflection by remember { mutableStateOf<Reflection?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 80.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "My Mental Health Journal",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                )
                Text(
                    text = "Historical tracking of your daily moods and reflection history.",
                    style = MaterialTheme.typography.bodySmall.copy(color = SleekSecondaryText)
                )
                Spacer(modifier = Modifier.height(14.dp))
            }

            // Mood History Logs Row
            if (moods.isNotEmpty()) {
                item {
                    Text(
                        text = "Weekly Mood Log Entries",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold, color = SleekSecondaryText)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(moods) { mood ->
                            val parsedMoodColor = remember(mood.moodColor) {
                                try {
                                    Color(android.graphics.Color.parseColor(mood.moodColor))
                                } catch (e: Exception) {
                                    Color.Gray
                                }
                            }
                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = parsedMoodColor.copy(alpha = 0.5f)
                                ),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .padding(vertical = 10.dp, horizontal = 12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(text = mood.emoji, fontSize = 24.sp)
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = mood.label,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = SleekOnSkyBlue
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    val sdf = SimpleDateFormat("dd MMM", Locale.getDefault())
                                    Text(
                                        text = sdf.format(Date(mood.timestamp)),
                                        fontSize = 9.sp,
                                        color = SleekSecondaryText
                                    )
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                }
            }

            // Chronological reflections
            if (reflections.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Your journal is empty.\nWrite your first reflection on the home screen or tap the floating + button below!",
                            textAlign = TextAlign.Center,
                            color = SleekSecondaryText,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            } else {
                items(reflections) { reflection ->
                    JournalItemCard(
                        reflection = reflection,
                        onEdit = { editingReflection = reflection },
                        onDelete = { deletingReflection = reflection }
                    )
                }
            }
        }

        // Floating Action Button to write journal (Create)
        FloatingActionButton(
            onClick = { showCreateDialog = true },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(bottom = 16.dp, end = 16.dp)
                .testTag("add_journal_fab"),
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = Color.White
        ) {
            Icon(imageVector = Icons.Default.Add, contentDescription = "Add Journal Entry")
        }
    }

    if (showCreateDialog) {
        var textInput by remember { mutableStateOf("") }
        val isAnalyzing by viewModel.isAnalyzingReflection.collectAsStateWithLifecycle()

        Dialog(onDismissRequest = { if (!isAnalyzing) showCreateDialog = false }) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier
                        .padding(24.dp)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "New Journal Entry",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )

                    OutlinedTextField(
                        value = textInput,
                        onValueChange = { textInput = it },
                        placeholder = { Text("Write down your thoughts, achievements, or feelings...") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp),
                        shape = RoundedCornerShape(12.dp),
                        enabled = !isAnalyzing
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(
                            onClick = { showCreateDialog = false },
                            enabled = !isAnalyzing
                        ) {
                            Text("Cancel")
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                viewModel.updateReflectionInput(textInput)
                                viewModel.submitReflection()
                                showCreateDialog = false
                            },
                            enabled = textInput.isNotBlank() && !isAnalyzing,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            if (isAnalyzing) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White)
                            } else {
                                Text("Analyze & Save")
                            }
                        }
                    }
                }
            }
        }
    }

    if (editingReflection != null) {
        var editTextInput by remember { mutableStateOf(editingReflection!!.text) }
        val isAnalyzing by viewModel.isAnalyzingReflection.collectAsStateWithLifecycle()

        Dialog(onDismissRequest = { if (!isAnalyzing) editingReflection = null }) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier
                        .padding(24.dp)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "Edit Journal Entry",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )

                    OutlinedTextField(
                        value = editTextInput,
                        onValueChange = { editTextInput = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp),
                        shape = RoundedCornerShape(12.dp),
                        enabled = !isAnalyzing
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(
                            onClick = { editingReflection = null },
                            enabled = !isAnalyzing
                        ) {
                            Text("Cancel")
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                viewModel.updateReflection(editingReflection!!, editTextInput)
                                editingReflection = null
                            },
                            enabled = editTextInput.isNotBlank() && !isAnalyzing,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Re-Analyze & Update")
                        }
                    }
                }
            }
        }
    }

    if (deletingReflection != null) {
        AlertDialog(
            onDismissRequest = { deletingReflection = null },
            title = { Text("Delete Journal Entry", fontWeight = FontWeight.Bold) },
            text = { Text("Are you sure you want to delete this reflection? This action cannot be undone.") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteReflection(deletingReflection!!)
                        deletingReflection = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Delete", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingReflection = null }) {
                    Text("Cancel")
                }
            },
            containerColor = MaterialTheme.colorScheme.surface
        )
    }
}

@Composable
fun SupportChatScreen(viewModel: MainViewModel) {
    val messages by viewModel.chatMessages.collectAsStateWithLifecycle()
    val chatInput by viewModel.chatInput.collectAsStateWithLifecycle()
    val isLoading by viewModel.isChatLoading.collectAsStateWithLifecycle()
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp)
    ) {
        // Chat Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "AI Companion Chat",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                )
                Text(
                    text = "Always here to listen to your ventilation.",
                    style = MaterialTheme.typography.bodySmall.copy(color = SleekSecondaryText)
                )
            }
            IconButton(
                onClick = { viewModel.clearChatHistory() },
                modifier = Modifier.testTag("clear_chat_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Clear Conversation history",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }

        // Live Chat Messages Grid
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(bottom = 12.dp),
            reverseLayout = false
        ) {
            items(messages) { message ->
                ChatBubble(message = message)
            }
            if (isLoading) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp),
                        horizontalArrangement = Arrangement.Start
                    ) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = SleekSurface),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text(
                                text = "Max is thinking...",
                                modifier = Modifier.padding(12.dp),
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = SleekSecondaryText
                                )
                            )
                        }
                    }
                }
            }
        }

        // Bottom Sending Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TextField(
                value = chatInput,
                onValueChange = { viewModel.updateChatInput(it) },
                placeholder = { Text("Vent anything...") },
                modifier = Modifier
                    .weight(1f)
                    .testTag("chat_input"),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = SleekSurface,
                    unfocusedContainerColor = SleekSurface,
                    disabledContainerColor = SleekSurface,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                shape = RoundedCornerShape(24.dp)
            )
            IconButton(
                onClick = { viewModel.sendChatMessage() },
                enabled = chatInput.isNotBlank() && !isLoading,
                modifier = Modifier
                    .background(
                        if (chatInput.isNotBlank()) MaterialTheme.colorScheme.primary else SleekBorder,
                        CircleShape
                    )
                    .testTag("send_chat_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Send,
                    contentDescription = "Send advice prompt",
                    tint = Color.White
                )
            }
        }
    }
}

@Composable
fun ProfileScreen(viewModel: MainViewModel) {
    val userName by viewModel.userName.collectAsStateWithLifecycle()
    val sleepScore by viewModel.sleepScore.collectAsStateWithLifecycle()
    val progressPercentage by viewModel.progressPercentage.collectAsStateWithLifecycle()
    val isDarkMode by viewModel.isDarkMode.collectAsStateWithLifecycle()
    val isLoggedIn by viewModel.isLoggedInWithGoogle.collectAsStateWithLifecycle()
    val googleEmail by viewModel.googleEmail.collectAsStateWithLifecycle()
    val activeApiKey by viewModel.authorizedGeminiApiKey.collectAsStateWithLifecycle()
    
    var localNameInput by remember { mutableStateOf(userName) }
    var localApiKeyInput by remember { mutableStateOf(activeApiKey) }
    
    LaunchedEffect(userName) {
        localNameInput = userName
    }
    LaunchedEffect(activeApiKey) {
        localApiKeyInput = activeApiKey
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Profile Settings",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.onBackground
                )
            )
            Text(
                text = "Customize your companion configurations.",
                style = MaterialTheme.typography.bodySmall.copy(color = SleekSecondaryText)
            )
            Spacer(modifier = Modifier.height(10.dp))
        }

        // Google Account Identity Info Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = SleekSurface),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(if (isLoggedIn) "🌐" else "👤", fontSize = 32.sp)
                        Column {
                            Text(
                                text = if (isLoggedIn) "Google Account Connected" else "Guest Account",
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            if (isLoggedIn) {
                                Text(
                                    text = googleEmail,
                                    fontSize = 12.sp,
                                    color = SleekSecondaryText
                                )
                            }
                        }
                    }

                    Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Gemini API Access Key",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            TextField(
                                value = localApiKeyInput,
                                onValueChange = { localApiKeyInput = it },
                                placeholder = { Text("Enter Gemini API Key") },
                                modifier = Modifier.weight(1f),
                                singleLine = true,
                                visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
                                colors = TextFieldDefaults.colors(
                                    focusedContainerColor = MaterialTheme.colorScheme.background,
                                    unfocusedContainerColor = MaterialTheme.colorScheme.background,
                                    focusedIndicatorColor = Color.Transparent,
                                    unfocusedIndicatorColor = Color.Transparent
                                ),
                                shape = RoundedCornerShape(12.dp)
                            )
                            Button(
                                onClick = { viewModel.updateGeminiApiKey(localApiKeyInput) },
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(text = "Apply")
                            }
                        }
                        Text(
                            text = if (activeApiKey.isNotEmpty()) "Using custom user-authorized Gemini Key" else "Underlying API fallback (Demo mode enabled)",
                            fontSize = 10.sp,
                            color = if (activeApiKey.isNotEmpty()) Color(0xFF4CAF50) else SleekSecondaryText
                        )
                    }
                }
            }
        }

        // Name customization
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = SleekSurface),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "User Name",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TextField(
                            value = localNameInput,
                            onValueChange = { localNameInput = it },
                            placeholder = { Text("What is your name?") },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("name_setting_input"),
                            singleLine = true,
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = MaterialTheme.colorScheme.background,
                                unfocusedContainerColor = MaterialTheme.colorScheme.background,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent
                            ),
                            shape = RoundedCornerShape(12.dp)
                        )
                        Button(
                            onClick = { viewModel.updateUserName(localNameInput) },
                            enabled = localNameInput.isNotBlank(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(text = "Save")
                        }
                    }
                }
            }
        }

        // Sleep score control slider card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = SleekSurface),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Daily Sleep Quality",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "$sleepScore/100",
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Slider(
                        value = sleepScore.toFloat(),
                        onValueChange = { viewModel.setSleepScore(it.toInt()) },
                        valueRange = 0f..100f
                    )
                    Text(
                        text = "Slide to adjust last night's simulated sleep score to update your wellness dashboard.",
                        fontSize = 11.sp,
                        color = SleekSecondaryText
                    )
                }
            }
        }

        // Aesthetic Dark Theme System Toggle
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = SleekSurface),
                shape = RoundedCornerShape(20.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Aesthetic Dark Theme",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Enforce high-contrast dark visual systems.",
                            fontSize = 11.sp,
                            color = SleekSecondaryText
                        )
                    }
                    Switch(
                        checked = isDarkMode,
                        onCheckedChange = { viewModel.toggleDarkMode(it) }
                    )
                }
            }
        }

        // Logout button
        item {
            Button(
                onClick = { viewModel.logout() },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(
                    text = "Sign Out & Reset Onboarding",
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    fontSize = 14.sp
                )
            }
        }
    }
}

@Composable
fun JournalItemCard(
    reflection: Reflection,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = SleekSurface),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            val sdf = SimpleDateFormat("EEEE, dd MMM yyyy - HH:mm", Locale.getDefault())
            val dateStr = sdf.format(Date(reflection.timestamp))
            
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = dateStr,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = SleekSecondaryText)
                )
                Badge(
                    containerColor = when (reflection.sentiment.lowercase()) {
                        "happy" -> PastelGold
                        "calm" -> PastelGreen
                        "stressed" -> PastelPeach
                        "anxious" -> PastelLavender
                        else -> SleekSkyBlue
                    }
                ) {
                    Text(
                        text = reflection.sentiment,
                        color = SleekOnSkyBlue,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = reflection.text,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onBackground
            )
            if (reflection.aiResponse.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            if (MaterialTheme.colorScheme.surface == BaseSleekSurface) Color.White 
                            else MaterialTheme.colorScheme.background, 
                            RoundedCornerShape(12.dp)
                        )
                        .padding(12.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(text = "✨", fontSize = 16.sp)
                        Text(
                            text = reflection.aiResponse,
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = androidx.compose.ui.text.font.FontFamily.SansSerif),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(10.dp))
            Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))
            
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onEdit,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit journal entry",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete journal entry",
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun ChatBubble(message: ChatMessage) {
    val isUser = message.role == "user"
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        Card(
            colors = CardDefaults.cardColors(
                containerColor = if (isUser) MaterialTheme.colorScheme.primary else SleekSurface
            ),
            shape = RoundedCornerShape(
                topStart = 16.dp,
                topEnd = 16.dp,
                bottomStart = if (isUser) 16.dp else 4.dp,
                bottomEnd = if (isUser) 4.dp else 16.dp
            ),
            modifier = Modifier.widthIn(max = 285.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = message.content,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isUser) Color.White else MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(4.dp))
                val timeSdf = SimpleDateFormat("HH:mm", Locale.getDefault())
                Text(
                    text = timeSdf.format(Date(message.timestamp)),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 8.sp,
                        color = if (isUser) Color.White.copy(alpha = 0.7f) else SleekSecondaryText
                    ),
                    modifier = Modifier.align(Alignment.End)
                )
            }
        }
    }
}

@Composable
fun WeeklyProgressCard(percentage: Int) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
        shape = RoundedCornerShape(28.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
        ) {
            // Decorative circular geometry representation
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .scale(2f)
                    .align(Alignment.BottomEnd)
                    .background(Color.White.copy(alpha = 0.05f), CircleShape)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Your progress",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "$percentage%",
                        style = MaterialTheme.typography.displayMedium.copy(
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Of the weekly plan completed.",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    )
                }
                
                // Ring progress canvas
                Box(
                    modifier = Modifier.size(72.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawCircle(
                            color = Color.White.copy(alpha = 0.2f),
                            style = Stroke(width = 8.dp.toPx())
                        )
                        drawArc(
                            color = Color.White,
                            startAngle = -90f,
                            sweepAngle = (percentage / 100f) * 360f,
                            useCenter = false,
                            style = Stroke(width = 8.dp.toPx())
                        )
                    }
                    Text(
                        text = "$percentage%",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Black,
                            color = Color.White,
                            fontSize = 12.sp
                        )
                    )
                }
            }
        }
    }
}

@Composable
fun DailyReflectionInputCard(
    text: String,
    isAnalyzing: Boolean,
    onTextChange: (String) -> Unit,
    onSubmit: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondary),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Text(
                text = "Daily reflection",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.ExtraBold,
                    color = SleekOnSkyBlue
                )
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "How do you feel about your current emotions? Express them below.",
                style = MaterialTheme.typography.bodySmall.copy(color = SleekSecondaryText)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextField(
                    value = text,
                    onValueChange = onTextChange,
                    placeholder = { Text("Your reflection..", color = SleekSecondaryText) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("reflection_input"),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    ),
                    textStyle = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                )
                
                IconButton(
                    onClick = onSubmit,
                    enabled = text.isNotBlank() && !isAnalyzing,
                    modifier = Modifier
                        .size(36.dp)
                        .scale(0.9f)
                        .background(SleekOnSkyBlue, CircleShape)
                        .testTag("submit_reflection_button")
                ) {
                    if (isAnalyzing) {
                        CircularProgressIndicator(
                            color = Color.White,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(16.dp)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.ArrowForward,
                            contentDescription = "Submit reflection",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DailyMoodTrackerSector(
    latestLoggedMood: MoodLog?,
    onMoodSelect: (String, String, String) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Daily Mood Log",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.onBackground
                )
            )
            if (latestLoggedMood != null) {
                Text(
                    text = "Today: ${latestLoggedMood.emoji} ${latestLoggedMood.label}",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        
        val listMoods = listOf(
            Triple("😊", "Happy", "#FFEBA4"),
            Triple("😌", "Calm", "#C2ECE4"),
            Triple("😔", "Sad", "#F9D6D6"),
            Triple("😰", "Anxious", "#D5D7FF"),
            Triple("😡", "Angry", "#FBD0D0"),
            Triple("😴", "Tired", "#EDD5E6")
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            listMoods.forEach { item ->
                val emoji = item.first
                val label = item.second
                val colorHex = item.third
                val isSelected = latestLoggedMood?.emoji == emoji
                
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onMoodSelect(emoji, label, colorHex) }
                ) {
                    val parsedColor = remember(colorHex) {
                        try {
                            Color(android.graphics.Color.parseColor(colorHex))
                        } catch (e: Exception) {
                            Color.Gray
                        }
                    }
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .scale(if (isSelected) 1.2f else 1.0f)
                            .background(parsedColor, CircleShape)
                            .border(if (isSelected) 2.dp else 0.dp, SleekPrimaryBlue, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = emoji, fontSize = 24.sp)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    )
                }
            }
        }
    }
}

@Composable
fun BreatheGroundBannerCard(onStart: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = SleekPrimaryBlue),
        shape = RoundedCornerShape(28.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .align(Alignment.BottomEnd)
                    .background(Color.White.copy(alpha = 0.08f), CircleShape)
            )

            Column(modifier = Modifier.fillMaxWidth(0.7f)) {
                Box(
                    modifier = Modifier
                        .background(Color.White.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "FEATURED SESSION",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Breathe & Ground",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "A 5-minute exercise to help you find focus during busy days.",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = Color.White.copy(alpha = 0.8f)
                    )
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = onStart,
                    colors = ButtonDefaults.buttonColors(containerColor = SleekSkyBlue),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "Start Now",
                        color = SleekOnSkyBlue,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun QuickInsightsRow(sleepScore: Int) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Card(
            modifier = Modifier.weight(1f),
            colors = CardDefaults.cardColors(containerColor = SleekSurface),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Sleep Score",
                    style = MaterialTheme.typography.labelLarge.copy(color = SleekSecondaryText, fontWeight = FontWeight.Bold)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = "$sleepScore",
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    )
                    Text(
                        text = "/100",
                        style = MaterialTheme.typography.bodySmall.copy(color = SleekSecondaryText)
                    )
                }
            }
        }

        Card(
            modifier = Modifier.weight(1f),
            colors = CardDefaults.cardColors(containerColor = SleekSurface),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Daily Goal",
                    style = MaterialTheme.typography.labelLarge.copy(color = SleekSecondaryText, fontWeight = FontWeight.Bold)
                )
                Spacer(modifier = Modifier.height(10.dp))
                LinearProgressIndicator(
                    progress = { 0.7f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "70% Completed",
                    style = MaterialTheme.typography.labelMedium.copy(color = SleekSecondaryText, fontSize = 10.sp)
                )
            }
        }
    }
}

@Composable
fun ExerciseGridItem(exercise: Exercise, onToggleComplete: (Boolean) -> Unit) {
    val parsedExerciseColor = remember(exercise.colorHex) {
        try {
            Color(android.graphics.Color.parseColor(exercise.colorHex))
        } catch (e: Exception) {
            Color.LightGray
        }
    }
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = parsedExerciseColor.copy(alpha = 0.4f)
        ),
        shape = RoundedCornerShape(24.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = exercise.category,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = SleekSecondaryText
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = exercise.title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = exercise.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = SleekSecondaryText,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Duration: ${exercise.durationMinutes} mins",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            
            // Completion Toggle Checkbox
            IconButton(
                onClick = { onToggleComplete(!exercise.completed) },
                modifier = Modifier
                    .size(44.dp)
                    .background(
                        if (exercise.completed) SleekOnSkyBlue else Color.White,
                        CircleShape
                    )
                    .border(2.dp, SleekOnSkyBlue, CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Task Complete Toggle Checkbox",
                    tint = if (exercise.completed) Color.White else SleekOnSkyBlue,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun MindfulBottomNavigation(selectedTab: Int, onTabSelected: (Int) -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp)
            .windowInsetsPadding(WindowInsets.navigationBars),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f)
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 10.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp, horizontal = 12.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val menuItems = listOf(
                    Triple(0, Icons.Filled.Home, "Home"),
                    Triple(1, Icons.Filled.Star, "Practices"),
                    Triple(2, Icons.Filled.Favorite, "Journal"),
                    Triple(3, Icons.Filled.Send, "Support"),
                    Triple(4, Icons.Filled.Person, "Profile")
                )

                menuItems.forEach { item ->
                    val index = item.first
                    val icon = item.second
                    val title = item.third
                    val isSelected = selectedTab == index

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                                else Color.Transparent
                            )
                            .clickable { onTabSelected(index) }
                            .padding(vertical = 8.dp, horizontal = 12.dp)
                            .testTag("tab_$title"),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = "$title Icon tab",
                                tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = title,
                                fontSize = 9.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BreatheAndGroundDialog(onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = SleekBackground),
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .wrapContentHeight()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Breathe & Ground",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Black,
                        color = SleekPrimaryBlue
                    )
                )
                Text(
                    text = "Follow the pulse to sync your breath and trigger physical relaxation.",
                    textAlign = TextAlign.Center,
                    color = SleekSecondaryText,
                    fontSize = 13.sp
                )
                
                // Animated Breathing Circle Canvas
                Box(
                    modifier = Modifier
                        .size(180.dp)
                        .padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
                    val pulseScale by infiniteTransition.animateFloat(
                        initialValue = 0.65f,
                        targetValue = 1.35f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(4000, easing = FastOutSlowInEasing),
                            repeatMode = RepeatMode.Reverse
                        ),
                        label = "pulsescale"
                    )
                    
                    // Display text labels driven by pulse bounds
                    val phase = when {
                        pulseScale < 0.85f -> "Hold..."
                        pulseScale > 1.20f -> "Inhale..."
                        else -> "Exhale..."
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .scale(pulseScale)
                            .background(SleekSkyBlue.copy(alpha = 0.5f), CircleShape)
                            .border(6.dp, SleekPrimaryBlue.copy(alpha = 0.8f), CircleShape)
                    )
                    
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = phase,
                            fontWeight = FontWeight.Black,
                            fontSize = 18.sp,
                            color = SleekOnSkyBlue
                        )
                        Text(
                            text = if (phase == "Inhale...") "Nose" else "Mouth",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = SleekSecondaryText
                        )
                    }
                }
                
                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "I feel focused",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun OnboardingScreen(
    viewModel: MainViewModel,
    onComplete: () -> Unit
) {
    var step by remember { mutableStateOf(1) }
    var googleEmailInput by remember { mutableStateOf("saefulrohmansmantika@gmail.com") }
    var googleNameInput by remember { mutableStateOf("Saeful Rohman") }
    var customApiKeyInput by remember { mutableStateOf("") }
    var showGoogleAuthDialog by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Visual Indicator
            Box(
                modifier = Modifier
                    .size(160.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = when (step) {
                        1 -> "🌱"
                        2 -> "✨"
                        else -> "🔑"
                    },
                    fontSize = 64.sp
                )
            }

            // Titles & Descriptions
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = when (step) {
                        1 -> "Welcome to Mindful"
                        2 -> "Intelligent Self-Care"
                        else -> "Google Account Access"
                    },
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Black),
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = when (step) {
                        1 -> "Your secure, personal sanctuary to practice meditation, track activity goals, and build consistent clarity habits."
                        2 -> "Express yourself in your mental health journal. Let our companion Max analyze sentiments and provide warm guidance."
                        else -> "Sign in via Google Secure Link to authorize cloud integration, saving your habits or configuring your Gemini API access!"
                    },
                    style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            // Progress dots
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                (1..3).forEach { index ->
                    Box(
                        modifier = Modifier
                            .size(width = if (step == index) 24.dp else 8.dp, height = 8.dp)
                            .clip(CircleShape)
                            .background(
                                if (step == index) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.2f)
                            )
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // CTA Navigation Button
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (step < 3) {
                    Button(
                        onClick = { step++ },
                        modifier = Modifier
                            .fillMaxWidth(0.85f)
                            .height(52.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text("Next", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                    TextButton(onClick = onComplete) {
                        Text("Skip onboarding", color = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f))
                    }
                } else {
                    Button(
                        onClick = { showGoogleAuthDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier
                            .fillMaxWidth(0.85f)
                            .height(52.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("🌐", fontSize = 18.sp)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("Sign In with Google", fontSize = 15.sp, fontWeight = FontWeight.Black)
                        }
                    }

                    TextButton(onClick = {
                        viewModel.loginWithGoogle("guest@example.com", "Guest User", "")
                        onComplete()
                    }) {
                        Text("Continue as Guest (Offline)", color = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f))
                    }
                }
            }
        }
    }

    if (showGoogleAuthDialog) {
        Dialog(onDismissRequest = { showGoogleAuthDialog = false }) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier
                        .padding(24.dp)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("🔐", fontSize = 28.sp)
                        Column {
                            Text(
                                "Google Secure Login",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black)
                            )
                            Text(
                                "Integrating cloud permissions",
                                style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                            )
                        }
                    }

                    // Secure divider
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                    )

                    OutlinedTextField(
                        value = googleEmailInput,
                        onValueChange = { googleEmailInput = it },
                        label = { Text("Google Account Email") },
                        placeholder = { Text("e.g. user@gmail.com") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    OutlinedTextField(
                        value = googleNameInput,
                        onValueChange = { googleNameInput = it },
                        label = { Text("Google Display Name") },
                        placeholder = { Text("e.g. Saeful Rohman") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            "Gemini API Key Permission (Optional)",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        )
                        OutlinedTextField(
                            value = customApiKeyInput,
                            onValueChange = { customApiKeyInput = it },
                            placeholder = { Text("Enter your AI Studio API Key") },
                            modifier = Modifier.fillMaxWidth(),
                            visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
                            shape = RoundedCornerShape(12.dp)
                        )
                        Text(
                            "Your API key operates locally under your authorization and enables conversational AI with Max.",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                            lineHeight = 14.sp
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(onClick = { showGoogleAuthDialog = false }) {
                            Text("Cancel")
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                viewModel.loginWithGoogle(
                                    email = googleEmailInput,
                                    displayName = googleNameInput.ifBlank { "Google User" },
                                    customApiKey = customApiKeyInput
                                )
                                showGoogleAuthDialog = false
                                onComplete()
                            },
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Authorize & Confirm", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
