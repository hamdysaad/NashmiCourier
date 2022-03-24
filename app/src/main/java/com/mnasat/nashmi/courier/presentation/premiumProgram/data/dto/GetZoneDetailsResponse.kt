package com.mnasat.nashmi.courier.presentation.premiumProgram.data.dto

import com.mnasat.nashmi.courier.data.remote.configrations.AppBaseResponse
import com.mnasat.nashmi.courier.presentation.premiumProgram.adapter.ItemSelection
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.models.GuaranteeShift
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.models.PremiumShift
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.models.ZoneDetail


class GetZoneDetailsResponse(
    val response: List<ZoneDetail>
) : AppBaseResponse()



