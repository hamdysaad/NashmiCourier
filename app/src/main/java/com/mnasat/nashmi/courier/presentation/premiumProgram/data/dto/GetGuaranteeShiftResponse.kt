package com.mnasat.nashmi.courier.presentation.premiumProgram.data.dto

import com.mnasat.nashmi.courier.data.remote.configrations.AppBaseResponse
import com.mnasat.nashmi.courier.presentation.premiumProgram.adapter.ItemSelection
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.models.GuaranteeShift


class GetGuaranteeShiftResponse(
    val response: List<GuaranteeShift>
) : AppBaseResponse()



