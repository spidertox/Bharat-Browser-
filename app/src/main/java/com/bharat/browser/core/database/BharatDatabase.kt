package com.bharat.browser.core.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.bharat.browser.core.common.Constants
import com.bharat.browser.core.database.dao.AdBlockExceptionDao
import com.bharat.browser.core.database.dao.BookmarkDao
import com.bharat.browser.core.database.dao.DownloadDao
import com.bharat.browser.core.database.dao.HistoryDao
import com.bharat.browser.core.database.dao.NoteDao
import com.bharat.browser.core.database.dao.TabDao
import com.bharat.browser.core.database.entity.AdBlockExceptionEntity
import com.bharat.browser.core.database.entity.BookmarkEntity
import com.bharat.browser.core.database.entity.DownloadEntity
import com.bharat.browser.core.database.entity.DownloadStatus
import com.bharat.browser.core.database.entity.HistoryEntity
import com.bharat.browser.core.database.entity.NoteEntity
import com.bharat.browser.core.database.entity.TabEntity

@Database(
    entities = [
        BookmarkEntity::class,
        HistoryEntity::class,
        TabEntity::class,
        DownloadEntity::class,
        NoteEntity::class,
        AdBlockExceptionEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(BharatDatabase.Converters::class)
abstract class BharatDatabase : RoomDatabase() {

    abstract fun bookmarkDao(): BookmarkDao
    abstract fun historyDao(): HistoryDao
    abstract fun tabDao(): TabDao
    abstract fun downloadDao(): DownloadDao
    abstract fun noteDao(): NoteDao
    abstract fun adBlockExceptionDao(): AdBlockExceptionDao

    class Converters {
        @TypeConverter
        fun fromDownloadStatus(status: DownloadStatus): String = status.name

        @TypeConverter
        fun toDownloadStatus(value: String): DownloadStatus =
            runCatching { DownloadStatus.valueOf(value) }.getOrDefault(DownloadStatus.PENDING)
    }

    companion object {
        @Volatile
        private var instance: BharatDatabase? = null

        fun getInstance(context: Context): BharatDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    BharatDatabase::class.java,
                    Constants.DATABASE_NAME
                ).build().also { db ->
                    instance = db
                }
            }
        }
    }
}
