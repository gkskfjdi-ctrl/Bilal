package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "skill_practice_logs")
data class SkillPracticeLog(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val skillType: String,
    val timestamp: Long = System.currentTimeMillis()
)
