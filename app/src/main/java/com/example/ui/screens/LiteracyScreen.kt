package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.HavkarTopAppBar

@Composable
fun LiteracyScreen(viewModel: HavkarViewModel = viewModel()) {
    val language by viewModel.language.collectAsState()
    val selectedLetter by viewModel.selectedLetter.collectAsState()
    val aiResponse by viewModel.letterAiResponse.collectAsState()
    val isLoading by viewModel.isLoadingLetter.collectAsState()
    val childName by viewModel.childName.collectAsState()

    val kurdishLetters = listOf(
        "ئ", "ا", "ب", "پ", "ت", "ج", "چ", "ح", "خ", "د", "ر", "ڕ", "ز", "ژ", "س", "ش",
        "ع", "غ", "ف", "ڤ", "ق", "ک", "گ", "ل", "ڵ", "م", "ن", "و", "ۆ", "وو", "هـ", "ە", "ی", "ێ"
    )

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
        ) {
            // Display Area
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // Camera Placeholder
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFFDDDDDD)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("📷 [ لایڤ کامیرە و ڤیدیۆ ]", color = Color(0xFF777777), fontSize = 16.sp)
                }
                
                Spacer(modifier = Modifier.height(20.dp))

                // Result Box
                if (selectedLetter != null) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "پیتا دەستنیشانکری: $selectedLetter",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color(0xFF4CAF50),
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Start
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            
                            if (isLoading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(24.dp).align(Alignment.CenterHorizontally),
                                    color = Color(0xFF4CAF50)
                                )
                            } else {
                                Text(
                                    "بەرسڤا زیرەکیا دەستکرد:",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = Color(0xFF777777),
                                    modifier = Modifier.fillMaxWidth(),
                                    textAlign = TextAlign.Start
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = aiResponse ?: "",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    lineHeight = 22.sp,
                                    modifier = Modifier.fillMaxWidth(),
                                    textAlign = TextAlign.Start
                                )
                            }
                        }
                    }
                } else {
                    Text(
                        "دەستێ خۆ بدە پیتەکێ دا چالاکی دگەل زیرەکیا دەستکرد دەستپێبکەت",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF666666),
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Keyboard Container
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp),
                shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 10.dp)
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "کیبۆردا پیتێن کوردی",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color(0xFF888888),
                        modifier = Modifier.padding(bottom = 5.dp)
                    )
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 45.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(kurdishLetters) { letter ->
                            Box(
                                modifier = Modifier
                                    .aspectRatio(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFFF0F0F0))
                                    .border(1.dp, Color(0xFFE0E0E0), RoundedCornerShape(8.dp))
                                    .clickable { viewModel.generateLetterActivity(letter) },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = letter,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = Color(0xFF333333)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

