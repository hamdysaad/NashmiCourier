package com.mnasat.nashmi.courier.enhance_auth.auth.courierCompleteProfile.fragments

import android.content.Context
import android.os.Bundle
import android.util.Patterns
import android.view.View
import android.webkit.URLUtil
import androidx.lifecycle.observe
import base.shgardi.basestructure.App_base.GENDER_FEMALE
import base.shgardi.basestructure.App_base.GENDER_MALE
import base.shgardi.basestructure.NetworkConstants
import base.shgardi.basestructure.base.BaseFragment
import base.shgardi.basestructure.base.authentication.ProfilePref
import base.shgardi.basestructure.base.authentication.completeProfile.dialog.SelectGenderDialog
import base.shgardi.basestructure.base.authentication.completeProfile.model.CompleteProfileRequest
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.utils.ImageHandlerSelection
import base.shgardi.basestructure.utils.compressBitmap
import base.shgardi.basestructure.utils.doToast
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.FragmentCompleteProfileBinding
import com.mnasat.nashmi.courier.enhance_auth.auth.courierCompleteProfile.AuthNavigationListener
import com.mnasat.nashmi.courier.enhance_auth.auth.courierCompleteProfile.CourierCompleteProfileViewModel
import com.mnasat.nashmi.courier.enhance_auth.auth.courierCompleteProfile.NewestCourierCompleteProfileActivity
import com.mnasat.nashmi.courier.enhance_auth.auth.courierCompleteProfile.dialogs.FinalRegionsDialog
import com.mnasat.nashmi.courier.enhance_auth.auth.courierCompleteProfile.dialogs.model.NationalIdAvailabilityDialog
import com.mnasat.nashmi.courier.utilis.setImage
import org.koin.android.ext.android.inject
import org.koin.androidx.viewmodel.ext.android.sharedViewModel
import org.koin.androidx.viewmodel.ext.android.viewModel

class CompleteProfileFragment : BaseFragment<FragmentCompleteProfileBinding>() {
    private var mListener: AuthNavigationListener? = null
    var courierRequest: CompleteProfileRequest? = CompleteProfileRequest()
    val model: CourierCompleteProfileViewModel by viewModel()
    private var imageHandlerSelection: ImageHandlerSelection? = null
    var gender: String? = null
    override val layoutRes: Int
        get() = R.layout.fragment_complete_profile

    companion object {
        var selectedRegion: String? = null
        var selectedNationalId: String? = null
    }

    val profilePref by inject<ProfilePref>()

    val viewModel by sharedViewModel<CourierCompleteProfileViewModel>()

    override fun initUI(savedInstanceState: Bundle?) {

        viewModel.request.observe(viewLifecycleOwner) {
            courierRequest = it
            binding.completeProfileRequest = courierRequest
            gender = it?.gender
            binding.gender = gender
            binding.selectedRegion = selectedRegion

            setImage(
                    if (courierRequest?.profileImage != null) {
                        if (courierRequest?.profileImage?.toString()?.contains("com.mnasat.nashmi.courier") == false)
                            NetworkConstants.getBaseUrl() + courierRequest?.profileImage.toString()
                        else courierRequest?.profileImage.toString()

                    } else profilePref.getUserInfo().profilePicturePath,
                    binding.ivProfilePicture,
                    requireContext()
            )

        }

        binding.completeProfileFragment = this
        binding.gender = gender
        binding.completeProfileRequest = courierRequest
        binding.selectedRegion = selectedRegion

        selectedNationalId = courierRequest?.nationalId ?: ""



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
//                Timber.e("TestingSize ${courierRequest?.profileImage?.absoluteFile?.length()}")

                })

        /*if (courierRequest?.cityId != null && courierRequest?.areaId != null)
            model.getDriverAreaCity().observe(viewLifecycleOwner) {
                hideDialogLoading()
                when (it.status) {
                    Status.LOADING -> showDialogLoading()
                    Status.SUCCESS -> {
                        hideDialogLoading()
                        selectedRegion =
                            "${requireContext().getString(R.string.ksa)}, ${it.data?.response?.city}, ${it.data?.response?.area}"
                        binding.selectedRegion = selectedRegion
                    }
                    else -> {
                        hideDialogLoading()
                    }
                }
            }*/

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

        if (gender == null) {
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

    fun setGender(): String? =
            when {
                courierRequest?.gender.isNullOrEmpty() -> getString(R.string.select)
                courierRequest?.gender == GENDER_MALE -> getString(R.string.male)
                else -> getString(R.string.female)
            }

    fun showRegionsDialog() {
        model.getRegions().observe(viewLifecycleOwner) {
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


    override fun onAttach(context: Context) {
        super.onAttach(context)
        if (context is AuthNavigationListener) {
            mListener = context
        }
    }

    fun validateAndNavigate() {
        if (!validate())
            return

        if (selectedNationalId != binding.etIdNumber.text?.toString() ?: "" && profilePref.getUserInfo().nationalId.isNullOrEmpty()) {
            viewModel.validateNationalId(binding.etIdNumber.text?.toString())
                    .observe(viewLifecycleOwner) {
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
                                viewModel.updateRequest(courierRequest)
                                mListener?.onNavigate()
                            }

                            Status.LOADING -> showDialogLoading()
                            else -> {
                                hideDialogLoading()
                                doToast(requireContext(), getString(R.string.anErrorOccured))
                            }
                        }
                    }
        } else {
            viewModel.updateRequest(courierRequest)
            mListener?.onNavigate()
        }


    }


}