package com.saul.bookflow.data.repository

import com.saul.bookflow.data.local.BookDao
import com.saul.bookflow.data.local.BookEntity
import com.saul.bookflow.data.local.dao.FriendDao
import com.saul.bookflow.data.local.dao.UserDao
import com.saul.bookflow.data.local.entity.FriendEntity
import com.saul.bookflow.data.local.entity.UserEntity
import com.saul.bookflow.data.local.session.SessionManager
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FriendRepository @Inject constructor(
    private val friendDao: FriendDao,
    private val userDao: UserDao,
    private val bookDao: BookDao,
    private val sessionManager: SessionManager
) {

    private fun currentUserId(): Int {
        return sessionManager.getUserId()
    }

    suspend fun searchUsers(query: String): List<UserEntity> {
        val currentUser = currentUserId()

        return userDao.searchUsers(query)
            .filter {
                it.userId != currentUser
            }
    }

    suspend fun addFriend(friendUserId: Int): Result<String> {
        val currentUser = currentUserId()

        if (currentUser == -1) {
            return Result.failure(
                Exception("No hay usuario activo")
            )
        }

        if (currentUser == friendUserId) {
            return Result.failure(
                Exception("No puedes agregarte a ti mismo")
            )
        }

        val existingFriendship =
            friendDao.getFriendship(
                userId = currentUser,
                friendUserId = friendUserId
            )

        if (existingFriendship != null) {
            return Result.failure(
                Exception("Este usuario ya es tu amigo")
            )
        }

        val friendship = FriendEntity(
            userId = currentUser,
            friendUserId = friendUserId
        )

        friendDao.insertFriend(friendship)

        return Result.success("Amigo agregado")
    }

    suspend fun getFriends(): List<UserEntity> {
        return friendDao.getFriendsForUser(currentUserId())
    }

    suspend fun removeFriend(friendUserId: Int) {
        friendDao.deleteFriend(
            userId = currentUserId(),
            friendUserId = friendUserId
        )
    }

    suspend fun getFriendReadingBooks(friendUserId: Int): List<BookEntity> {
        return bookDao.getReadingBooksOnce(friendUserId)
    }
}