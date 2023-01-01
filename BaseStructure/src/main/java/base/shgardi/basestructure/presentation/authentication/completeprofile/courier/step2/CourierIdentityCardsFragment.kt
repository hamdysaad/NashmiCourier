package base.shgardi.basestructure.presentation.authentication.completeprofile.courier.step2

import android.os.Bundle
import androidx.core.content.ContextCompat
import androidx.navigation.fragment.findNavController
import base.shgardi.basestructure.R
import base.shgardi.basestructure.databinding.FragmentCourierIdentityCardsBinding
import base.shgardi.basestructure.presentation.authentication.completeprofile.courier.CourierCompleteProfileStepsBaseFragment
import base.shgardi.basestructure.utils.*
import com.bumptech.glide.Glide
import dagger.hilt.android.AndroidEntryPoint
import java.io.File
@AndroidEntryPoint
class CourierIdentityCardsFragment :
    CourierCompleteProfileStepsBaseFragment<FragmentCourierIdentityCardsBinding>(),
    CourierIdentityCardsInterface {
    override val layoutRes: Int
        get() = R.layout.fragment_courier_identity_cards

    override val step: Int = 1

    private var drivingLicenceImageHandlerSelection: ImageHandlerSelection? = null
    private var vehicleRegistrationImageHandlerSelection: ImageHandlerSelection? = null


    private var secondStepRequest = CourierProfileSecondStepRequest()

    override fun initUI(savedInstanceState: Bundle?) {
        binding.viewInterface = this

        checkCachedRequest()
        setupImageSelectorHandlers()
    }

    private fun checkCachedRequest() {
        completeProfileViewModel.getSecondStepIfCached { request ->
            secondStepRequest = request

            request.drivingLicenceFile?.let {
                loadImageFile(binding.ivDriverLiscence, it)
                changeDrivingLicenceBtnToRetake()
            }
            request.vehicleRegistrationFile?.let {
                loadImageFile(binding.ivVehicle, it)
                changeVehicleRegistrationBtnToRetake()
            }
        }
    }

    private fun setupImageSelectorHandlers() {
        drivingLicenceImageHandlerSelection = ImageHandlerSelection(
            fragment = this,
            onImageSelectedCallback = {
                onDrivingLicenceImageSelected(it?.file ?: return@ImageHandlerSelection)
            }
        )

        vehicleRegistrationImageHandlerSelection = ImageHandlerSelection(
            fragment = this,
            onImageSelectedCallback = {
                onVehicleRegistrationImageSelected(it?.file ?: return@ImageHandlerSelection)
            }
        )
    }

    private fun onDrivingLicenceImageSelected(image: File) {
        if (FileUtils.isValidCourierRegistrationFileSize(image)) {
            changeDrivingLicenceBtnToRetake()
            secondStepRequest.drivingLicenceFile = FileUtils.prepareCourierRegistrationImage(
                requireContext(),
                image
            ).also { file ->
                loadImageFile(binding.ivDriverLiscence, file)
            }
        } else {
            toast(getString(R.string.error_message_large_image))
        }
    }

    private fun onVehicleRegistrationImageSelected(image: File) {
        if (FileUtils.isValidCourierRegistrationFileSize(image)) {
            changeVehicleRegistrationBtnToRetake()
            secondStepRequest.vehicleRegistrationFile = FileUtils.prepareCourierRegistrationImage(
                requireContext(),
                image
            ).also { file ->
                loadImageFile(binding.ivVehicle, file)
            }
        } else {
            toast(getString(R.string.error_message_large_image))
        }
    }

    private fun changeVehicleRegistrationBtnToRetake() {
        binding.clUploadVehicle.background = ContextCompat.getDrawable(
            requireContext(),
            R.drawable.bg_outrageous_orange_10
        )
        binding.tvUploadvehicle.text = getString(R.string.retake_photo)
        binding.tvUploadvehicle.setTextColor(
            ContextCompat.getColor(
                requireContext(),
                R.color.white
            )
        )
        binding.tvUploadvehicle.setCompoundDrawables(null, null, null, null)
    }

    private fun changeDrivingLicenceBtnToRetake() {
        binding.clUploadLiscenece.background = ContextCompat.getDrawable(
            requireContext(),
            R.drawable.bg_outrageous_orange_10
        )
        binding.tvUploadLicence.text = getString(R.string.retake_photo)

        binding.tvUploadLicence.setTextColor(
            ContextCompat.getColor(
                requireContext(),
                R.color.white
            )
        )
        binding.tvUploadLicence.setCompoundDrawables(null, null, null, null)
    }

    override fun onUploadDrivingLicenceBtnClicked() {
        drivingLicenceImageHandlerSelection?.openPickupImageDialog()
    }

    override fun onUploadVehicleRegistrationBtnClicked() {
        vehicleRegistrationImageHandlerSelection?.openPickupImageDialog()
    }

    override fun onBtnNextClicked() {
        ClickUtils.canClick {
            if (validate()) {
                completeProfileViewModel.setSecondStepRequest(secondStepRequest)
                findNavController().navigate(CourierIdentityCardsFragmentDirections.actionCourierIdentityCardsFragmentToCourierPhotoWithIdFragment())
            }
        }
    }

    override fun onBtnBackClicked() {
        ClickUtils.canClick {
            findNavController().popBackStack()
        }
    }


    private fun validate(): Boolean {
        if (secondStepRequest.drivingLicenceFile == null) {
            doToast(
                requireContext(),
                getString(R.string.please_take_a_clear_photo_driving_licience)
            )
            return false
        }

        if (secondStepRequest.vehicleRegistrationFile == null) {
            doToast(
                requireContext(),
                getString(R.string.please_take_a_clear_photo_of_your_vehicle_registeration)
            )
            return false
        }

        return true
    }

}