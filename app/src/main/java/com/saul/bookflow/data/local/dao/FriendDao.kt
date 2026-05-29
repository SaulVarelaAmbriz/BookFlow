package com.saul.bookflow.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.saul.bookflow.data.local.entity.FriendEntity
import com.saul.bookflow.data.local.entity.UserEntity

@Dao
interface FriendDao {

    @Insert
    suspend fun insertFriend(friend: FriendEntity)

    @Query("""
        SELECT * FROM friends 
        WHERE userId = :userId 
        AND friendUserId = :friendUserId 
        LIMIT 1
    """)
    suspend fun getFriendship(
        userId: Int,
        friendUserId: Int
    ): FriendEntity?

    @Query("""
        SELECT users.* FROM users
        INNER JOIN friends 
        ON users.userId = friends.friendUserId
        WHERE friends.userId = :userId
    """)
    suspend fun getFriendsForUser(userId: Int): List<UserEntity>

    @Query("""
        DELETE FROM friends
        WHERE userId = :userId
        AND friendUserId = :friendUserId
    """)
    suspend fun deleteFriend(
        userId: Int,
        friendUserId: Int
    )
}