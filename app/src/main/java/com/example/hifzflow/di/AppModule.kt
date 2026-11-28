package com.example.hifzflow.di

import android.content.Context
import androidx.room.Room
import com.example.hifzflow.common.Constants
import com.example.hifzflow.data.data_sources.local.HifzLocalDB
import com.example.hifzflow.data.data_sources.local.dao.QuranDao
import com.example.hifzflow.data.data_sources.remote.FirestoreSource
import com.example.hifzflow.data.data_sources.remote.GeminiApi
import com.example.hifzflow.data.data_sources.remote.QuranApi
import com.example.hifzflow.data.repositories.QuranRepository
import com.example.hifzflow.data.repositories.QuranRepositoryImpl
import com.example.hifzflow.domain.use_cases.NormalizeArabicUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideHifzDatabase(@ApplicationContext context: Context): HifzLocalDB {
        return Room.databaseBuilder(
            context,
            HifzLocalDB::class.java,
            "hifz_flow_db"
        ).build()
    }

    @Provides
    @Singleton
    fun provideQuranDao(db: HifzLocalDB): QuranDao = db.quranDao()

    @Provides
    @Singleton
    fun provideQuranApi(): QuranApi {
        val client = OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .build()

        return Retrofit.Builder()
            .baseUrl(Constants.BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(QuranApi::class.java)
    }

    @Provides
    @Singleton
    fun provideGeminiApi(): GeminiApi {
        val client = OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .build()

        return Retrofit.Builder()
            .baseUrl("https://generativelanguage.googleapis.com/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(GeminiApi::class.java)
    }

    @Provides
    @Singleton
    fun provideQuranRepository(
        api: QuranApi,
        dao: QuranDao,
        normalizeArabic: NormalizeArabicUseCase,
        remote: FirestoreSource
    ): QuranRepository {
        return QuranRepositoryImpl(api, dao, normalizeArabic, remote)
    }
}