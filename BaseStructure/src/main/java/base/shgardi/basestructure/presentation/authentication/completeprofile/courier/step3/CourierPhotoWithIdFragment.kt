package base.shgardi.basestructure.presentation.authentication.completeprofile.courier.step3

import android.os.Bundle
import androidx.core.content.ContextCompat
import androidx.navigation.fragment.findNavController
import base.shgardi.basestructure.R
import base.shgardi.basestructure.databinding.FragmentCourierPhotoWithIdBinding
import base.shgardi.basestructure.presentation.authentication.completeprofile.courier.CourierCompleteProfileStepsBaseFragment
import base.shgardi.basestructure.utils.ClickUtils
import base.shgardi.basestructure.utils.FileUtils
import base.shgardi.basestructure.utils.ImageHandlerSelection
import base.shgardi.basestructure.utils.doToast
import dagger.hilt.android.AndroidEntryPoint
import java.io.File

@AndroidEntryPoint
class CourierPhotoWithIdFragment :
    CourierCompleteProfileStepsBaseFragment<FragmentCourierPhotoWithIdBinding>(),
    CourierPhotoWithIdInterface {
    override val layoutRes: Int
        get() = R.layout.fragment_courier_photo_with_id

    override val step: Int
        get() = 2

    private var idImageHandlerSelection: ImageHandlerSelection? = null
    private var photoWithIdImageHandlerSelection: ImageHandlerSelection? = null

    private var thirdStepRequest: CourierProfileThirdStepRequest = CourierProfileThirdStepRequest()

    override fun initUI(savedInstanceState: Bundle?) {
        binding.viewInterface = this
        checkCachedRequest()
        setupImageSelectorHandlers()
    }


    private fun checkCachedRequest() {
        completeProfileViewModel.getThirdStepIfCached { request ->
            thirdStepRequest = request

            request.idFile?.let {
                loadImageFile(binding.ivIdCard, it)
                changeIDBtnToRetake()
            }
            request.photoWithIdFile?.let {
                loadImageFile(binding.ivPhotoWithId, it)
                changePhotoWithIdBtnToRetake()
            }
        }
    }

    private fun setupImageSelectorHandlers() {
        idImageHandlerSelection = ImageHandlerSelection(
            fragment = this,
            onImageSelectedCallback = {
                onIdImageSelected(it?.file ?: return@ImageHandlerSelection)
            }
        )

        photoWithIdImageHandlerSelection = ImageHandlerSelection(
            fragment = this,
            onImageSelectedCallback = {
                onPhotoWithIdSelected(it?.file ?: return@ImageHandlerSelection)
            }
        )
    }

    private fun onIdImageSelected(image: File) {
        if (FileUtils.isValidCourierRegistrationFileSize(image)) {
            thirdStepRequest.idFile = FileUtils.prepareCourierRegistrationImage(
                requireContext(),
                image
            ).also { file ->
                loadImageFile(binding.ivIdCard, file)
            }
        } else {
            toast(getString(R.string.error_message_large_image))
        }
    }

    private fun onPhotoWithIdSelected(image: File) {
        if (FileUtils.isValidCourierRegistrationFileSize(image)) {
            thirdStepRequest.photoWithIdFile = FileUtils.prepareCourierRegistrationImage(
                requireContext(),
                image
            ).also { file ->
                loadImageFile(binding.ivPhotoWithId, file)
            }
        } else {
            toast(getString(R.string.error_message_large_image))
        }
    }


    private fun changeIDBtnToRetake() {
        binding.clUploadId.background = ContextCompat.getDrawable(
            requireContext(),
            R.drawable.bg_outrageous_orange_10
        )
        binding.tvUploadId.text = getString(R.string.retake_photo)
        binding.tvUploadId.setTextColor(
            ContextCompat.getColor(
                requireContext(),
                R.color.white
            )
        )
        binding.tvUploadId.setCompoundDrawables(null, null, null, null)
    }


    private fun changePhotoWithIdBtnToRetake() {
        binding.clUploadPhotoWithId.background = ContextCompat.getDrawable(
            requireContext(),
            R.drawable.bg_outrageous_orange_10
        )
        binding.tvUploadPhotoWithId.text = getString(R.string.retake_photo)
        binding.tvUploadPhotoWithId.setTextColor(
            ContextCompat.getColor(
                requireContext(),
                R.color.white
            )
        )
        binding.tvUploadPhotoWithId.setCompoundDrawables(null, null, null, null)
    }

    override fun onUploadIDBtnClicked() {
        idImageHandlerSelection?.openPickupImageDialog()
    }

    override fun onUploadPhotoWithIDBtnClicked() {
        photoWithIdImageHandlerSelection?.openPickupImageDialog()
    }

    override fun onBtnNextClicked() {
        ClickUtils.canClick {
            if (validate()) {
                completeProfileViewModel.setThirdStepRequest(thirdStepRequest)
                findNavController().navigate(CourierPhotoWithIdFragmentDirections.actionCourierPhotoWithIdFragmentToCourierProfileFinalStepFragment())
            }
        }
    }

    private fun validate(): Boolean {
        if (thirdStepRequest.idFile == null) {
            doToast(
                requireContext(),
                getString(R.string.please_take_a_clear_photo_of_the_id_card_face)
            )
            return false
        }

        if (thirdStepRequest.photoWithIdFile == null) {
            doToast(
                requireContext(),
                getString(R.string.please_take_a_clear_photo_with_the_id_card)
            )
            return false
        }

        return true
    }

    override fun onBtnBackClicked() {
        ClickUtils.canClick {
            findNavController().popBackStack()
        }
    }
}