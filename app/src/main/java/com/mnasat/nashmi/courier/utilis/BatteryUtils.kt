package com.mnasat.nashmi.courier.utilis

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Context.BATTERY_SERVICE
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Build
import android.util.Log
import android.widget.TextView
import com.mnasat.nashmi.courier.recievers.BatteryReceiver
import com.mnasat.nashmi.courier.ui.activity.base.NashmiApplication


class BatteryUtils {
    companion object {

        fun getBatteryPercentage(context: Context): Int {
            return if (Build.VERSION.SDK_INT >= 21) {
                val bm = context.getSystemService(BATTERY_SERVICE) as BatteryManager
                bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
            } else {
                val iFilter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
                val batteryStatus: Intent = context.registerReceiver(null, iFilter)!!
                val level = batteryStatus?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
                val scale = batteryStatus?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
                val batteryPct = level / scale.toDouble()
                (batteryPct * 100).toInt()
            }
        }

//        val mBatInfoReceiver: BroadcastReceiver = object : BroadcastReceiver() {
//            override fun onReceive(ctxt: Context, intent: Intent) {
//                val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, 0)
//                Log.d("TestingBattery", "battery "+level.toString())
//
//            }
//        }


        val mBatInfoReceiver: BroadcastReceiver = BatteryReceiver()
    }
}