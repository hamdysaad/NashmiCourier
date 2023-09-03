package com.mnasat.nashmi.courier.presentation.updatelocation.premiumprogram

import com.mnasat.nashmi.courier.presentation.premiumProgram.data.dto.RunningShift
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.models.Polygon
import com.shgardi.courier.talqa.data.models.TalqaRunningShiftResponse

data class ProgramShift(
    val hasShift: Boolean = false,
    val zoneId: Long? = null,
    val polygon: Polygon? = null
){

    companion object{
        fun fromMadmon(madmon: RunningShift, polygon: Polygon?): ProgramShift {
            return ProgramShift(hasShift = true, zoneId = madmon.zoneId?.toLong(), polygon = polygon)
        }

        fun fromTalqa(talqa: TalqaRunningShiftResponse.Shift,polygon: Polygon?): ProgramShift {
            return ProgramShift(hasShift = true, zoneId = talqa.zoneId, polygon = polygon)
        }

        fun noShift(): ProgramShift {
            return ProgramShift()
        }
    }

}
