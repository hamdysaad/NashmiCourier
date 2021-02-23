package com.mnasat.nashmi.courier.newest_login.fragments

import android.content.Context
import android.os.Bundle
import base.shgardi.basestructure.base.BaseFragment
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.FragmentDrivingLiscenceBinding
import com.mnasat.nashmi.courier.databinding.FragmentIDCardBinding
import com.mnasat.nashmi.courier.databinding.FragmentPhotoWithIdBinding
import com.mnasat.nashmi.courier.newest_login.AuthNavigationListener

class PhotoWithIDFragment : BaseFragment<FragmentPhotoWithIdBinding>() {
    override val layoutRes: Int
        get() = R.layout.fragment_i_d_card
    private var mListener: AuthNavigationListener? = null

    override fun initUI(savedInstanceState: Bundle?) {
        binding.btnNextFrag.setOnClickListener {
            if (!validate())
                return@setOnClickListener

            mListener?.onNavigate()
        }

        binding.btnBackFrag.setOnClickListener {
            mListener?.onBack()
        }
    }

    override fun onAttach(context: Context) {
        super.onAttach(context)
        if (context is AuthNavigationListener) {
            mListener = context
        }
    }

    private fun validate(): Boolean {
        return false
    }

}