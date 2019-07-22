package com.mnasat.nashmi.courier.service

import android.annotation.SuppressLint
import android.os.Bundle
import android.os.Handler
import android.support.v4.os.ResultReceiver

@SuppressLint("RestrictedApi")
class FetchAddressResultReceiver(handler: Handler) : ResultReceiver(handler) {

    private var mReceiver: Receiver? = null


    override fun onReceiveResult(resultCode: Int, resultData: Bundle?) {
        if (mReceiver != null) {
            mReceiver!!.onReceiveResult(resultCode, resultData!!)
        }
    }

    fun setReceiver(receiver: Receiver?) {
        mReceiver = receiver
    }

    interface Receiver {
        fun onReceiveResult(resultCode: Int, resultData: Bundle)
    }


}