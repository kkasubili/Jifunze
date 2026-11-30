package com.example.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "users",
    indices = [Index(value = ["email"], unique = true)]
)
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fullName: String,
    val email: String,
    val passwordHash: String,
    val role: String, // UserRole.name
    val institution: String = "",
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "categories",
    indices = [Index(value = ["educationLevel", "subject", "classGrade"], unique = true)]
)
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val educationLevel: String, // EducationLevel.name
    val subject: String,
    val classGrade: String,
    val description: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "resources",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["uploadedByUserId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["educationLevel"]),
        Index(value = ["resourceType"]),
        Index(value = ["uploadedByUserId"])
    ]
)
data class ResourceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String,
    val resourceType: String, // ResourceType.name
    val educationLevel: String, // EducationLevel.name
    val subject: String,
    val classGrade: String,
    val fileName: String,
    val filePath: String,
    val fileSizeBytes: Long,
    val pageCount: Int,
    val downloadCount: Int = 0,
    val uploadedByUserId: Long? = null,
    val uploadedByName: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "download_logs",
    foreignKeys = [
        ForeignKey(
            entity = ResourceEntity::class,
            parentColumns = ["id"],
            childColumns = ["resourceId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["resourceId"]), Index(value = ["downloadedAt"])]
)
data class DownloadLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val resourceId: Long,
    val resourceTitle: String,
    val educationLevel: String,
    val resourceType: String,
    val userId: Long? = null,
    val userName: String = "Guest",
    val downloadedAt: Long = System.currentTimeMillis()
)
