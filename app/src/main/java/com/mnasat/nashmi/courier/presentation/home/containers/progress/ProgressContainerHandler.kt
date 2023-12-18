package com.mnasat.nashmi.courier.presentation.home.containers.progress

import androidx.lifecycle.asFlow
import com.mnasat.nashmi.courier.domain.usecases.courierprofile.GetDriverStatusUseCase
import com.mnasat.nashmi.courier.domain.usecases.rewards.GetCourierRewardProgressUseCase
import com.mnasat.nashmi.courier.presentation.premiumProgram.single.RunningShiftSingle
import com.shgardi.basecore.data.StackHolderFeature
import com.shgardi.courier.talqa.domain.StackHolderUseCase
import com.shgardi.network.Status
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProgressContainerHandler @Inject constructor(
    private val rewardProgressUseCase: GetCourierRewardProgressUseCase,
    getDriverStatusUseCase: GetDriverStatusUseCase,
    runningShiftSingle: RunningShiftSingle,
    checkIsTalqaUseCase: StackHolderUseCase
) {

    fun init(){
        rewardProgressUseCase.init()
    }

    val progressTypes = combine(
        runningShiftSingle.runningShiftLD.asFlow(),
        rewardProgressUseCase.rewardProgressFlowState,
        checkIsTalqaUseCase.stackHolderObservable
    ) { runningShift, rewardResult, stackHolder ->

        val list = mutableListOf<ProgressTypeEnum>()

        if (stackHolder == StackHolderFeature.TALQA) return@combine list

        if (runningShift != null)
            list.add(ProgressTypeEnum.PREMIUM)
        if (rewardResult.status == Status.SUCCESS && rewardResult.data != null)
            list.add(ProgressTypeEnum.REWARD)
        ProgressContainerLogger.i("progressTypes updates: $list")
        list
    }

    val progressContainerVisibility = progressTypes.distinctUntilChanged()
        .combine(getDriverStatusUseCase.driverStatusState.filter { it.status == Status.SUCCESS }) { typesList, driverStatus ->
            typesList.isNotEmpty() && driverStatus.data?.isOn == true
        }

}