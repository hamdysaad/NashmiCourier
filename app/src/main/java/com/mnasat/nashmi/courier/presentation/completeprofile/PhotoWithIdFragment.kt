package com.mnasat.nashmi.courier.presentation.completeprofile

import android.content.Context
import android.os.Bundle
import androidx.core.content.ContextCompat
import androidx.lifecycle.observe
import base.shgardi.basestructure.App
import base.shgardi.basestructure.NetworkConstants
import base.shgardi.basestructure.base.BaseFragment
import base.shgardi.basestructure.base.authentication.ProfilePref
import base.shgardi.basestructure.utils.ImageHandlerSelection
import base.shgardi.basestructure.utils.compressBitmap
import base.shgardi.basestructure.utils.doToast
import base.shgardi.basestructure.utils.setImage
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.FragmentPhotoWithIdBinding
import com.mnasat.nashmi.courier.domain.models.requests.CourierCompleteProfileRequest
import org.koin.android.ext.android.inject


class PhotoWithIdFragment : BaseFragment<FragmentPhotoWithIdBinding>() {
    private var mListener: AuthNavigationListener? = null
    var courierRequest: CourierCompleteProfileRequest? = CourierCompleteProfileRequest()
    private var iDWithProfileImageHandlerSelection: ImageHandlerSelection? = null
    private var iDImageHandlerSelection: ImageHandlerSelection? = null

    val profilePref by inject<ProfilePref>()
    private val app by inject<App>()


    override val layoutRes: Int
        get() = R.layout.fragment_photo_with_id

    val step = 2


    override fun initUI(savedInstanceState: Bundle?) {

        mListener?.setStep(step)

        getMyViewModel()?.request?.observe(viewLifecycleOwner) {

            courierRequest = it

            if (courierRequest?.natilonalityWithProfileImage != null || profilePref.getUserInfo().natilonalityWithProfileImage?.isEmpty() == false) {
                setImage(
                    if (courierRequest?.natilonalityWithProfileImage != null) {
                        if (courierRequest?.natilonalityWithProfileImage?.toString()?.contains("com.mnasat.nashmi.courier") == false)
                            app.getBaseUrl() + courierRequest?.natilonalityWithProfileImage.toString()
                        else
                            courierRequest?.natilonalityWithProfileImage.toString()
                    } else
                        profilePref.getUserInfo().natilonalityWithProfileImage,
                    binding.ivPhotoWithId,
                    requireContext()
                )
                handleButtonNationalityWithIdSelected()
            }

            if (courierRequest?.nationalityImage != null || profilePref.getUserInfo().nationalIdImageUrl?.isEmpty() == false) {
                setImage(
                    if (courierRequest?.nationalityImage != null) {
                        if (courierRequest?.nationalityImage?.toString()?.contains("com.mnasat.nashmi.courier") == false)
                            app.getBaseUrl() + courierRequest?.nationalityImage.toString()
                        else
                            courierRequest?.nationalityImage.toString()
                    } else
                        profilePref.getUserInfo().nationalityImage,
                    binding.ivIdCard,
                    requireContext()
                )
                handleButtonIdSelected()
            }

        }

        iDWithProfileImageHandlerSelection = ImageHandlerSelection(this, binding.ivPhotoWithId, {
            handleButtonNationalityWithIdSelected()
            courierRequest?.natilonalityWithProfileImage = compressBitmap(
                    requireContext(), iDWithProfileImageHandlerSelection?.getSelectedAttachmentModel()?.toBitmap()
                    ?: return@ImageHandlerSelection
            )
        })

        iDImageHandlerSelection = ImageHandlerSelection(
            fragment = this,
            imageView = binding.ivIdCard,
            onImageSelectedCallback = {
                handleButtonIdSelected()
                courierRequest?.nationalityImage = compressBitmap(
                    requireContext(),
                    iDImageHandlerSelection?.getSelectedAttachmentModel()?.toBitmap()
                        ?: return@ImageHandlerSelection
                )
            }
        )




        binding.clUploadPhotoWithId.setOnClickListener {
            iDWithProfileImageHandlerSelection?.openPickupImageDialog()
        }

        binding.clUploadId.setOnClickListener {
            iDImageHandlerSelection?.openPickupImageDialog()
        }

        binding.btnNextFrag.setOnClickListener {
            if (!validate()) return@setOnClickListener
            getMyViewModel()?.updateRequest(courierRequest)
            mListener?.nextToStep(step+1)
        }

        binding.btnBackFrag.setOnClickListener {
           activity?.onBackPressed()
        }
    }


    private fun handleButtonIdSelected() {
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


    private fun handleButtonNationalityWithIdSelected() {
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

    override fun onAttach(context: Context) {
        super.onAttach(context)
        if (context is AuthNavigationListener) {
            mListener = context
            mListener?.setStep(step)
        }
    }

    private fun validate(): Boolean {
        if (courierRequest?.nationalityImage == null) {
            doToast(
                requireContext(),
                getString(R.string.please_take_a_clear_photo_with_the_id_card)
            )
            return false
        }

        if (courierRequest?.natilonalityWithProfileImage == null) {
            doToast(
                requireContext(),
                getString(R.string.please_take_a_clear_photo_of_the_id_card_face)
            )
            return false
        }

        return true
    }

    fun getMyViewModel(): CourierCompleteProfileViewModel? {
        val activity = requireActivity()
        if (activity is NewestCourierCompleteProfileActivity)
            return activity.getCompleteProfileViewModel()

        return null
    }
}