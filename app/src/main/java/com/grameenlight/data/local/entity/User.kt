package com.grameenlight.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.grameenlight.domain.UserRole

@Entity(tableName = "users")
data class User(
    @PrimaryKey val uid: String,
    val name: String,
    val email: String,
    val role: UserRole
)
