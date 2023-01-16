package com.mnasat.nashmi.courier.clean.domain.useCases.base.socket.recievers

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.BatteryManager
import android.util.Log
import androidx.lifecycle.MutableLiveData

class BatteryReceiver : BroadcastReceiver(){

    companion object{
        val percentage: MutableLiveData<Int> = MutableLiveData()


    }


    override fun onReceive(context: Context?, intent: Intent?) {
        val level = intent!!.getIntExtra(BatteryManager.EXTRA_LEVEL, 0)
        percentage.value = level
        Log.d("TestingBattery", level.toString())
        Log.d("TestingBattery", percentage.value.toString())
    }

}