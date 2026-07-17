package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Wc
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.example.ui.components.HavkarTopAppBar

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.compose.viewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SkillsScreen(viewModel: HavkarViewModel = viewModel()) {
    val language by viewModel.language.collectAsState()
    val childName by viewModel.childName.collectAsState()
    val isLoading by viewModel.isLoadingSkillAdvice.collectAsState()
    val advice by viewModel.skillAdviceResult.collectAsState()
    val history by viewModel.skillPracticeHistory.collectAsState()
    var selectedSkillType by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        HavkarTopAppBar(
            language = language,
            childName = childName,
            onLanguageToggle = { viewModel.setLanguage(if (language == "badini") "sorani" else "badini") },
            onProfileClick = { viewModel.setShowProfileDialog(true) }
        )
        
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "کارامەییێن ژیانێ",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Button(
                    onClick = { 
                        selectedSkillType = "کەڤچکی"
                        viewModel.getSkillAdvice("spoon") 
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(1f).padding(horizontal = 4.dp)
                ) {
                    Text("🍴 کەڤچکی", style = MaterialTheme.typography.bodySmall)
                }
                Button(
                    onClick = { 
                        selectedSkillType = "خارنا نوو"
                        viewModel.getSkillAdvice("food") 
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(1f).padding(horizontal = 4.dp)
                ) {
                    Text("🍎 خارنا نوو", style = MaterialTheme.typography.bodySmall)
                }
                Button(
                    onClick = { 
                        selectedSkillType = "جلک ژبەرکرن"
                        viewModel.getSkillAdvice("clothes") 
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(1f).padding(horizontal = 4.dp)
                ) {
                    Text("👕 جلک ژبەرکرن", style = MaterialTheme.typography.bodySmall)
                }
            }
            
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(16.dp)
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center),
                        color = MaterialTheme.colorScheme.primary
                    )
                } else {
                    Text(
                        text = advice ?: "هەر چالاکیەکێ هەلبژێرە",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Right,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            if (advice != null && !isLoading && selectedSkillType != null) {
                Button(
                    onClick = { viewModel.logSkillPractice(selectedSkillType!!) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("تۆمارکرنا ڕاهێنانێ بۆ ($selectedSkillType)")
                }
            }

            if (history.isNotEmpty()) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "مێژووی ڕاهێنانەکان",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.align(Alignment.End)
                )

                // 30-day practice chart
                val now = System.currentTimeMillis()
                val dayInMillis = 1000 * 60 * 60 * 24L
                val last30DaysStats = (29 downTo 0).map { i ->
                    val time = now - (i * dayInMillis)
                    val count = history.count { log ->
                        (log.timestamp / dayInMillis) == (time / dayInMillis)
                    }
                    count
                }
                
                val maxCount = last30DaysStats.maxOrNull()?.coerceAtLeast(1) ?: 1

                Card(
                    modifier = Modifier.fillMaxWidth().height(150.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("ڕێژەی ڕاهێنان (٣٠ ڕۆژی ڕابردوو)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(8.dp))
                        androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
                            val path = androidx.compose.ui.graphics.Path()
                            val width = size.width
                            val height = size.height
                            val stepX = width / (last30DaysStats.size - 1)
                            
                            last30DaysStats.forEachIndexed { index, count ->
                                val x = index * stepX
                                val y = height - (count.toFloat() / maxCount.toFloat() * height)
                                
                                if (index == 0) {
                                    path.moveTo(x, y)
                                } else {
                                    path.lineTo(x, y)
                                }
                                
                                drawCircle(
                                    color = androidx.compose.ui.graphics.Color(0xFF4CAF50),
                                    radius = 4f,
                                    center = androidx.compose.ui.geometry.Offset(x, y)
                                )
                            }
                            
                            drawPath(
                                path = path,
                                color = androidx.compose.ui.graphics.Color(0xFF4CAF50),
                                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3f)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                
                history.forEach { log ->
                    val dateStr = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date(log.timestamp))
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(MaterialTheme.colorScheme.outlineVariant))
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = dateStr, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(text = log.skillType, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
            }
        }
    }
}
