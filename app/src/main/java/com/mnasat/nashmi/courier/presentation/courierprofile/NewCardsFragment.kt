package com.mnasat.nashmi.courier.presentation.courierprofile

import android.os.Bundle
import androidx.core.view.isVisible
import base.shgardi.basestructure.base.BaseFragment
import base.shgardi.basestructure.base.authentication.ProfilePref
import base.shgardi.basestructure.utils.ImageHandlerSelection
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.FragmentNewCardsBinding
import com.mnasat.nashmi.courier.domain.models.responses.EditDocumentItem
import com.mnasat.nashmi.courier.presentation.MainActivity
import com.mnasat.nashmi.courier.presentation.utiles.EditDocumentEnum
import org.koin.android.ext.android.inject

class NewCardsFragment : BaseFragment<FragmentNewCardsBinding>(), OnDocumentListener {

    val profilePref by inject<ProfilePref>()
    var documentAdapter: CourierDocumentAdapter? = null
    val documentList = ArrayList<EditDocumentItem>()
    lateinit var imageHandlerSelection: ImageHandlerSelection

    override fun initUI(savedInstanceState: Bundle?) {

        createDocumentList()
        documentAdapter = CourierDocumentAdapter(this, requireContext(),this)
        documentAdapter?.setDocumentsItems(documentList)
        binding.rvDocuments.adapter = documentAdapter

        binding.toolbar.saveBtn.setOnClickListener {
            documentAdapter?.documents?.map {

            }
        }
    }


    override val layoutRes: Int
        get() = R.layout.fragment_new_cards

    override fun onResume() {
        super.onResume()
        (activity as MainActivity).showOrHideToolbarButtonsButton(false)
        (activity as MainActivity).showOrHideToolbar(false)
    }

    override fun onShowSaveButton(show: Boolean) {
        binding.toolbar.saveBtn.isVisible = show
    }

    override fun onEnableSaveButton(enable: Boolean) {
        binding.toolbar.saveBtn.isEnabled = enable
    }

    private fun createDocumentList() {

        val imageHandlerSelectionForIdCard = ImageHandlerSelection(this)
        val imageHandlerSelectionForDrivingLicence = ImageHandlerSelection(this)
        val imageHandlerSelectionForLivePhoto = ImageHandlerSelection(this)
        val imageHandlerSelectionForVehicle = ImageHandlerSelection(this)

        documentList.add(
            EditDocumentItem(
                title = getString(R.string.id_card),
                currentImage = profilePref.getUserInfo().nationalIdImageUrl,
                imageHandlerSelection = imageHandlerSelectionForIdCard,
                editDocumentType = EditDocumentEnum.NationalityImage
            )
        )
        documentList.add(
            EditDocumentItem(
                title = getString(R.string.driving_liscence),
                currentImage = profilePref.getUserInfo().licenseNumberPicture,
                imageHandlerSelection = imageHandlerSelectionForDrivingLicence,
                editDocumentType = EditDocumentEnum.LicenceImage
            )
        )
        documentList.add(
            EditDocumentItem(
                title = getString(R.string.live_photo_with_your_id),
                currentImage = profilePref.getUserInfo().natilonalityWithProfileImage,
                imageHandlerSelection = imageHandlerSelectionForLivePhoto,
                editDocumentType = EditDocumentEnum.NatilonalityWithProfileImage
            )
        )
        documentList.add(
            EditDocumentItem(
                title = getString(R.string.vehicle_registration),
                currentImage = profilePref.getUserInfo().vehicleRegistrationImageURL,
                imageHandlerSelection = imageHandlerSelectionForVehicle,
                editDocumentType = EditDocumentEnum.VehicleRegistrationImage
            )
        )
    }

}