package com.mnasat.nashmi.courier.presentation.courierprofile

import android.os.Bundle
import androidx.core.view.isVisible
import androidx.navigation.fragment.findNavController
import base.shgardi.basestructure.base.BaseFragment
import base.shgardi.basestructure.base.authentication.ProfilePref
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.utils.ImageHandlerSelection
import base.shgardi.basestructure.utils.ToastUtils
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.clean.presentation.order_process.handlers.DialogHandler
import com.mnasat.nashmi.courier.databinding.FragmentNewCardsBinding
import com.mnasat.nashmi.courier.domain.models.responses.EditDocumentItem
import com.mnasat.nashmi.courier.presentation.MainActivity
import com.mnasat.nashmi.courier.presentation.utiles.EditDocumentEnum
import com.mnasat.nashmi.courier.presentation.utiles.EditDocumentStatuesEnum
import com.mnasat.nashmi.courier.presentation.utiles.identityURL
import org.koin.android.ext.android.inject
import org.koin.androidx.viewmodel.ext.android.viewModel

class NewCardsFragment : BaseFragment<FragmentNewCardsBinding>(), OnDocumentListener {

    val profilePref by inject<ProfilePref>()
    var documentAdapter: CourierDocumentAdapter? = null
    val documentList = ArrayList<EditDocumentItem>()
    private val profileViewModel by viewModel<NewPersonalProfileViewModel>()
    lateinit var imageHandlerSelection: ImageHandlerSelection

    override fun initUI(savedInstanceState: Bundle?) {

        createDocumentList()
        profileViewModel.getProfileDocuments()
        documentAdapter = CourierDocumentAdapter(this,requireContext(), this)
        documentAdapter?.setDocumentsItems(documentList)
        binding.rvDocuments.adapter = documentAdapter
        setActions()
        observeONLiveData()

    }

    private fun observeONLiveData() {

        profileViewModel.updateDocumentsLiveData.observe(viewLifecycleOwner, {
            when (it.status) {
                Status.LOADING -> showDialogLoading()
                Status.SUCCESS -> {
                    DialogHandler.showDocumentsChangeSuccessfullyDialog(requireContext())
                    hideDialogLoading()
                    onShowSaveButton(false)
                    onEnableSaveButton(false)
                }
                Status.ERROR -> {
                    ToastUtils.showErrorToast(requireActivity(), getString(R.string.anErrorOccured))
                    hideDialogLoading()
                }

            }
        })

        profileViewModel.getDocumentsLiveData.observe(viewLifecycleOwner, {
            when (it.status) {
                Status.LOADING -> showDialogLoading()
                Status.SUCCESS -> {
                    hideDialogLoading()
                    it.data?.map { document ->
                        documentAdapter?.documents?.filter { it.editDocumentType == document.imageType }
                            ?.get(0)
                            ?.apply {
                                editDocumentStatuesType = document.status
                                updatedImage = identityURL + document.url
                                if (document.status == EditDocumentStatuesEnum.Approved.value)
                                    currentImage = identityURL + document.currentUrl
                            }
                    }
                    documentAdapter?.notifyDataSetChanged()
                }
                Status.ERROR -> {
                    ToastUtils.showErrorToast(requireActivity(), getString(R.string.anErrorOccured))
                    hideDialogLoading()
                }

                else -> hideDialogLoading()

            }
        })

    }

    private fun setActions() {
        binding.toolbar.saveBtn.setOnClickListener {
            documentAdapter?.documents ?: return@setOnClickListener
            DialogHandler.showConfirmSaveDocumentsDialog(requireContext()) {
                profileViewModel.updateProfileDocuments(documentAdapter?.documents!!)
            }
        }

        binding.toolbar.ivBack.setOnClickListener {
            findNavController().popBackStack()
        }
    }


    override val layoutRes: Int
        get() = R.layout.fragment_new_cards

    override fun onResume() {
        super.onResume()
        (activity as MainActivity).showOrHideToolbarButtonsButton(false)
        (activity as MainActivity).showOrHideToolbar(false)
    }

    override fun onShowSaveButton(show: Boolean, checkOtherItems: Boolean) {
        val showSave =
            documentAdapter?.documents?.filter { it.newImageSelected != null }.isNullOrEmpty()
        if (checkOtherItems) {
            binding.toolbar.saveBtn.isVisible = !showSave
            return
        }
        if (showSave)
            onEnableSaveButton(false)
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
                editDocumentType = EditDocumentEnum.NationalityImage.value
            )
        )
        documentList.add(
            EditDocumentItem(
                title = getString(R.string.driving_liscence),
                currentImage = profilePref.getUserInfo().licenseNumberPicture,
                imageHandlerSelection = imageHandlerSelectionForDrivingLicence,
                editDocumentType = EditDocumentEnum.LicenceImage.value
            )
        )
        documentList.add(
            EditDocumentItem(
                title = getString(R.string.live_photo_with_your_id),
                currentImage = profilePref.getUserInfo().natilonalityWithProfileImage,
                imageHandlerSelection = imageHandlerSelectionForLivePhoto,
                editDocumentType = EditDocumentEnum.NatilonalityWithProfileImage.value
            )
        )
        documentList.add(
            EditDocumentItem(
                title = getString(R.string.vehicle_registration),
                currentImage = profilePref.getUserInfo().vehicleRegistrationImageURL,
                imageHandlerSelection = imageHandlerSelectionForVehicle,
                editDocumentType = EditDocumentEnum.VehicleRegistrationImage.value
            )
        )
    }

    override fun onDestroy() {
        super.onDestroy()
        (activity as MainActivity).showOrHideToolbar(true)
    }

}