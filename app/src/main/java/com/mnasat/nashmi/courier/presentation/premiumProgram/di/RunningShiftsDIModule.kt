package com.mnasat.nashmi.courier.presentation.premiumProgram.di

import com.mnasat.nashmi.courier.domain.usecases.orders.socket.DriverAcceptedOrderSocketListener
import com.mnasat.nashmi.courier.domain.usecases.orders.socket.ForceDriverAcceptedOrderSocketListener
import com.mnasat.nashmi.courier.presentation.premiumProgram.repo.PremiumProgramRepo
import com.mnasat.nashmi.courier.presentation.premiumProgram.single.RunningShiftDataSource
import com.mnasat.nashmi.courier.presentation.premiumProgram.single.RunningShiftSingle
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
object RunningShiftsDIModule {

    //Singleton but releasable
    private var runningShiftSingleInstance: RunningShiftSingle? = null


    @Provides
    fun providesRunningShift(
        preferenceData: RunningShiftDataSource,
        repo: PremiumProgramRepo,
        driverAcceptedOrderSocketListener: DriverAcceptedOrderSocketListener,
        forceDriverAcceptedOrderSocketListener: ForceDriverAcceptedOrderSocketListener,
    ): RunningShiftSingle {
        if (runningShiftSingleInstance == null)
            runningShiftSingleInstance = RunningShiftSingle(
                preferenceData,
                repo,
                driverAcceptedOrderSocketListener,
                forceDriverAcceptedOrderSocketListener
            )
        return runningShiftSingleInstance!!
    }

    fun release(){
        runningShiftSingleInstance = null
    }
}