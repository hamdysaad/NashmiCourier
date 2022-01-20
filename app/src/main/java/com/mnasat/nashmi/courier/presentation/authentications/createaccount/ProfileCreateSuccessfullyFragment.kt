package com.mnasat.nashmi.courier.presentation.authentications.createaccount

import android.content.Context
import android.os.Bundle
import base.shgardi.basestructure.base.BaseFragment
import base.shgardi.basestructure.base.authentication.ProfilePref
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.FragmentProfileCompletedSuccessfullyBinding
import com.mnasat.nashmi.courier.presentation.MainActivity
import com.mnasat.nashmi.courier.presentation.authentications.CourierCreatePasswordActivity
import com.mnasat.nashmi.courier.presentation.completeprofile.AuthNavigationListener
import com.mnasat.nashmi.courier.presentation.completeprofile.NewestCourierCompleteProfileActivity
import com.mnasat.nashmi.courier.presentation.utiles.ClickUtills
import org.koin.android.ext.android.inject

class ProfileCreateSuccessfullyFragment :
    BaseFragment<FragmentProfileCompletedSuccessfullyBinding>() {
    private var mListener: AuthNavigationListener? = null


    val step = 3

    val profilePref by inject<ProfilePref>()

    override val layoutRes: Int
        get() = R.layout.fragment_profile_completed_successfully

    override fun initUI(savedInstanceState: Bundle?) {

        binding.btnNextFrag.setOnClickListener {
            ClickUtills.canClick {
                mListener?.submit()
            }

        }

        binding.btnBackFrag.setOnClickListener {

            ClickUtills.canClick { activity?.onBackPressed() }

        }

    }


    private fun finishActivityAndPreventBack() {

        val activity = activity
        if(activity is NewestCourierCompleteProfileActivity)
            activity.finishActivityAndPreventBack()
    }


    override fun onAttach(context: Context) {
        super.onAttach(context)
        if (context is AuthNavigationListener) {
            mListener = context
            mListener?.setStep(step)
        }
    }


}