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
import com.mnasat.nashmi.courier.databinding.FragmentIdentityCardsBinding
import com.mnasat.nashmi.courier.domain.models.requests.CourierCompleteProfileRequest
import org.koin.android.ext.android.inject

class IdentitiyCardsFragment : BaseFragment<FragmentIdentityCardsBinding>() {
    override val layoutRes: Int
        get() = R.layout.fragment_identity_cards

    private var ivVehicleHandlerSelection: ImageHandlerSelection? = null
    private var drivingLicenceHandlerSelection: ImageHandlerSelection? = null

    private var mListener: AuthNavigationListener? = null

    private val profilePref by inject<ProfilePref>()
    private val app by inject<App>()

    val step = 1



    var courierRequest: CourierCompleteProfileRequest? = CourierCompleteProfileRequest()

    override fun initUI(savedInstanceState: Bundle?) {

        mListener?.setStep(step)

        getMyViewModel()?.request?.observe(viewLifecycleOwner) {
            courierRequest = it

            if (courierRequest?.licenceImage != null || profilePref.getUserInfo().licenseNumberPicture?.isEmpty() == false) {
                setImage(
                    if (courierRequest?.licenceImage != null) {
                        if (courierRequest?.licenceImage?.toString()
                                ?.contains("com.mnasat.nashmi.courier") == false
                        )
                            app.getBaseUrl() + courierRequest?.licenceImage.toString()
                        else courierRequest?.licenceImage.toString()
                    } else
                        profilePref.getUserInfo().licenseNumberPicture,
                    binding.ivDriverLiscence,
                    requireContext()
                )
                handleButtonLicenceSelected()
            }

            if (courierRequest?.VehicleRegistration != null || profilePref.getUserInfo().vehicleRegistrationImageURL?.isEmpty() == false) {
                setImage(
                    if (courierRequest?.VehicleRegistration != null) {
                        if (courierRequest?.VehicleRegistration?.toString()
                                ?.contains("com.mnasat.nashmi.courier") == false
                        )
                            app.getBaseUrl() + courierRequest?.VehicleRegistration.toString()
                        else courierRequest?.VehicleRegistration.toString()
                    } else
                        profilePref.getUserInfo().vehicleRegistrationImageURL,
                    binding.ivVehicle,
                    requireContext()
                )
                handleButtonVehicleSelected()

            }
        }


        drivingLicenceHandlerSelection = ImageHandlerSelection(
            fragment = this@IdentitiyCardsFragment,
            imageView = binding.ivDriverLiscence,
            onImageSelectedCallback = {
                handleButtonLicenceSelected()
                courierRequest?.licenceImage = compressBitmap(
                    requireContext(),
                    drivingLicenceHandlerSelection?.getSelectedAttachmentModel()?.toBitmap()
                        ?: return@ImageHandlerSelection
                )
            }
        )

        ivVehicleHandlerSelection = ImageHandlerSelection(
            fragment = this@IdentitiyCardsFragment,
            imageView = binding.ivVehicle,
            onImageSelectedCallback = {
                handleButtonVehicleSelected()
                courierRequest?.VehicleRegistration = compressBitmap(
                    requireContext(),
                    ivVehicleHandlerSelection?.getSelectedAttachmentModel()?.toBitmap()
                        ?: return@ImageHandlerSelection
                )
            }
        )


        binding.btnNextFrag.setOnClickListener {
            if (!validate())
                return@setOnClickListener

            getMyViewModel()?.updateRequest(courierRequest)
            mListener?.nextToStep(step+1)
        }

        binding.clUploadVehicle.setOnClickListener {
            ivVehicleHandlerSelection?.openPickupImageDialog()
        }
        binding.clUploadLiscenece.setOnClickListener {
             drivingLicenceHandlerSelection?.openPickupImageDialog()
        }
        binding.btnBackFrag.setOnClickListener {
           activity?.onBackPressed()
        }
    }

    private fun handleButtonVehicleSelected() {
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
            mListener?.setStep(2)
        }
    }

    private fun validate(): Boolean {
        if (courierRequest?.licenceImage == null) {
            doToast(
                requireContext(),
                getString(R.string.please_take_a_clear_photo_driving_licience)
            )
            return false
        }
        if (courierRequest?.VehicleRegistration == null) {
            doToast(
                requireContext(),
                getString(R.string.please_take_a_clear_photo_of_your_vehicle_registeration)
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