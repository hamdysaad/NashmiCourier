package com.mnasat.nashmi.courier.presentation.nointernetconnection

import android.content.IntentFilter
import android.net.ConnectivityManager
import android.os.Bundle
import android.os.Handler
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.lifecycle.Observer
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.clean.domain.useCases.base.socket.recievers.ConnectivityReceiver
import com.mnasat.nashmi.courier.databinding.ActivityCourierNoInternetConnectionBinding
import com.mnasat.nashmi.courier.presentation.utiles.ConnectivityLiveData
import com.mnasat.nashmi.courier.presentation.utiles.NetworkingUtils
import com.mnasat.nashmi.courier.presentation.utiles.doToast
import com.shgardi.basecore.presentation.bases.BaseActivity
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class NoInternetConnection : BaseActivity<ActivityCourierNoInternetConnectionBinding>(),
    View.OnClickListener {

    val TAG = NoInternetConnection::class.java.simpleName
    private lateinit var connectivityReceiver: ConnectivityReceiver

    override val layoutRes: Int
        get() = R.layout.activity_courier_no_internet_connection

    override fun initUI(savedInstanceState: Bundle?) {
        binding.btnRetry.setOnClickListener(this)
        checkInternetConnection()
    }


    private fun checkInternetConnection() {
        ConnectivityLiveData(this).observe(this) {
            if (it.isConnected) finish()
        }
    }

    override fun onClick(v: View?) {
        when (v) {
            binding.btnRetry -> {
                if (NetworkingUtils.isNetworkConnected) {
                    doToast(this, getString(R.string.internet_connected))
                    Handler().postDelayed({
                        finish()
                    }, 1000)
                } else {
                    Toast.makeText(
                        this, getString(R.string.no_internet_connection), Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }


    private fun registerBroadcastReceiver() {
        connectivityReceiver = ConnectivityReceiver()
        val filter = IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION)
        LocalBroadcastManager.getInstance(this)
            .registerReceiver(connectivityReceiver, filter)
        connectivityReceiver.isConnect.observe(this, Observer { isConnect ->

            if (!isConnect!!) {
                finish()
            }
        })
    }


    override fun onBackPressed() {
        Log.d(TAG, "onBackPressed")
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
