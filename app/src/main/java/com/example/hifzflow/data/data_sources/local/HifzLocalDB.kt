package com.example.hifzflow.data.data_sources.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.hifzflow.data.data_sources.local.dao.QuranDao
import com.example.hifzflow.data.data_sources.local.entities.AyahEntity
import com.example.hifzflow.data.data_sources.local.entities.MistakeEntity
import com.example.hifzflow.data.data_sources.local.entities.SurahEntity

@Database(
    entities = [SurahEntity::class, AyahEntity::class, MistakeEntity::class],
    version = 1,
    exportSchema = false
)
abstract class HifzLocalDB : RoomDatabase() {
    abstract fun quranDao(): QuranDao
}