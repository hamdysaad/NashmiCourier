package com.mnasat.nashmi.courier.presentation.premiumProgram.interfaces

import com.mnasat.nashmi.courier.presentation.premiumProgram.data.models.City
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.models.Government
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.models.Zone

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