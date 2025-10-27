package com.sstechsystem.baseproject.di

import android.content.Context
import com.sstechsystem.baseproject.BuildConfig
import com.sstechsystem.baseproject.util.SessionManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides
    @Singleton
    fun provideSessionManager(@ApplicationContext context: Context): SessionManager {
        return SessionManager(context)
    }

    @Provides
    @Named("baseURL")
    fun baseUrl(): String = BuildConfig.SERVER_URL
}