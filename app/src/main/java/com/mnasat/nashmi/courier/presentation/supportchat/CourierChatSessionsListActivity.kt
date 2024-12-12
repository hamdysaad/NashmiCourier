package com.mnasat.nashmi.courier.presentation.supportchat

import android.content.Context
import android.content.Intent
import android.location.Location
import com.mnasat.nashmi.courier.presentation.updatelocation.UpdateDriverLocationSingle
import dagger.hilt.android.AndroidEntryPoint
import shgardi.order.chat.group.domain.GetCityIdByLocationUseCase
import shgardi.order.chat.support.presentation.chat_support.sessions.ChatSessionsListActivity
import timber.log.Timber
import javax.inject.Inject

@AndroidEntryPoint
class CourierChatSessionsListActivity: ChatSessionsListActivity() {

    private var lastLocation: Location? = null

    @Inject
    lateinit var updateDriverLocationSingle  : UpdateDriverLocationSingle

    @Inject
    lateinit var getCityIdByLocationUseCase: GetCityIdByLocationUseCase

    override fun initCityIdByLocation() {
        updateDriverLocationSingle.lastLocationLD.observe(this){
            log("updateDriverLocationSingle.lastLocationLD.observe it:$it")
            val location = it.data ?: return@observe
            if(locationChanged(location)){
                lastLocation = location;
                getCityIdByLocationUseCase.init(location.latitude , location.longitude)
            }
       }
    }

    private fun locationChanged(location: Location): Boolean {
        val lastLocation = lastLocation ?: return  true
        val distance = location.distanceTo(lastLocation)
        log("locationChanged distance:$distance")
        return  distance > 1 * 1000;
    }

    private fun log(s: String) {
        Timber.e(s)
    }

    companion object {
        fun start(context: Context) {
            context.startActivity(Intent(context, CourierChatSessionsListActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
            })
        }
    }
}