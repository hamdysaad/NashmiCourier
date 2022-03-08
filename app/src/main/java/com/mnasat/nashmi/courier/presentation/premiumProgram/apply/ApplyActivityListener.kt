package com.mnasat.nashmi.courier.presentation.premiumProgram.apply

import com.mnasat.nashmi.courier.presentation.premiumProgram.model.BaseRegion
import com.mnasat.nashmi.courier.presentation.premiumProgram.model.Government

interface ApplyActivityListener {

    fun onClickGovernment()

    fun onClickCities()

    fun onClickZones()

    fun onGovernmentSelected(government: BaseRegion)

    fun onCitySelected(city: BaseRegion)

    fun onZoneSelected(zone: BaseRegion)
}