package com.mnasat.nashmi.courier

import android.content.Context
import com.mnasat.nashmi.courier.base.NashmiApplication
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppDiModule {

    @Provides
    @Singleton
    fun provideNashmiApp(@ApplicationContext app: Context): NashmiApplication =
        app as NashmiApplication
}