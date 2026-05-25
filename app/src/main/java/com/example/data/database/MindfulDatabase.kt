package com.example.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.entity.ChatMessageEntity
import com.example.data.entity.ExerciseEntity
import com.example.data.entity.MoodEntity
import com.example.data.entity.ReflectionEntity

@Database(
    entities = [
        MoodEntity::class,
        ReflectionEntity::class,
        ExerciseEntity::class,
        ChatMessageEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class MindfulDatabase : RoomDatabase() {
    abstract fun moodDao(): MoodDao
    abstract fun reflectionDao(): ReflectionDao
    abstract fun exerciseDao(): ExerciseDao
    abstract fun chatDao(): ChatDao

    companion object {
        @Volatile
        private var INSTANCE: MindfulDatabase? = null

        fun getDatabase(context: Context): MindfulDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    MindfulDatabase::class.java,
                    "mindful_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
