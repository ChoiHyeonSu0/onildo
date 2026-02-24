package com.likelion.onildo.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [TilEntity::class, MonthlyReviewEntity::class],
    version = 2,
    exportSchema = false
)
abstract class TilDatabase : RoomDatabase() {
    abstract fun tilDao(): TilDao

    abstract fun reviewDao(): MonthlyReviewDao

}