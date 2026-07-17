package com.example.ui.components

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun ProfileDialog(
    initialName: String,
    initialAge: String,
    initialSeverity: String,
    initialMealTime: String,
    initialMedTime: String,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, String) -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    var age by remember { mutableStateOf(initialAge) }
    var severity by remember { mutableStateOf(initialSeverity) }
    var mealTime by remember { mutableStateOf(initialMealTime) }
    var medTime by remember { mutableStateOf(initialMedTime) }
    val context = LocalContext.current

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                "رێکخستنا پرۆفایلی",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("ناڤ") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = age,
                    onValueChange = { age = it },
                    label = { Text("تەمەن") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = severity,
                    onValueChange = { severity = it },
                    label = { Text("ئاستی ئۆتیزم (سڤک، مامناڤەند، دژوار)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = mealTime,
                    onValueChange = { mealTime = it },
                    label = { Text("دەمێ خارنێ (مثال: 08:00)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = medTime,
                    onValueChange = { medTime = it },
                    label = { Text("دەمێ دەرمانان (مثال: 12:00)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(name, age, severity, mealTime, medTime)
                    Toast.makeText(context, "سەرکەفتن: ئاگەهداریا تە هاتە دانان!", Toast.LENGTH_SHORT).show()
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text("خەزنکرن و چالاککرنا ئاگەهداریان")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("داخستن", color = MaterialTheme.colorScheme.onSurface)
            }
        },
        shape = RoundedCornerShape(16.dp)
    )
}
