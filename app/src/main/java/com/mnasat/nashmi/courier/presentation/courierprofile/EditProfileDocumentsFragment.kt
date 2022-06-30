package com.mnasat.nashmi.courier.presentation.courierprofile

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import android.view.View
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import androidx.navigation.fragment.findNavController
import base.shgardi.basestructure.base.BaseFragment
import base.shgardi.basestructure.base.authentication.ProfilePref
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.image_url.imageIdentityURL
import base.shgardi.basestructure.utils.ImageHandlerSelection
import base.shgardi.basestructure.utils.ToastUtils
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.clean.presentation.order_process.handlers.DialogHandler
import com.mnasat.nashmi.courier.databinding.FragmentEditDocumentsBinding
import com.mnasat.nashmi.courier.domain.models.responses.EditDocumentItem
import com.mnasat.nashmi.courier.domain.models.responses.GeneralConfig
import com.mnasat.nashmi.courier.presentation.MainActivity
import com.mnasat.nashmi.courier.presentation.utiles.EditDocumentEnum
import com.mnasat.nashmi.courier.presentation.utiles.EditDocumentStatuesEnum
import com.mnasat.nashmi.courier.presentation.utiles.NotificationType
import com.mnasat.nashmi.courier.presentation.utiles.identityURL
import org.koin.android.ext.android.inject
import org.koin.androidx.viewmodel.ext.android.viewModel

class EditProfileDocumentsFragment : BaseFragment<FragmentEditDocumentsBinding>(),
    OnDocumentListener {

    val profilePref by inject<ProfilePref>()
    var documentAdapter: CourierDocumentAdapter? = null
    val documentList = ArrayList<EditDocumentItem>()
    private val profileViewModel by viewModel<ProfileViewModel>()
    lateinit var imageHandlerSelection: ImageHandlerSelection
    val canEditDocument = GeneralConfig.instance?.editDocuments ?: true
    override fun initUI(savedInstanceState: Bundle?) {

        createDocumentList()
        if (canEditDocument)
            profileViewModel.getProfileDocuments()

        documentAdapter = CourierDocumentAdapter(this, requireContext(), this,canEditDocument)
        documentAdapter?.setDocumentsItems(documentList)
        binding.rvDocuments.adapter = documentAdapter
        setActions()
        observeONLiveData()
        LocalBroadcastManager.getInstance(requireContext()).registerReceiver(
            updateDocumentChangeListener,
            IntentFilter(NotificationType.COURIER_DOCUMENTS_UPDATED)
        )

    }

    private fun observeONLiveData() {

        profileViewModel.updateDocumentsLiveData.observe(viewLifecycleOwner, {
            when (it.status) {
                Status.LOADING -> showDialogLoading()
                Status.SUCCESS -> {
                    DialogHandler.showDocumentsUpdateSuccessfullyDialog(requireContext())
                    hideDialogLoading()
                    onShowSaveButton(false)
                    onEnableSaveButton(false)
                    clearRequestFiles()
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
                            .takeIf { it?.isNotEmpty() ?: false }
                            ?.get(0)
                            ?.apply {
                                editDocumentStatuesType = document.status
                                updatedImage = imageIdentityURL + document.url
                                if (document.status == EditDocumentStatuesEnum.Approved.value)
                                    currentImage = imageIdentityURL + document.currentUrl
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

        profileViewModel.documentsChangeStatuesLiveData.observe(viewLifecycleOwner, { statues ->
            when (statues.first) {
                EditDocumentStatuesEnum.Rejected.value -> DialogHandler.showUpdateDocumentsRejectedDialog(
                    statues.second,
                    requireContext()
                )
                EditDocumentStatuesEnum.Approved.value -> DialogHandler.showUpdateDocumentsApprovedDialog(
                    requireContext()
                )
            }
        })
    }

    private fun clearRequestFiles() {
        documentAdapter?.documents?.map {
            if (it.newImageSelected!=null)
                it.newImageSelected = null
        }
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
        get() = R.layout.fragment_edit_documents

    override fun onShowSaveButton(show: Boolean, checkOtherItems: Boolean) {
        val showSave =
            documentAdapter?.documents?.filter { it.newImageSelected != null }.isNullOrEmpty()
        if (checkOtherItems) {
            binding.toolbar.saveBtn.visibility = if (showSave) View.INVISIBLE else View.VISIBLE
            return
        }
        if (showSave)
            onEnableSaveButton(false)
        binding.toolbar.saveBtn.visibility = if (show) View.VISIBLE else View.INVISIBLE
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
                currentImage = imageIdentityURL + profilePref.getUserInfo().nationalIdImageUrl,
                imageHandlerSelection = imageHandlerSelectionForIdCard,
                editDocumentType = EditDocumentEnum.NationalityImage.value
            )
        )
        documentList.add(
            EditDocumentItem(
                title = getString(R.string.driving_liscence),
                currentImage = imageIdentityURL +  profilePref.getUserInfo().licenseNumberPicture,
                imageHandlerSelection = imageHandlerSelectionForDrivingLicence,
                editDocumentType = EditDocumentEnum.LicenceImage.value
            )
        )
        documentList.add(
            EditDocumentItem(
                title = getString(R.string.live_photo_with_your_id),
                currentImage = imageIdentityURL +  profilePref.getUserInfo().natilonalityWithProfileImage,
                imageHandlerSelection = imageHandlerSelectionForLivePhoto,
                editDocumentType = EditDocumentEnum.NatilonalityWithProfileImage.value
            )
        )
        documentList.add(
            EditDocumentItem(
                title = getString(R.string.vehicle_registration),
                currentImage = imageIdentityURL +  profilePref.getUserInfo().vehicleRegistrationImageURL,
                imageHandlerSelection = imageHandlerSelectionForVehicle,
                editDocumentType = EditDocumentEnum.VehicleRegistrationImage.value
            )
        )
    }

    override fun onDestroy() {
        super.onDestroy()
        LocalBroadcastManager
            .getInstance(requireContext())
            .unregisterReceiver(updateDocumentChangeListener)
    }

    private val updateDocumentChangeListener = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            profileViewModel.getProfileDocuments()
        }
    }

}