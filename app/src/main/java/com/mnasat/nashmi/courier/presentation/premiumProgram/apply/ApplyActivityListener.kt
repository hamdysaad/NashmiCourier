package com.mnasat.nashmi.courier.presentation.premiumProgram.apply

import com.mnasat.nashmi.courier.presentation.premiumProgram.model.BaseRegion
import com.mnasat.nashmi.courier.presentation.premiumProgram.model.City
import com.mnasat.nashmi.courier.presentation.premiumProgram.model.Government
import com.mnasat.nashmi.courier.presentation.premiumProgram.model.Zone

interface ApplyActivityListener {

    fun onClickGovernment()

    fun onClickCities()

    fun onClickZones()

    fun onGovernmentSelected(government: Government)

    fun onCitySelected(city: City)

    fun onZoneSelected(zone: Zone)
}