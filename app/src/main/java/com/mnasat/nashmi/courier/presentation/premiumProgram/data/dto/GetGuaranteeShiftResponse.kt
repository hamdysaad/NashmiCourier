package com.mnasat.nashmi.courier.presentation.premiumProgram.data.dto

import com.mnasat.nashmi.courier.presentation.premiumProgram.data.models.GuaranteeShift
import com.shgardi.network.AppBaseResponse


class GetGuaranteeShiftResponse(
    val response: List<GuaranteeShift>
) : AppBaseResponse()



