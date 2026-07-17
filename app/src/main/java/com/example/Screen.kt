package com.example

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AssignmentTurnedIn
import androidx.compose.material.icons.filled.FontDownload
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    object Assessment : Screen("assessment", "هەڵسەنگاندن", Icons.Filled.AssignmentTurnedIn)
    object Literacy : Screen("literacy", "پیتەکان", Icons.Filled.FontDownload)
    object Skills : Screen("skills", "کارامەییەکان", Icons.Filled.School)
    object Chat : Screen("chat", "چات", Icons.Filled.SmartToy)
}
