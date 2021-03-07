package com.mnasat.nashmi.courier.ui.fragment.personalprofile

import android.os.Bundle
import base.shgardi.basestructure.base.BaseFragment
import base.shgardi.basestructure.base.authentication.ProfilePref
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.FragmentNewCardsBinding
import com.mnasat.nashmi.courier.utilis.ImageHandlerSelection
import com.mnasat.nashmi.courier.utilis.setImage
import org.koin.android.ext.android.inject

class NewCardsFragment : BaseFragment<FragmentNewCardsBinding>(){
    private var imageHandlerSelection: ImageHandlerSelection? = null
    private var type: Int = 0

    val profilePref by inject<ProfilePref>()
    override fun initUI(savedInstanceState: Bundle?) {
        setImage(profilePref.NationalIdImageUrl, binding.ivIdCard, requireContext())
        //todo login add here driver licence and photo with id
        //setImage(profilePref.CommercialRegisteration, binding.ib, requireContext())
        setImage(profilePref.NationalIdImageUrl, binding.ivPhotoWithId, requireContext())


//        binding.layoutChangePicture.setOnClickListener {
//            type = 1
//            imageHandlerSelection?.openPickupImageDialog()
//        }

    }



    override val layoutRes: Int
        get() = R.layout.fragment_new_cards

}