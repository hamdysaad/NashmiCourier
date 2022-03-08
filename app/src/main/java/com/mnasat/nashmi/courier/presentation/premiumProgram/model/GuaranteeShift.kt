package com.mnasat.nashmi.courier.presentation.premiumProgram.model

import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.data.remote.configrations.AppBaseResponse


class GetGuaranteeShiftResponse(
    val response: List<GuaranteeShift>
) : AppBaseResponse()

class GuaranteeShift {
    val timeFrom: String = ""
    val timeTo: String = ""
    val price: Double = 0.0
}

