package com.saul.bookflow.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "friends")
data class FriendEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val userId: Int,
    val friendUserId: Int,

    val createdAt: Long = System.currentTimeMillis()
)