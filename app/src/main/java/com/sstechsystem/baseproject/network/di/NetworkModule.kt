package com.sstechsystem.baseproject.network.di

import android.content.Context
import com.sstechsystem.baseproject.network.NetworkAPI
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideNetworkAPI(@Named("baseURL") baseUrl: String, @ApplicationContext context: Context): NetworkAPI {
        return NetworkAPI(baseUrl, context)
    }
}