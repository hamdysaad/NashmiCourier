package com.mnasat.nashmi.courier.newest_login.fragments

import android.content.Context
import android.os.Bundle
import base.shgardi.basestructure.base.BaseFragment
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.FragmentPhotoWithIdBinding
import com.mnasat.nashmi.courier.newest_login.AuthNavigationListener


class PhotoWithIdFragment : BaseFragment<FragmentPhotoWithIdBinding>() {
    private var mListener: AuthNavigationListener? = null


    override val layoutRes: Int
        get() = R.layout.fragment_photo_with_id

    override fun initUI(savedInstanceState: Bundle?) {
        binding.btnNextFrag.setOnClickListener {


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

}