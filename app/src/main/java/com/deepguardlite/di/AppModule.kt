package com.deepguardlite.di

import android.content.Context
import androidx.room.Room
import com.deepguardlite.data.db.DeepGuardDatabase
import com.deepguardlite.data.db.ForensicReportDao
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
    fun provideDatabase(@ApplicationContext context: Context): DeepGuardDatabase {
        return Room.databaseBuilder(
            context,
            DeepGuardDatabase::class.java,
            "deepguard_database"
        ).build()
    }
    
    @Provides
    @Singleton
    fun provideForensicReportDao(database: DeepGuardDatabase): ForensicReportDao {
        return database.forensicReportDao()
    }
}
