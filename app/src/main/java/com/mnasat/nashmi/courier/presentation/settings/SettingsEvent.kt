package com.mnasat.nashmi.courier.presentation.settings

import base.shgardi.basestructure.presentation.BaseEvent

sealed class SettingsEvent : BaseEvent() {

    object RestartTheApp : SettingsEvent()

}