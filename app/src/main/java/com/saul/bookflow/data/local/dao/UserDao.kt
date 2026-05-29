package com.saul.bookflow.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.saul.bookflow.data.local.entity.UserEntity

@Dao
interface UserDao {

    @Insert
    suspend fun insertUser(user: UserEntity)

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): UserEntity?

    @Query("SELECT * FROM users WHERE email = :email AND password = :password LIMIT 1")
    suspend fun login(email: String, password: String): UserEntity?

    @Query("""
        SELECT * FROM users 
        WHERE username LIKE '%' || :query || '%' 
        OR email LIKE '%' || :query || '%'
    """)
    suspend fun searchUsers(query: String): List<UserEntity>
}