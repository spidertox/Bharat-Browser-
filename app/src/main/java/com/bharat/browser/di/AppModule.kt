package com.bharat.browser.di

import android.content.Context
import androidx.room.Room
import com.bharat.browser.core.common.Constants
import com.bharat.browser.core.database.BharatDatabase
import com.bharat.browser.core.database.dao.AdBlockExceptionDao
import com.bharat.browser.core.database.dao.BookmarkDao
import com.bharat.browser.core.database.dao.DownloadDao
import com.bharat.browser.core.database.dao.HistoryDao
import com.bharat.browser.core.database.dao.NoteDao
import com.bharat.browser.core.database.dao.TabDao
import com.bharat.browser.core.datastore.PreferencesManager
import com.bharat.browser.core.update.UpdateChecker
import com.squareup.okhttp3.OkHttpClient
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
    fun provideDatabase(@ApplicationContext context: Context): BharatDatabase {
        return Room.databaseBuilder(
            context.applicationContext,
            BharatDatabase::class.java,
            Constants.DATABASE_NAME
        ).build()
    }

    @Provides
    fun provideBookmarkDao(db: BharatDatabase): BookmarkDao = db.bookmarkDao()

    @Provides
    fun provideHistoryDao(db: BharatDatabase): HistoryDao = db.historyDao()

    @Provides
    fun provideTabDao(db: BharatDatabase): TabDao = db.tabDao()

    @Provides
    fun provideDownloadDao(db: BharatDatabase): DownloadDao = db.downloadDao()

    @Provides
    fun provideNoteDao(db: BharatDatabase): NoteDao = db.noteDao()

    @Provides
    fun provideAdBlockExceptionDao(db: BharatDatabase): AdBlockExceptionDao =
        db.adBlockExceptionDao()

    @Provides
    @Singleton
    fun providePreferencesManager(@ApplicationContext context: Context): PreferencesManager {
        return PreferencesManager(context)
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient = OkHttpClient()

    @Provides
    @Singleton
    fun provideUpdateChecker(
        preferencesManager: PreferencesManager,
        okHttpClient: OkHttpClient
    ): UpdateChecker = UpdateChecker.getInstance(preferencesManager, okHttpClient)
}
