package com.mnasat.nashmi.courier.ui.fragment.neworder

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.ui.activity.pickuplocation.PickUpLocationActivity
import com.mnasat.nashmi.courier.utilis.RC_PICKUP_LOCATION_ACTIVITY
import com.mnasat.nashmi.courier.utilis.RESULT_FULL_ADDRESS
import kotlinx.android.synthetic.main.fragment_new_order.*
import kotlinx.android.synthetic.main.fragment_new_order.view.*


class NewOrderFragment : androidx.fragment.app.Fragment() {

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        val rootView = inflater.inflate(R.layout.fragment_new_order, container, false)



        rootView.cl_pickup_frame.setOnClickListener {
            startActivityForResult(Intent(context, PickUpLocationActivity::class.java), RC_PICKUP_LOCATION_ACTIVITY)
        }


        return rootView
    }


    override fun onResume() {
        super.onResume()
        activity!!.title = activity!!.resources.getString(R.string.new_order_title)


    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == RC_PICKUP_LOCATION_ACTIVITY) {
            if (resultCode == Activity.RESULT_OK) {
                val fullAddress: String = data!!.getStringExtra(RESULT_FULL_ADDRESS)
                tv_new_order_full_address.text = fullAddress
            }
        }

    }

}

