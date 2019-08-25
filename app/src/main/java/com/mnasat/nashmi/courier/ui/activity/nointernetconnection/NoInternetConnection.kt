package com.mnasat.nashmi.courier.ui.activity.nointernetconnection

import android.os.Bundle
import android.os.Handler
import android.util.Log
import android.view.View
import android.widget.Toast
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.ui.activity.base.BaseActivity
import com.mnasat.nashmi.courier.utilis.NetworkingUtils
import com.mnasat.nashmi.courier.utilis.doToast
import kotlinx.android.synthetic.main.activity_no_internet_connection.*

class NoInternetConnection : BaseActivity() ,View.OnClickListener{

    val TAG = NoInternetConnection::class.java.simpleName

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

    override fun onBackPressed() {
//        super.onBackPressed()
        Log.d(TAG,"onBackPressed")
    }
}
