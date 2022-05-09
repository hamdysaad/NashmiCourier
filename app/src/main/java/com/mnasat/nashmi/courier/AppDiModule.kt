package com.mnasat.nashmi.courier

import android.content.Context
import base.shgardi.basestructure.App
import com.mnasat.nashmi.courier.base.NashmiApplication
import com.mnasat.nashmi.courier.base.signalr.CourierSignalRService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
object AppDiModule {

    @Provides
    fun provideNashmiApp(@ApplicationContext app: Context) : NashmiApplication= app as NashmiApplication
}