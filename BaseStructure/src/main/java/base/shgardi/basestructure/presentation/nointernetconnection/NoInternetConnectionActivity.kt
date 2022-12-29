package base.shgardi.basestructure.presentation.nointernetconnection

import android.content.IntentFilter
import android.net.ConnectivityManager
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import base.shgardi.basestructure.app_base.AppBaseActivity
import base.shgardi.basestructure.R
import base.shgardi.basestructure.base.recievers.ConnectivityReceiver
import base.shgardi.basestructure.base.utiles.networkconnection.NetworkingUtils
import base.shgardi.basestructure.databinding.ActivityNoInternetConnectionBinding
import base.shgardi.basestructure.utils.doToast
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class NoInternetConnectionActivity : AppBaseActivity<ActivityNoInternetConnectionBinding>() ,View.OnClickListener{

    val TAG = NoInternetConnectionActivity::class.java.simpleName
    private lateinit var connectivityReceiver: ConnectivityReceiver

    override val layoutRes: Int
        get() = R.layout.activity_no_internet_connection

    override fun initUI(savedInstanceState: Bundle?) {
        binding?.btnRetry?.setOnClickListener(this)
    }

    override fun onClick(v: View?) {
        if (NetworkingUtils.isNetworkConnected){
            doToast(this,getString(R.string.internet_connected))
            finish()
        }else{
            Toast.makeText(this,getString(R.string.no_internet_connection),Toast.LENGTH_SHORT).show()
        }
    }


    private fun registerBroadcastReceiver() {
        connectivityReceiver = ConnectivityReceiver()
        val filter = IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION)
        registerReceiver(connectivityReceiver, filter)
//        connectivityReceiver.isConnect.observe(this, Observer { isConnect ->
//
//            if (!isConnect!!) {
//                    finish()
//            }
//        })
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
}
