package com.mnasat.nashmi.courier.presentation.premiumProgram.data.dto

import com.mnasat.nashmi.courier.presentation.premiumProgram.data.models.PremiumShift
import com.shgardi.network.AppBaseResponse


class GetPremiumShiftsResponse(
    val response: List<PremiumShift>?
) : AppBaseResponse()



