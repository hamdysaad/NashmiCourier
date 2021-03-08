package com.mnasat.nashmi.courier.ui.fragment.personalprofile

import android.os.Bundle
import base.shgardi.basestructure.base.BaseFragment
import base.shgardi.basestructure.base.authentication.ProfilePref
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.FragmentNewCardsBinding
import com.mnasat.nashmi.courier.utilis.identityURL
import com.mnasat.nashmi.courier.utilis.setImage
import org.koin.android.ext.android.inject

class NewCardsFragment : BaseFragment<FragmentNewCardsBinding>() {

    val profilePref by inject<ProfilePref>()
    override fun initUI(savedInstanceState: Bundle?) {

        setImage(identityURL + profilePref.getUserInfo().nationalIdImageUrl, binding.ivIdCard, requireContext())

        setImage(profilePref.getUserInfo().licenseNumberPicture, binding.ivDriverLiscence, requireContext())

        setImage(profilePref.getUserInfo().natilonalityWithProfileImage, binding.ivPhotoWithId, requireContext())
    }

    override val layoutRes: Int
        get() = R.layout.fragment_new_cards

}