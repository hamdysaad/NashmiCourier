package com.mnasat.nashmi.courier.presentation.updatelocation

import androidx.lifecycle.asFlow
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.models.Polygon
import com.mnasat.nashmi.courier.presentation.premiumProgram.single.RunningShiftSingle
import com.shgardi.basecore.data.StackHolderFeature
import com.shgardi.courier.talqa.domain.StackHolderUseCase
import com.shgardi.courier.talqa.domain.TalqaRunningShiftHandler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProgramShiftAdapter @Inject constructor(
    private val stackHolderUseCase: StackHolderUseCase,
    private val runningShiftSingle: RunningShiftSingle,
    private val talqaRunningShiftHandler: TalqaRunningShiftHandler
) {

    var polygon: Polygon? = null

    val programShift = runningShiftSingle.runningShiftLD.asFlow().onStart {
        emit(null)
    }.combine(
        talqaRunningShiftHandler.talqaRunningShiftState
    ) { madmon, talqa ->
        when {
            madmon != null -> {
                polygon = runningShiftSingle.polygonLD.value
                ProgramShift.fromMadmon(madmon, polygon)
            }

            talqa?.response != null -> {
                polygon = Polygon.createForTalqa(talqa.response!!.polygonReversed)
                ProgramShift.fromTalqa(
                    talqa.response!!,
                    polygon
                )
            }

            else -> {
                polygon = null
                ProgramShift.noShift()
            }
        }
    }

    fun updateInZone(inBoundingGeofencing: Boolean) {
        talqaRunningShiftHandler.updateIsInZone(inBoundingGeofencing)
        //TODO Madmon should observe in zone from this function
    }

    suspend fun init() {
        withContext(Dispatchers.IO) {
            stackHolderUseCase.invoke()
            if (stackHolderUseCase.getStackHolder() == StackHolderFeature.TALQA) {
                talqaRunningShiftHandler.loadTalqaRunningShift()
            } else {
                runningShiftSingle.loadActiveShifts()
            }
        }
    }

}