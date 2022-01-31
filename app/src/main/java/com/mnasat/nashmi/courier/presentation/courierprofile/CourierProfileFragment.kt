package com.mnasat.nashmi.courier.presentation.courierprofile


import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.lifecycle.Observer
import base.shgardi.basestructure.base.BaseFragment
import base.shgardi.basestructure.base.authentication.ProfilePref
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.image_url.imageIdentityURL
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.FragmentPersonalProfileNewBinding
import com.mnasat.nashmi.courier.presentation.MainActivity
import com.mnasat.nashmi.courier.presentation.authentications.ChangePasswordActivity
import com.mnasat.nashmi.courier.presentation.utiles.getAppLanguage
import com.mnasat.nashmi.courier.presentation.utiles.setAppViewDirection
import com.mnasat.nashmi.courier.presentation.utiles.setImage
import com.mnasat.nashmi.courier.sms_login.final_change_phone.FinalChangePhoneActivity
import org.koin.android.ext.android.inject
import org.koin.androidx.viewmodel.ext.android.viewModel


class CourierProfileFragment : BaseFragment<FragmentPersonalProfileNewBinding>() {
    val profilePref by inject<ProfilePref>()

    val viewModel by viewModel<ProfileViewModel>()

    override val layoutRes: Int
        get() = R.layout.fragment_personal_profile_new

    override fun initUI(savedInstanceState: Bundle?) {

        binding.root.layoutDirection = setAppViewDirection()

        binding.courierProfileFragment = this@CourierProfileFragment
        binding.profilePref = this@CourierProfileFragment.profilePref
        binding.lifecycleOwner = this@CourierProfileFragment.viewLifecycleOwner
        bindViews()

        binding.containerPhoneProfile.setOnClickListener {
            startActivity(Intent(requireActivity(), FinalChangePhoneActivity::class.java))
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
                    binding.tvAddress.text =
                        "${getString(R.string.ksa)}, ${it.data?.driverAreaCity?.city}, ${it.data?.driverAreaCity?.area}"
                }
                Status.LOADING -> {
                    showDialogLoading()
                }
                else -> {
                }
            }
        })


        binding.cardImagesValid.setOnClickListener {
            MainActivity.instance?.navController?.navigate(R.id.editDocumentsFragment)
        }


    }

    private fun bindViews() {
        val user = profilePref.getUserInfo()
        binding.user = user

        binding.etFullName.text = user.name
        binding.etEmail.text = user.email
        binding.tvIdNumber.text = user.nationalId
        binding.tvLicenceNo.text = user.licenseNumber
        binding.tvGenderType.text = user.gender?.let { getTranslatedGender(it) }
        setImage(imageIdentityURL + user.profilePictureUrl, binding.ivProfilePicture, requireContext())

        binding.tvPhoneNumberChange.text = user.phoneNumber
    }

    val startForResult =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            if (it.resultCode == Activity.RESULT_OK) {
                bindViews()
            }
        }

    private fun getTranslatedGender(gender: String): String {
        return if (getAppLanguage().contains("ar")) {
            if (gender.equals("male", true))
                "ذكر"
            else
                "أنثي"

        } else
            gender
    }

    override fun onResume() {
        super.onResume()
        (activity as MainActivity).setToolbarTitle(getString(R.string.edit_profile))
        (activity as MainActivity).setDelimiterLineVisibility(false)
      //  (activity as MainActivity).showOrHideToolbarButtonsButton(false)

    }

    override fun onDestroy() {
        super.onDestroy()
        (activity as MainActivity).setDelimiterLineVisibility(true)
    }

    fun goBack() {
        requireActivity().onBackPressed()
    }


}
