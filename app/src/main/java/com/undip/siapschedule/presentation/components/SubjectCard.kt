package com.undip.siapschedule.presentation.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Subject Card Component - matching the PWA's TodayCard design
 * Displays subject information in a colored card
 */
@Composable
fun SubjectCard(
    courseName: String,
    lecturer: String,
    room: String,
    startTime: String,
    endTime: String,
    color: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor = parseSubjectColor(color)
    val textColor = if (isLightColor(color)) Color.Black else Color.White

    Card(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(140.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = bgColor
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top section - course name and room
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = courseName,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = textColor
                        ),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color.White.copy(alpha = 0.3f),
                        modifier = Modifier.padding(top = 4.dp)
                    ) {
                        Text(
                            text = room,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = Color.White,
                                fontWeight = FontWeight.Medium
                            ),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                // Lecturer info
                Column(
                    horizontalAlignment = Alignment.End,
                    modifier = Modifier.padding(start = 8.dp)
                ) {
                    Text(
                        text = lecturer,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = textColor,
                            fontSize = 11.sp
                        ),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Bottom section - time
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column {
                    Text(
                        text = startTime,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = textColor
                        )
                    )
                    Text(
                        text = "Start",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = textColor,
                            fontSize = 11.sp
                        )
                    )
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White.copy(alpha = 0.3f)
                ) {
                    Text(
                        text = "$startTime - $endTime",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        ),
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = endTime,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = textColor
                        )
                    )
                    Text(
                        text = "End",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = textColor,
                            fontSize = 11.sp
                        )
                    )
                }
            }
        }
    }
}

/**
 * Parse color string to Color object
 */
fun parseSubjectColor(colorString: String): Color {
    return when (colorString.lowercase()) {
        "blue" -> Color(0xFF3B82F6)
        "purple" -> Color(0xFF8B5CF6)
        "pink" -> Color(0xFFEC4899)
        "green" -> Color(0xFF10B981)
        "yellow" -> Color(0xFFF59E0B)
        "red" -> Color(0xFFEF4444)
        "indigo" -> Color(0xFF6366F1)
        "teal" -> Color(0xFF14B8A6)
        "orange" -> Color(0xFFF97316)
        else -> Color(0xFF3B82F6) // Default to blue
    }
}

/**
 * Check if color is light or dark for text contrast
 */
fun isLightColor(colorString: String): Boolean {
    return colorString.lowercase() in listOf("yellow", "teal")
}
