package com.saul.bookflow.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.saul.bookflow.data.local.dao.FriendDao
import com.saul.bookflow.data.local.dao.UserDao
import com.saul.bookflow.data.local.entity.FriendEntity
import com.saul.bookflow.data.local.entity.UserEntity

@Database(
    entities = [
        BookEntity::class,
        UserEntity::class,
        FriendEntity::class
    ],
    version = 6,
    exportSchema = false
)
abstract class BookDatabase : RoomDatabase() {

    abstract fun bookDao(): BookDao

    abstract fun userDao(): UserDao

    abstract fun friendDao(): FriendDao
}