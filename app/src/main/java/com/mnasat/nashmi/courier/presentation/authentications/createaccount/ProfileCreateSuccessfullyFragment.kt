package com.mnasat.nashmi.courier.presentation.authentications.createaccount

import android.content.Context
import android.os.Bundle
import base.shgardi.basestructure.base.BaseFragment
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.FragmentProfileCompletedSuccessfullyBinding
import com.mnasat.nashmi.courier.presentation.completeprofile.AuthNavigationListener

class ProfileCreateSuccessfullyFragment :
    BaseFragment<FragmentProfileCompletedSuccessfullyBinding>() {
    private var mListener: AuthNavigationListener? = null

    override val layoutRes: Int
        get() = R.layout.fragment_profile_completed_successfully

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