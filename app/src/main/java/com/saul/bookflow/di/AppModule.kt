package com.saul.bookflow.di

import android.content.Context
import androidx.room.Room
import com.saul.bookflow.data.local.BookDao
import com.saul.bookflow.data.local.BookDatabase
import com.saul.bookflow.data.local.dao.FriendDao
import com.saul.bookflow.data.local.dao.UserDao
import com.saul.bookflow.data.local.session.SessionManager
import com.saul.bookflow.data.repository.BookRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context
    ): BookDatabase {
        return Room.databaseBuilder(
            context,
            BookDatabase::class.java,
            "book_db"
        )
            .fallbackToDestructiveMigration()
            .build()
    }

    @Provides
    fun provideDao(db: BookDatabase): BookDao {
        return db.bookDao()
    }

    @Provides
    fun provideUserDao(db: BookDatabase): UserDao {
        return db.userDao()
    }

    @Provides
    fun provideFriendDao(db: BookDatabase): FriendDao {
        return db.friendDao()
    }

    @Provides
    @Singleton
    fun provideRepository(
        dao: BookDao,
        sessionManager: SessionManager
    ): BookRepository {
        return BookRepository(
            dao = dao,
            sessionManager = sessionManager
        )
    }
}