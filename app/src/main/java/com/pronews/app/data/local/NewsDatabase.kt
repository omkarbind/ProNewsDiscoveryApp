package com.pronews.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.pronews.app.data.local.entity.ArticleEntity

/**
 * Room database for Pro-News Discovery App.
 * Increment [version] and provide a migration whenever the schema changes.
 */
@Database(
    entities = [ArticleEntity::class],
    version = 1,
    exportSchema = true
)
abstract class NewsDatabase : RoomDatabase() {
    abstract fun newsDao(): NewsDao

    companion object {
        const val DATABASE_NAME = "pro_news_db"
    }
}
