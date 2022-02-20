package com.mnasat.nashmi.courier.presentation.completeprofile

import android.content.Context
import android.os.Bundle
import android.util.Patterns
import android.view.View
import androidx.lifecycle.observe
import base.shgardi.basestructure.App
import base.shgardi.basestructure.app_base.GENDER_FEMALE
import base.shgardi.basestructure.app_base.GENDER_MALE
import base.shgardi.basestructure.NetworkConstants
import base.shgardi.basestructure.base.BaseFragment
import base.shgardi.basestructure.base.authentication.ProfilePref
import base.shgardi.basestructure.base.authentication.completeProfile.dialog.SelectGenderDialog
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.utils.ImageHandlerSelection
import base.shgardi.basestructure.utils.compressBitmap
import base.shgardi.basestructure.utils.doToast
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.FragmentCompleteProfileBinding
import com.mnasat.nashmi.courier.domain.models.requests.CourierCompleteProfileRequest
import com.mnasat.nashmi.courier.presentation.citiesandregions.FinalRegionsDialog
import com.mnasat.nashmi.courier.presentation.utiles.ClickUtills
import com.mnasat.nashmi.courier.presentation.utiles.setImage
import org.koin.android.ext.android.inject

class CompleteProfileFragment : BaseFragment<FragmentCompleteProfileBinding>() {

    private var mListener: AuthNavigationListener? = null
    var courierRequest: CourierCompleteProfileRequest? = CourierCompleteProfileRequest()

    //val model: CourierCompleteProfileViewModel by viewModel()
    private var imageHandlerSelection: ImageHandlerSelection? = null
    var gender: String? = null
    override val layoutRes: Int
        get() = R.layout.fragment_complete_profile

    val profilePref by inject<ProfilePref>()

    var selectedRegion: String? = null

    var selectedNationalId: String? = profilePref.getUserInfo().nationalId

    val step = 0
    private val app : App by inject()

    private fun getMyViewModel(): CourierCompleteProfileViewModel? {
        val activity = requireActivity()
        if (activity is NewestCourierCompleteProfileActivity)
            return activity.getCompleteProfileViewModel()

        return null
    }

    override fun initUI(savedInstanceState: Bundle?) {
        mListener?.setStep(step)

        getMyViewModel()?.request?.observe(viewLifecycleOwner) {
            courierRequest = it
            binding.completeProfileRequest = courierRequest
            gender = it?.gender
            binding.gender =
                if (gender == GENDER_FEMALE) requireContext().getString(R.string.female) else requireContext().getString(
                    R.string.male
                )
            binding.selectedRegion = selectedRegion

            selectedNationalId = courierRequest?.nationalId
                ?: ""
            setImage(
                if (courierRequest?.profileImage != null) {
                    if (courierRequest?.profileImage?.toString()
                            ?.contains("com.mnasat.nashmi.courier") == false
                    )
                        app.getBaseUrl() + courierRequest?.profileImage.toString()
                    else courierRequest?.profileImage.toString()

                } else profilePref.getUserInfo().profilePicturePath,
                binding.ivProfilePicture,
                requireContext()
            )

        }

        binding.completeProfileFragment = this
        binding.gender =
            if (gender == GENDER_FEMALE) requireContext().getString(R.string.female) else requireContext().getString(
                R.string.male
            )
        binding.completeProfileRequest = courierRequest
        binding.selectedRegion = selectedRegion

        selectedNationalId = courierRequest?.nationalId
            ?: ""



        setOnClickHandlers()

        imageHandlerSelection = ImageHandlerSelection(
            this,
            binding.ivProfilePicture,
            {
                courierRequest?.profileImage = compressBitmap(
                    requireContext(),
                    imageHandlerSelection?.getSelectedAttachmentModel()?.toBitmap()
                        ?: return@ImageHandlerSelection
                )
            })

    }

    private fun setOnClickHandlers() {
        binding.onWidgetClicked = View.OnClickListener {
            when (it.id) {
                R.id.layout_change_picture -> {
                    imageHandlerSelection?.openPickupImageDialog()
                }
            }
        }
    }

    private fun showNationalIdNotAvailableDialog(numberEncrypted: String?) {
        NationalIdAvailabilityDialog.showDialog(requireContext(), numberEncrypted) {
            if (requireActivity() is NewestCourierCompleteProfileActivity)
                (requireActivity() as? NewestCourierCompleteProfileActivity)?.navigateToLoginAndFinish()

        }
    }

    private fun validate(): Boolean {

        //check is fullname is empty
        if (binding.etFullName.text?.toString().isNullOrEmpty()) {
            binding.etFullName.error = getString(R.string.name_is_required)
            binding.etFullName.requestFocus()
            return false
        }
        //check is fullname is less than minimum
        if (binding.etFullName.text?.length ?: 0 < 10) {
            binding.etFullName.error = getString(R.string.enter_minimum_10_letters_)
            binding.etFullName.requestFocus()
            return false
        }
        if (binding.etFullName.text?.length ?: 0 > 50) {
            binding.etFullName.error = getString(R.string.maximum_50_letter)
            binding.etFullName.requestFocus()
            return false
        }
        if (binding.etFullName.text?.matches("[A-Za-z ]*".toRegex()) == false
            && binding.etFullName.text?.matches("[ ء-ي]*".toRegex()) == false
        ) {
            binding.etFullName.error = getString(R.string.only_letters_allowed)
            doToast(requireContext(), getString(R.string.only_letters_allowed))
            binding.etFullName.requestFocus()
            return false
        }

        // check email is entered but not valid
        if (binding.etEmail.text?.toString().isNullOrEmpty() || !Patterns.EMAIL_ADDRESS.matcher(
                binding.etEmail.text.toString()
            ).matches()
        ) {
            binding.etEmail.error = getString(R.string.enter_valid_mail)
            binding.etEmail.requestFocus()
            return false
        }

        if (binding.etIdNumber.text.isNullOrEmpty()) {
            binding.etIdNumber.error = getString(R.string.please_enter_valid_id)
            binding.etIdNumber.requestFocus()
            return false
        }
        if (binding.etIdNumber.text.length != 10) {
            binding.etIdNumber.error = getString(R.string.national_id_10)
            binding.etIdNumber.requestFocus()
            return false
        }
        if (binding.etIdNumber.text.first() !in listOf('1', '2')) {
            binding.etIdNumber.error = getString(R.string.id_should_start_with_1_2)
            binding.etIdNumber.requestFocus()
            return false
        }
        /*if (binding.etLicenceNo.text.isNullOrEmpty()) {
            binding.etLicenceNo.error = getString(R.string.please_enter_valid_licence)
            return false
        }*/
        if (courierRequest?.areaId == null || courierRequest?.cityId == null) {
            doToast(requireContext(), getString(R.string.please_select_area_region))
            return false
        }

        if (gender.isNullOrEmpty()) {
            doToast(requireContext(), getString(R.string.choose_your_gender))
            return false
        }

        if (binding.tvRegion.text == getString(R.string.select)) {
            doToast(requireContext(), getString(R.string.please_select_area_region))
            return false
        }
        if (courierRequest?.profileImage == null) {
            doToast(requireContext(), getString(R.string.please_select_profile_pic))
            return false
        }


        //collect data and save it in user object
        courierRequest?.fullName = binding.etFullName.text?.toString() ?: ""
        courierRequest?.nationalId = binding.etIdNumber.text?.toString() ?: ""
        //courierRequest?.licenseNumber = binding.etLicenceNo.text?.toString() ?: ""
        /*courierRequest?.areaId = 0
        courierRequest?.cityId = 1*/



        courierRequest?.email = binding.etEmail.text?.toString() ?: ""

        courierRequest?.gender = gender

        return true
    }

    fun showGenderDialog() {
        ClickUtills.canClick {
            SelectGenderDialog.showDialog(
                    requireContext(),
                    object : SelectGenderDialog.GenderSelectionListener {
                        override fun onChooseMale() {
                            gender = GENDER_MALE
                            binding.tvGenderType.text = getString(R.string.male)
                        }

                        override fun onChooseFemale() {
                            gender = GENDER_FEMALE
                            binding.tvGenderType.text = getString(R.string.female)

                        }
                    },
                    gender
            )
        }

    }

    fun setGender(): String =
        when {
            courierRequest?.gender.isNullOrEmpty() -> getString(R.string.select)
            courierRequest?.gender == GENDER_MALE -> getString(R.string.male)
            else -> getString(R.string.female)
        }

    fun showRegionsDialog() {

        ClickUtills.canClick {
            getMyViewModel()?.getRegions()?.observe(viewLifecycleOwner) {
                hideDialogLoading()
                when (it.status) {
                    Status.LOADING -> showDialogLoading()
                    Status.SUCCESS -> {
                        FinalRegionsDialog.showDialog(requireContext(), it.data?.response) {
                            courierRequest?.areaId = it.first?.id
                            courierRequest?.cityId = it.second?.id
                            selectedRegion =
                                    "${requireContext().getString(R.string.ksa)}, ${it.first?.name}, ${it.second?.name}"
                            binding.selectedRegion = selectedRegion
                        }
                    }
                    else -> {

                    }
                }
            }
        }
    }


    override fun onAttach(context: Context) {
        super.onAttach(context)
        if (context is AuthNavigationListener) {
            mListener = context
        }
    }

    fun validateAndNavigate() {
        if (!validate())
            return

        if (selectedNationalId != binding.etIdNumber.text?.toString() ?: "") {
            getMyViewModel()?.validateNationalId(binding.etIdNumber.text?.toString())
                ?.observe(viewLifecycleOwner) {
                    hideDialogLoading()
                    when (it.status) {
                        Status.SUCCESS -> {
                            hideDialogLoading()
                            if (it.data?.response?.isAvailable == true) {
                                showNationalIdNotAvailableDialog(
                                    numberEncrypted = it.data?.response?.phoneNumberEncrypted
                                )
                                return@observe
                            }
                            getMyViewModel()?.updateRequest(courierRequest)
                            mListener?.nextToStep(step+1)
                        }

                        Status.LOADING -> showDialogLoading()
                        else -> {
                            hideDialogLoading()
                            doToast(requireContext(), getString(R.string.anErrorOccured))
                        }
                    }
                }
        } else {
            getMyViewModel()?.updateRequest(courierRequest)
            mListener?.nextToStep(step+1)
        }


    }


}