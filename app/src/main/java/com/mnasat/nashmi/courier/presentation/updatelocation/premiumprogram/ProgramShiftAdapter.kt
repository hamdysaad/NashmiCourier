package com.mnasat.nashmi.courier.presentation.updatelocation.premiumprogram

import androidx.lifecycle.asFlow
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.models.Polygon
import com.mnasat.nashmi.courier.presentation.premiumProgram.single.RunningShiftSingle
import com.shgardi.basecore.data.StackHolderFeature
import com.shgardi.courier.talqa.domain.StackHolderUseCase
import com.shgardi.courier.talqa.domain.TalqaRunningShiftHandler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.withContext
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProgramShiftAdapter @Inject constructor(
    private val stackHolderUseCase: StackHolderUseCase,
    private val runningShiftSingle: RunningShiftSingle,
    private val talqaRunningShiftHandler: TalqaRunningShiftHandler,
    private val outOfZoneNotificationHandler: OutOfZoneNotificationHandler
) {

    init {
        Timber.i("OutOfZoneNotificationHandler, init from ProgramShiftAdapter")
    }

    var programShiftValue: ProgramShift = ProgramShift.noShift()

    val programShift = runningShiftSingle.runningShiftLD.asFlow().onStart {
        emit(null)
    }.combine(
        talqaRunningShiftHandler.talqaRunningShiftState
    ) { madmon, talqa ->
        when {
            madmon != null -> {
                ProgramShift.fromMadmon(madmon, runningShiftSingle.polygonLD.value)
            }

            talqa?.response != null -> {
                ProgramShift.fromTalqa(
                    talqa.response!!,
                    Polygon.createForTalqa(talqa.response!!.polygonReversed)
                )
            }

            else -> {
                ProgramShift.noShift()
            }
        }
    }.onEach {
        programShiftValue = it
    }

    fun updateInZone(inBoundingGeofencing: Boolean?) {
        talqaRunningShiftHandler.updateIsInZone(inBoundingGeofencing == true)
        //TODO Madmon should observe in zone from this function

        if (inBoundingGeofencing == false)
            outOfZoneNotificationHandler.push()
        else if (inBoundingGeofencing == true)
            outOfZoneNotificationHandler.resetPushed()
    }

    suspend fun init() {
        withContext(Dispatchers.IO) {
            stackHolderUseCase.invoke()
            if (stackHolderUseCase.getStackHolder() == StackHolderFeature.TALQA) {
                talqaRunningShiftHandler.loadTalqaRunningShift()
            } else {
                runningShiftSingle.loadActiveShifts()
            }
            outOfZoneNotificationHandler.resetPushed()
        }
    }

}