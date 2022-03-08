package com.mnasat.nashmi.courier.presentation.premiumProgram.apply

import com.mnasat.nashmi.courier.presentation.premiumProgram.model.*

interface ApplyActivityListener {

    fun onClickGovernment()

    fun onClickCities()

    fun onClickZones()

    fun onGovernmentSelected(government: Government)

    fun onCitySelected(city: City)

    fun onZoneSelected(zone: Zone)

    fun onClickFrom()

    fun onClickTo()

    fun onFromSelected(shift: GuaranteeShift)

    fun onToSelected(shift: GuaranteeShift)
}