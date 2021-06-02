package com.mnasat.nashmi.courier.enhance_auth.auth.courierCompleteProfile.fragments

import android.content.Context
import android.os.Bundle
import android.webkit.URLUtil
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
import com.mnasat.nashmi.courier.databinding.FragmentIdentityCardsBinding
import com.mnasat.nashmi.courier.enhance_auth.auth.courierCompleteProfile.AuthNavigationListener
import com.mnasat.nashmi.courier.enhance_auth.auth.courierCompleteProfile.CourierCompleteProfileViewModel
import com.mnasat.nashmi.courier.enhance_auth.auth.courierCompleteProfile.NewestCourierCompleteProfileActivity
import org.koin.android.ext.android.inject
import org.koin.androidx.viewmodel.ext.android.sharedViewModel

class IdentitiyCardsFragment : BaseFragment<FragmentIdentityCardsBinding>() {
    override val layoutRes: Int
        get() = R.layout.fragment_identity_cards

    private var imageHandlerSelection: ImageHandlerSelection? = null
    //  private var drivingLicenceHandlerSelection: ImageHandlerSelection? = null

    private var mListener: AuthNavigationListener? = null

    val profilePref by inject<ProfilePref>()


    var courierRequest: CompleteProfileRequest? = CompleteProfileRequest()

    override fun initUI(savedInstanceState: Bundle?) {


        imageHandlerSelection = ImageHandlerSelection(
                fragment = this@IdentitiyCardsFragment,
                imageView = binding.ivIdCard,
                onImageSelectedCallback = {
                    /*setImage(
                        imageHandlerSelection?.getSelectedImagePath(),
                        binding.ivIdCard,
                        requireContext()
                    )*/
                    handleButtonIdSelected()
                    courierRequest?.nationalityImage = compressBitmap(
                            requireContext(), imageHandlerSelection?.getSelectedAttachmentModel()?.toBitmap()
                            ?: return@ImageHandlerSelection
                    )
                }
        )

//        drivingLicenceHandlerSelection = ImageHandlerSelection(
//
//            fragment = this@IdentitiyCardsFragment,
//            imageView = binding.ivDriverLiscence,
//            onImageSelectedCallback = {
//
//                    /*setImage(
//                        drivingLicenceHandlerSelection?.getSelectedImagePath(),
//                        binding.ivDriverLiscence,
//                        requireContext()
//                    )*/
//
//                    handleButtonLicenceSelected()
//
//                    courierRequest?.licenceImage = compressBitmap(
//                        requireContext(), drivingLicenceHandlerSelection?.getSelectedAttachmentModel()?.toBitmap()
//                            ?: return@ImageHandlerSelection
//                    )
//                }
//
//        )


        getMyViewModel()?.request?.observe(viewLifecycleOwner) {
            courierRequest = it

            if (courierRequest?.nationalityImage != null || profilePref.getUserInfo().nationalityImage?.isEmpty() == false) {
                setImage(
                        if (courierRequest?.nationalityImage != null) {
                            if (courierRequest?.nationalityImage?.toString()?.contains("com.mnasat.nashmi.courier") == false)
                                NetworkConstants.getBaseUrl() + courierRequest?.nationalityImage.toString()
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


//        if (courierRequest?.nationalityImage != null || profilePref.getUserInfo().nationalityImage?.isEmpty() == false) {
//            setImage(
//                    if (courierRequest?.nationalityImage != null) courierRequest?.nationalityImage.toString() else
//                        profilePref.getUserInfo().nationalityImage,
//                    binding.ivIdCard,
//                    requireContext()
//            )
//            handleButtonIdSelected()
//        }

        if (courierRequest?.licenceImage != null || profilePref.getUserInfo().licenseNumberPicture?.isEmpty() == false) {
            setImage(
                    if (courierRequest?.licenceImage != null) {
                        if (courierRequest?.licenceImage?.toString()?.contains("com.mnasat.nashmi.courier") == false)
                            NetworkConstants.getBaseUrl() + courierRequest?.licenceImage.toString()
                        else courierRequest?.licenceImage.toString()
                    } else
                        profilePref.getUserInfo().licenseNumberPicture,
                    binding.ivDriverLiscence,
                    requireContext()
            )
            handleButtonLicenceSelected()
        }




        binding.btnNextFrag.setOnClickListener {
            if (!validate())
                return@setOnClickListener

            getMyViewModel()?.updateRequest(courierRequest)
            mListener?.onNavigate()
        }

        binding.clUploadId.setOnClickListener {
            imageHandlerSelection?.openPickupImageDialog()
        }
        binding.clUploadLiscenece.setOnClickListener {
            //  drivingLicenceHandlerSelection?.openPickupImageDialog()
        }
        binding.btnBackFrag.setOnClickListener {
            mListener?.onBack()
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

    private fun handleButtonLicenceSelected() {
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

    override fun onAttach(context: Context) {
        super.onAttach(context)
        if (context is AuthNavigationListener) {
            mListener = context
        }
    }

    private fun validate(): Boolean {
        if (courierRequest?.nationalityImage == null) {
            doToast(
                    requireContext(),
                    getString(R.string.please_take_a_clear_photo_of_the_id_card_face)
            )
            return false
        }
//        if (courierRequest?.licenceImage == null) {
//            doToast(
//                requireContext(),
//                getString(R.string.please_take_a_clear_photo_of_the_id_card_back)
//            )
//            return false
//        }
        return true
    }
    fun getMyViewModel(): CourierCompleteProfileViewModel? {
        val activity = requireActivity()
        if (activity is NewestCourierCompleteProfileActivity)
            return activity.getCompleteProfileViewModel()

        return null
    }

}