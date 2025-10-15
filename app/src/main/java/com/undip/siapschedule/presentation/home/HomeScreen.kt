package com.undip.siapschedule.presentation.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.undip.siapschedule.presentation.components.SubjectCard
import com.undip.siapschedule.presentation.navigation.Screen
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Home Screen - matching PWA design
 * Shows current date, today's schedule, and upcoming tasks
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: NavController,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val currentDate = remember { LocalDate.now() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "SIAP UNDIP",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Text(
                            text = formatDate(currentDate),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { navController.navigate(Screen.Settings.route) }) {
                        Icon(Icons.Filled.Settings, contentDescription = "Settings")
                    }
                    IconButton(onClick = { navController.navigate(Screen.QRScanner.route) }) {
                        Icon(Icons.Filled.QrCodeScanner, contentDescription = "QR Scanner")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { /* TODO: Open add subject dialog */ },
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Add")
            }
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Current Date Section
            item {
                CurrentDateCard(currentDate)
            }

            // Your Courses Section (moved up)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Your Courses",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold
                        )
                    )
                    TextButton(onClick = { navController.navigate(Screen.Schedule.route) }) {
                        Text("View more")
                    }
                }
            }

            item {
                if (state.allSubjects.isNotEmpty()) {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(state.allSubjects.take(5)) { subject ->
                            CourseCard(
                                courseName = subject.name,
                                courseCode = subject.category.orEmpty(),
                                color = getCategoryColor(subject.category),
                                onClick = {
                                    navController.navigate(
                                        Screen.SubjectDetail.createRoute(subject.id)
                                    )
                                }
                            )
                        }
                    }
                }
            }

            // Today's Schedule Section (moved down)
            item {
                Text(
                    text = "Today's Schedule",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold
                    )
                )
            }

            if (state.isLoading) {
                items(2) {
                    ShimmerSubjectCard()
                }
            } else if (state.todaySubjects.isEmpty()) {
                item {
                    EmptyStateCard(
                        title = "No Classes Today",
                        subtitle = "Enjoy your free day!"
                    )
                }
            } else {
                items(state.todaySubjects) { subject ->
                    SubjectCard(
                        courseName = subject.name,
                        lecturer = subject.lecturer.firstOrNull() ?: "No Lecturer",
                        room = subject.room,
                        startTime = subject.startTime,
                        endTime = subject.endTime,
                        color = getCategoryColor(subject.category),
                        onClick = {
                            navController.navigate(
                                Screen.SubjectDetail.createRoute(subject.id)
                            )
                        }
                    )
                }
            }

            // Upcoming Tasks Section
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Upcoming Tasks",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold
                        )
                    )
                    TextButton(onClick = { navController.navigate(Screen.Tasks.route) }) {
                        Text("View more")
                    }
                }
            }

            if (state.upcomingTasks.isEmpty()) {
                item {
                    EmptyStateCard(
                        title = "No Upcoming Tasks",
                        subtitle = "You're all caught up!"
                    )
                }
            } else {
                items(state.upcomingTasks.take(3)) { task ->
                    com.undip.siapschedule.presentation.tasks.TaskCard(
                        task = task,
                        subjects = state.allSubjects,
                        onTaskClick = {
                            navController.navigate(Screen.Tasks.route)
                        },
                        onToggleStatus = {
                            // Optional: implement quick status toggle
                        },
                        onDelete = {
                            // Disable delete from home, redirect to tasks page
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun CurrentDateCard(date: LocalDate) {
    val dayOfWeek = date.dayOfWeek.getDisplayName(
        java.time.format.TextStyle.FULL,
        Locale("id", "ID")
    )
    val dayOfMonth = date.dayOfMonth

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(100.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = dayOfWeek,
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.Bold
                    )
                )
                Text(
                    text = formatDate(date),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                )
            }

            Text(
                text = dayOfMonth.toString(),
                style = MaterialTheme.typography.displayLarge.copy(
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
fun CourseCard(
    courseName: String,
    courseCode: String,
    color: String,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .width(200.dp)
            .height(100.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = com.undip.siapschedule.presentation.components.parseSubjectColor(color)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = courseName,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = androidx.compose.ui.graphics.Color.White
                ),
                maxLines = 2
            )
            Text(
                text = courseCode,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.9f)
                )
            )
        }
    }
}

@Composable
fun TaskItem(
    task: com.undip.siapschedule.data.model.TaskEntity,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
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
                    text = task.title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.SemiBold
                    )
                )
                task.category.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
            }

            Text(
                text = task.priority.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = when (task.priority) {
                    "high" -> MaterialTheme.colorScheme.error
                    "medium" -> androidx.compose.ui.graphics.Color(0xFFF59E0B)
                    else -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                }
            )
        }
    }
}

@Composable
fun EmptyStateCard(title: String, subtitle: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold
                )
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
        }
    }
}

@Composable
fun ShimmerSubjectCard() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(140.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {}
}

fun formatDate(date: LocalDate): String {
    val formatter = DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy", Locale("id", "ID"))
    return date.format(formatter)
}

fun getCategoryColor(category: String?): String {
    return when (category?.lowercase()) {
        "lecture", "kuliah" -> "#3B82F6" // Blue
        "lab", "praktikum" -> "#10B981" // Green
        "seminar" -> "#F59E0B" // Orange
        "exam", "ujian" -> "#EF4444" // Red
        else -> "#6366F1" // Default Indigo
    }
}
