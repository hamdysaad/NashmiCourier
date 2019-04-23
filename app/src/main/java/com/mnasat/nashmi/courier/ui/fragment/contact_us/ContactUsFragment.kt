package com.mnasat.nashmi.courier.ui.fragment.contact_us

import android.os.Bundle
import android.support.v4.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.navigation.Navigation
import com.mnasat.nashmi.courier.R
import com.firebase.ui.auth.AuthUI.getApplicationContext
import com.freshchat.consumer.sdk.Freshchat
import com.freshchat.consumer.sdk.FreshchatConfig
import com.jakewharton.rxbinding.view.RxView
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity
import kotlinx.android.synthetic.main.fragment_settings.*
import rx.Subscription


class ContactUsFragment : Fragment() {
    lateinit var tvSubscription: Subscription

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_contact_us, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)





    }

    override fun onResume() {
        super.onResume()
        (activity as MainActivity).setMarginBetweenToolbarAndFrag()
    }

    override fun onDestroy() {
        super.onDestroy()
        tvSubscription.unsubscribe()
    }


    companion object {

        @JvmStatic
        fun newInstance(param1: String, param2: String) =
                ContactUsFragment().apply {
                    arguments = Bundle().apply {

                    }
                }
    }
}
