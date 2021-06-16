package com.mnasat.nashmi.courier.presentation.completeprofile

import android.content.Context
import android.os.Bundle
import androidx.core.content.ContextCompat
import androidx.lifecycle.observe
import base.shgardi.basestructure.NetworkConstants
import base.shgardi.basestructure.base.BaseFragment
import base.shgardi.basestructure.base.authentication.ProfilePref
import base.shgardi.basestructure.base.authentication.completeProfile.model.CompleteProfileRequest
import base.shgardi.basestructure.utils.ImageHandlerSelection
import base.shgardi.basestructure.utils.compressBitmap
import base.shgardi.basestructure.utils.doToast
import base.shgardi.basestructure.utils.setImage
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.FragmentPhotoWithIdBinding
import com.mnasat.nashmi.courier.enhance_auth.auth.courierCompleteProfile.AuthNavigationListener
import com.mnasat.nashmi.courier.enhance_auth.auth.courierCompleteProfile.CourierCompleteProfileViewModel
import com.mnasat.nashmi.courier.enhance_auth.auth.courierCompleteProfile.NewestCourierCompleteProfileActivity
import org.koin.android.ext.android.inject


class PhotoWithIdFragment : BaseFragment<FragmentPhotoWithIdBinding>() {
    private var mListener: AuthNavigationListener? = null
    var courierRequest: CompleteProfileRequest? = CompleteProfileRequest()
    private var imageHandlerSelection: ImageHandlerSelection? = null

    val profilePref by inject<ProfilePref>()

    override val layoutRes: Int
        get() = R.layout.fragment_photo_with_id

    override fun initUI(savedInstanceState: Bundle?) {



        imageHandlerSelection = ImageHandlerSelection(this, binding.ivPhotoWithId, {
            courierRequest?.natilonalityWithProfileImage = compressBitmap(
                    requireContext(), imageHandlerSelection?.getSelectedAttachmentModel()?.toBitmap()
                    ?: return@ImageHandlerSelection
            )
            handleButtonNationalityWithIdSelected()
        })

        getMyViewModel()?.request?.observe(viewLifecycleOwner) {
            courierRequest = it

            if (courierRequest?.natilonalityWithProfileImage != null || profilePref.getUserInfo().natilonalityWithProfileImage?.isEmpty() == false) {
                setImage(
                        if (courierRequest?.natilonalityWithProfileImage != null) {
                            if (courierRequest?.natilonalityWithProfileImage?.toString()?.contains("com.mnasat.nashmi.courier") == false)
                                NetworkConstants.getBaseUrl() + courierRequest?.natilonalityWithProfileImage.toString()
                            else
                                courierRequest?.natilonalityWithProfileImage.toString()
                        } else
                            profilePref.getUserInfo().natilonalityWithProfileImage,
                        binding.ivPhotoWithId,
                        requireContext()
                )
                handleButtonNationalityWithIdSelected()
            }
        }

        binding.clUploadPhotoWithId.setOnClickListener {
            imageHandlerSelection?.openPickupImageDialog()
        }

        binding.btnNextFrag.setOnClickListener {
            if (!validate()) return@setOnClickListener

            getMyViewModel()?.updateRequest(courierRequest)

            mListener?.onNavigate()
        }

        binding.btnBackFrag.setOnClickListener {
            mListener?.onBack()
        }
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
        }
    }

    private fun validate(): Boolean {
        if (courierRequest?.natilonalityWithProfileImage == null) {
            doToast(
                requireContext(),
                getString(R.string.please_take_a_clear_photo_with_the_id_card)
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