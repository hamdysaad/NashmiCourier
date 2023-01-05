package com.mnasat.nashmi.courier.presentation.settings

import com.shgardi.basecore.presentation.bases.BaseEvent


sealed class SettingsEvent : BaseEvent() {

    object RestartTheApp : SettingsEvent()

}