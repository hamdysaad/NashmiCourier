package com.mnasat.nashmi.courier.ui.multiple.runningOrders

import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.ui.fragment.BaseFragment
import com.mnasat.nashmi.courier.ui.multiple.main.FragmentLifecycle


class RunningOrdersFragment : BaseFragment(), FragmentLifecycle {


    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_running_orders, container, false)
    }

    override fun onPauseFragment() {
        Log.e("ViewpagerTest", "RunningOrdersFragment paused")
    }

    override fun onResumeFragment() {
        Log.e("ViewpagerTest", "RunningOrdersFragment resumed")
    }


}
