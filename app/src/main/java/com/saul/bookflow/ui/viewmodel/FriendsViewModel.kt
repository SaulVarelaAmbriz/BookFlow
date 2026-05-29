package com.saul.bookflow.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.saul.bookflow.data.local.BookEntity
import com.saul.bookflow.data.local.entity.UserEntity
import com.saul.bookflow.data.repository.FriendRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FriendsViewModel @Inject constructor(
    private val repository: FriendRepository
) : ViewModel() {

    private val _searchResults =
        MutableStateFlow<List<UserEntity>>(emptyList())

    val searchResults: StateFlow<List<UserEntity>>
            = _searchResults

    private val _friends =
        MutableStateFlow<List<UserEntity>>(emptyList())

    val friends: StateFlow<List<UserEntity>>
            = _friends

    private val _friendBooks =
        MutableStateFlow<List<BookEntity>>(emptyList())

    val friendBooks: StateFlow<List<BookEntity>>
            = _friendBooks

    private val _message =
        MutableStateFlow("")

    val message: StateFlow<String>
            = _message

    init {
        loadFriends()
    }

    fun searchUsers(query: String) {

        if (query.isBlank()) {
            _searchResults.value = emptyList()
            return
        }

        viewModelScope.launch {

            _searchResults.value =
                repository.searchUsers(query)
        }
    }

    fun addFriend(friendUserId: Int) {

        viewModelScope.launch {

            val result =
                repository.addFriend(friendUserId)

            if (result.isSuccess) {

                _message.value =
                    result.getOrNull() ?: "Amigo agregado"

                loadFriends()

            } else {

                _message.value =
                    result.exceptionOrNull()?.message
                        ?: "Error"
            }
        }
    }

    fun loadFriends() {

        viewModelScope.launch {

            _friends.value =
                repository.getFriends()
        }
    }

    fun removeFriend(friendUserId: Int) {

        viewModelScope.launch {

            repository.removeFriend(friendUserId)

            loadFriends()
        }
    }

    fun loadFriendBooks(friendUserId: Int) {

        viewModelScope.launch {

            _friendBooks.value =
                repository.getFriendReadingBooks(friendUserId)
        }
    }

    fun clearMessage() {
        _message.value = ""
    }
}