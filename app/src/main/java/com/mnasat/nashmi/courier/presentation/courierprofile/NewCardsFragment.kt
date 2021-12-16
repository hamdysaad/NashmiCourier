package com.mnasat.nashmi.courier.presentation.courierprofile

import android.animation.ObjectAnimator
import android.graphics.Path
import android.os.Bundle
import android.view.View
import android.view.animation.AccelerateInterpolator
import android.view.animation.PathInterpolator
import base.shgardi.basestructure.base.BaseFragment
import base.shgardi.basestructure.base.authentication.ProfilePref
import base.shgardi.basestructure.utils.openPickupImageDialog
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.FragmentNewCardsBinding
import com.mnasat.nashmi.courier.presentation.MainActivity
import com.mnasat.nashmi.courier.presentation.utiles.setImage
import org.koin.android.ext.android.inject

class NewCardsFragment : BaseFragment<FragmentNewCardsBinding>() {

    val profilePref by inject<ProfilePref>()
    override fun initUI(savedInstanceState: Bundle?) {

        setImage(profilePref.getUserInfo().nationalIdImageUrl, binding.ivIdCard, requireContext())

        setImage(profilePref.getUserInfo().licenseNumberPicture, binding.ivDriverLiscence, requireContext())

        setImage(profilePref.getUserInfo().natilonalityWithProfileImage, binding.ivPhotoWithId, requireContext())

        setImage(profilePref.getUserInfo().vehicleRegistrationImageURL, binding.ivVehicleRegisteration, requireContext())


        binding.ivEditIDCard.setOnClickListener {
            binding.IDUpdateGroup.visibility = View.VISIBLE
            binding.ivEditIDCard.visibility = View.GONE
        }

        binding.ivEditedIdCard.setOnClickListener {

        }

    }

    override val layoutRes: Int
        get() = R.layout.fragment_new_cards

    override fun onResume() {
        super.onResume()
        (activity as MainActivity).setToolbarTitle(getString(R.string.documents_info))
        (activity as MainActivity).showOrHideToolbarButtonsButton(false)


    }
}