package com.example.spmmanager.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "projects")
data class Project(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val description: String,
    val startDate: Long, // Stored as timestamp
    val endDate: Long, // Stored as timestamp
    val budget: Double,
    val status: String, // e.g., "Planning", "In Progress", "Completed", "On Hold"
    val stakeholders: String // Comma-separated list of stakeholder names
)

