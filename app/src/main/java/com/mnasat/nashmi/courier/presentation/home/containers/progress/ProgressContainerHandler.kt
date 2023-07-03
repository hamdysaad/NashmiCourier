package com.mnasat.nashmi.courier.presentation.home.containers.progress

import androidx.lifecycle.asFlow
import com.mnasat.nashmi.courier.domain.usecases.rewards.GetCourierRewardProgressUseCase
import com.mnasat.nashmi.courier.presentation.premiumProgram.single.RunningShiftSingle
import com.shgardi.network.Status
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProgressContainerHandler @Inject constructor(
    rewardProgressUseCase: GetCourierRewardProgressUseCase,
    runningShiftSingle: RunningShiftSingle
) {

    val progressTypes = combine(
        runningShiftSingle.runningShiftLD.asFlow(),
        rewardProgressUseCase.rewardProgressFlowState
    ) { runningShift, rewardResult ->
        val list = mutableListOf<ProgressTypeEnum>()
        if (runningShift != null)
            list.add(ProgressTypeEnum.PREMIUM)
        if (rewardResult.status == Status.SUCCESS && rewardResult.data != null)
            list.add(ProgressTypeEnum.REWARD)
        ProgressContainerLogger.i("progressTypes updates: $list")
        list
    }

    val progressContainerVisibility = progressTypes.distinctUntilChanged().map {
        it.isNotEmpty()
    }


}