package com.mnasat.nashmi.courier.presentation.premiumProgram.apply

import com.mnasat.nashmi.courier.presentation.premiumProgram.model.*

interface ApplyActivityListener {

    fun onClickGovernment()
    fun onClickCities()
    fun onClickZones()
    fun onClickFrom()
    fun onClickTo()

    fun onGovernmentSelected(government: Government)
    fun onCitySelected(city: City)
    fun onZoneSelected(zone: Zone)
    fun onFromSelected(shiftStr: String)
    fun onToSelected(shiftStr: String)

    fun onApply()


}