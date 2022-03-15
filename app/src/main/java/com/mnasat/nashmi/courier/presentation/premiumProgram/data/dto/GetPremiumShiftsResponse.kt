package com.mnasat.nashmi.courier.presentation.premiumProgram.data.dto

import com.mnasat.nashmi.courier.data.remote.configrations.AppBaseResponse
import com.mnasat.nashmi.courier.presentation.premiumProgram.adapter.ItemSelection
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.models.GuaranteeShift
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.models.PremiumShift


class GetPremiumShiftsResponse(
    val response: List<PremiumShift>?
) : AppBaseResponse()



