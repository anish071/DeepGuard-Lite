package com.deepguardlite.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "forensic_reports")
data class ForensicReport(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val fileName: String,
    val filePath: String,
    val fileHash: String,
    val mediaType: MediaType,
    val timestamp: Long,
    val videoAuthenticityScore: Float?,
    val audioAuthenticityScore: Float?,
    val watermarkVerified: Boolean?,
    val watermarkMessage: String?,
    val manipulatedFrames: String?, // JSON array of frame timestamps
    val analysisTimeMs: Long,
    val reportJson: String
)

enum class MediaType {
    VIDEO, AUDIO, BOTH
}
