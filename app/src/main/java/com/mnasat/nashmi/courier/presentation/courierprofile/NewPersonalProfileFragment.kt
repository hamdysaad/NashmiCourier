package com.mnasat.nashmi.courier.presentation.courierprofile


import android.content.Intent
import android.os.Bundle
import androidx.lifecycle.Observer
import base.shgardi.basestructure.base.BaseFragment
import base.shgardi.basestructure.base.authentication.ProfilePref
import base.shgardi.basestructure.base.authentication.changePhone.ChangePhoneActivity
import base.shgardi.basestructure.data_layer.Status
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.FragmentPersonalProfileNewBinding
import com.mnasat.nashmi.courier.presentation.authentications.ChangePasswordActivity
import com.mnasat.nashmi.courier.presentation.MainActivity
import com.mnasat.nashmi.courier.presentation.utiles.setAppViewDirection
import com.mnasat.nashmi.courier.presentation.utiles.setImage
import org.koin.android.ext.android.inject
import org.koin.androidx.viewmodel.ext.android.viewModel


class NewPersonalProfileFragment : BaseFragment<FragmentPersonalProfileNewBinding>() {
    val profilePref by inject<ProfilePref>()

    val viewModel by viewModel<NewPersonalProfileViewModel>()

    override val layoutRes: Int
        get() = R.layout.fragment_personal_profile_new

    override fun initUI(savedInstanceState: Bundle?) {

        binding.root.layoutDirection = setAppViewDirection()

        binding.newPersonalProfileFragment = this@NewPersonalProfileFragment
        val user = profilePref.getUserInfo()
        binding.user = user

        binding.etFullName.text = user.name
        binding.etEmail.text = user.email
        binding.tvIdNumber.text = user.nationalId
        binding.tvLicenceNo.text = user.licenseNumber
        binding.tvGenderType.text = user.gender

        binding.tvPhoneNumberChange.text = user.phoneNumber

        binding.containerPhoneProfile.setOnClickListener {
            startActivity(Intent(requireActivity(), ChangePhoneActivity::class.java))
        }
        binding.containerPasswordProfile.setOnClickListener {
            startActivity(Intent(requireActivity(), ChangePasswordActivity::class.java))
        }
        /*binding.imageCloseScreen.setOnClickListener {
            requireActivity().onBackPressed()
        }*/

        viewModel.getDriverCityArea().observe(viewLifecycleOwner, Observer {
            hideDialogLoading()
            when (it.status) {
                Status.SUCCESS -> {
                    binding.tvAddress.text = "${getString(R.string.ksa)}, ${it.data?.driverAreaCity?.city}, ${it.data?.driverAreaCity?.area}"
                }
                Status.LOADING -> {
                    showDialogLoading()
                }
                else -> {
                }
            }
        })

        setImage(user.profilePictureUrl, binding.ivProfilePicture, requireContext())

        binding.cardImagesValid.setOnClickListener {
            MainActivity.instance?.navController?.navigate(R.id.newCardsFragment)
        }


    }

    override fun onResume() {
        super.onResume()
        (activity as MainActivity).setToolbarTitle(getString(R.string.edit_profile))
        (activity as MainActivity).showOrHideToolbarButtonsButton(false)

    }

    fun goBack() {
        requireActivity().onBackPressed()
    }


}
