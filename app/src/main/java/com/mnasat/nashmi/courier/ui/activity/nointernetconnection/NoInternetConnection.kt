package com.mnasat.nashmi.courier.ui.activity.nointernetconnection

import android.content.Intent
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.os.Bundle
import android.os.Handler
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.lifecycle.Observer
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.recievers.ConnectivityReceiver
import com.mnasat.nashmi.courier.ui.activity.base.BaseActivity
import com.mnasat.nashmi.courier.utilis.NetworkingUtils
import com.mnasat.nashmi.courier.utilis.doToast
import kotlinx.android.synthetic.main.activity_no_internet_connection.*

class NoInternetConnection : BaseActivity() ,View.OnClickListener{

    val TAG = NoInternetConnection::class.java.simpleName
    private lateinit var connectivityReceiver: ConnectivityReceiver


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_no_internet_connection)
        btnRetry.setOnClickListener(this)
    }


    override fun onClick(v: View?) {
        when(v){
            btnRetry ->{
                if (NetworkingUtils.isNetworkConnected){
                    doToast(this,getString(R.string.internet_connected))
                    Handler().postDelayed({
                        finish()
                    },1000)
                }else{
                    Toast.makeText(this,getString(R.string.no_internet_connection),Toast.LENGTH_SHORT).show()
                }
            }
        }
    }


    private fun registerBroadcastReceiver() {
        connectivityReceiver = ConnectivityReceiver()
        val filter = IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION)
        registerReceiver(connectivityReceiver, filter)
        connectivityReceiver.isConnect.observe(this, Observer { isConnect ->

            if (!isConnect!!) {
                Handler().postDelayed({
                    finish()
                },1000)
            }
        })
    }


    override fun onBackPressed() {
//        super.onBackPressed()
        Log.d(TAG,"onBackPressed")
    }

    override fun onResume() {
        super.onResume()
        registerBroadcastReceiver()
    }

    override fun onPause() {
        super.onPause()
        try {
            unregisterReceiver(connectivityReceiver)
        } catch (e: IllegalArgumentException) {
            e.printStackTrace()
        }
    }

    override fun onDestroy() {
        super.onDestroy()

    }
}
