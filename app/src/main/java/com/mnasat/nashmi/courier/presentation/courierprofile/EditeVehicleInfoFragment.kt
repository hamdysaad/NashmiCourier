package com.mnasat.nashmi.courier.presentation.courierprofile

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.enableSavedStateHandles
import androidx.lifecycle.lifecycleScope
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import androidx.navigation.fragment.findNavController
import app.shgardi.generalconfig.GeneralConfigSingle
import base.shgardi.basestructure.utils.ToastUtils
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.clean.presentation.order_process.handlers.DialogHandler
import com.mnasat.nashmi.courier.databinding.FragmentEditeVehicleInfoBinding
import com.mnasat.nashmi.courier.domain.models.responses.EditDocumentItem
import com.mnasat.nashmi.courier.presentation.utiles.EditDocumentEnum
import com.mnasat.nashmi.courier.presentation.utiles.EditDocumentStatuesEnum
import com.mnasat.nashmi.courier.presentation.utiles.NotificationType
import com.shgardi.authentication.presentation.completeprofile.courier.step4.CourierProfileVehicleViewModel
import com.shgardi.authentication.presentation.completeprofile.courier.step4.VehicleTypeDialog
import com.shgardi.authentication.presentation.completeprofile.courier.step4.VehicleTypeEnum
import com.shgardi.basecore.data.VehicleInfo
import com.shgardi.basecore.data.toVehicleInfo
import com.shgardi.basecore.data.utils.images.imageIdentityURL
import com.shgardi.basecore.pref.ProfilePref
import com.shgardi.basecore.presentation.bases.BaseFragment
import com.shgardi.basecore.utils.setSafeOnClickListener
import com.shgardi.imageselector.ImageHandlerSelection
import com.shgardi.network.Status
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Locale
import javax.inject.Inject

@AndroidEntryPoint
class EditeVehicleInfoFragment : BaseFragment<FragmentEditeVehicleInfoBinding>(),OnDocumentListener {

    @Inject
    lateinit var profilePref: ProfilePref
    var documentAdapter: CourierDocumentAdapter? = null
    val documentList = ArrayList<EditDocumentItem>()
    private val profileViewModel by viewModels<ProfileViewModel>()

    private val viewModel: CourierProfileVehicleViewModel by activityViewModels()

    @Inject
    lateinit var generalConfigSingle: GeneralConfigSingle
    private fun canEditDocument() = generalConfigSingle.getGeneralConfigModel().editDocuments()
    private var oldVehicleInfo:VehicleInfo?=null
    private var selectedVehicle:VehicleInfo?=null

    override val layoutRes: Int
        get() = R.layout.fragment_edite_vehicle_info

    override fun initUI(savedInstanceState: Bundle?) {
        binding.toolbar.tvTitle.setText(R.string.vehicle_info)
        observeONLiveData()
        if (canEditDocument())
            profileViewModel.getProfileDocuments()
        documentAdapter = CourierDocumentAdapter(this@EditeVehicleInfoFragment, requireContext(), this, canEditDocument())
        documentAdapter?.setDocumentsItems(documentList)
        binding.rvDocuments.adapter = documentAdapter
        setActions()
        LocalBroadcastManager.getInstance(requireContext()).registerReceiver(
            updateDocumentChangeListener,
            IntentFilter(NotificationType.COURIER_DOCUMENTS_UPDATED)
        )
        getVehicleType()
        createDocumentList()
        enableHeavyVehicle()
        onSelectVehicleType()
        editeVehicleInfo()
        setPlateNumberHandlers()
    }

    private fun observeONLiveData() {
        profileViewModel.updateDocumentsLiveData.observe(viewLifecycleOwner) {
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

                else -> {}
            }
        }

        profileViewModel.getDocumentsLiveData.observe(viewLifecycleOwner) {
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
        }
        profileViewModel.documentsChangeStatuesLiveData.observe(viewLifecycleOwner) { statues ->
            when (statues.first) {
                EditDocumentStatuesEnum.Rejected.value -> DialogHandler.showUpdateDocumentsRejectedDialog(
                    statues.second,
                    requireContext()
                )
                EditDocumentStatuesEnum.Approved.value -> DialogHandler.showUpdateDocumentsApprovedDialog(
                    requireContext()
                )
            }
        }
    }

    override fun onShowSaveButton(show: Boolean, checkOtherItems: Boolean) {
        val showSave = documentAdapter?.documents?.filter { it.newImageSelected != null }.isNullOrEmpty()
                || selectedVehicle?.vehicleTypeId == null
                || selectedVehicle?.vehicleNumber == null
                || selectedVehicle?.vehicleNumber.toString().length != 7

        if (checkOtherItems) {
            binding.toolbar.saveBtn.visibility = if (showSave) View.INVISIBLE else View.VISIBLE
            return
        }
        if (showSave) onEnableSaveButton(false)
        binding.toolbar.saveBtn.visibility = if (show) View.VISIBLE else View.INVISIBLE
    }


    override fun onEnableSaveButton(enable: Boolean) {
        binding.toolbar.saveBtn.isEnabled = enable
    }

    private fun createDocumentList() {
        val imageHandlerSelectionForDrivingLicence = ImageHandlerSelection(this)
        val imageHandlerSelectionForBackImage = ImageHandlerSelection(this)
        val imageHandlerSelectionForFrontImage = ImageHandlerSelection(this)

        documentList.add(
            EditDocumentItem(
                title = getString(R.string.front),
                currentImage = imageIdentityURL + profilePref.getUserInfo().vehicleFrontImgUpload,
                imageHandlerSelection = imageHandlerSelectionForFrontImage,
                editDocumentType = EditDocumentEnum.VehicleFrontImage.value
            )
        )

        documentList.add(
            EditDocumentItem(
                title = getString(R.string.back_car),
                currentImage = imageIdentityURL + profilePref.getUserInfo().vehicleBackImgUpload,
                imageHandlerSelection = imageHandlerSelectionForBackImage,
                editDocumentType = EditDocumentEnum.VehicleBackImage .value
            )
        )

        documentList.add(
            EditDocumentItem(
                title = getString(R.string.driving_liscence),
                currentImage = imageIdentityURL + profilePref.getUserInfo().licenseNumberPicture,
                imageHandlerSelection = imageHandlerSelectionForDrivingLicence,
                editDocumentType = EditDocumentEnum.LicenceImage.value
            )
        )

    }

    private fun setActions() {
        binding.toolbar.saveBtn.setOnClickListener {
            DialogHandler.showConfirmSaveDocumentsDialog(requireContext()) {
                updateVehicleInfo()
            }
        }

        binding.toolbar.ivBack.setOnClickListener {
            findNavController().popBackStack()
        }
    }

    private val updateDocumentChangeListener = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            profileViewModel.getProfileDocuments()
        }
    }


    private fun getVehicleType(){
        val userId = profilePref.getUserInfo().id?:return
        lifecycleScope.launch {
            val result = profileViewModel.getVehicleInfo(userId).first()
            when (result.status) {
                Status.LOADING->showDialogLoading()
                Status.SUCCESS -> {
                    hideDialogLoading()
                    this@EditeVehicleInfoFragment.oldVehicleInfo = result.data

                    setVehicleInfoUi(oldVehicleInfo!!)

                    this@EditeVehicleInfoFragment.selectedVehicle = oldVehicleInfo

                    setSelectedVehicle(oldVehicleInfo)
                }
                else -> {
                    toast(result.message)
                }
            }
        }
    }

    private fun setVehicleInfoUi(vehicleInfo: VehicleInfo){
        binding.vehicleTypeText.text =
            if (Locale.getDefault().language == "ar") {
                (vehicleInfo.vehicleTypeInfo?.name!!)
            } else {
                (vehicleInfo.vehicleTypeInfo?.nameEn!!)
            }
        binding.vehicleIcon.setImageResource(VehicleTypeEnum.getIconResourceId(vehicleInfo.vehicleTypeId))

        val (digits, nonDigits) = extractDigitsAndNonDigits(vehicleInfo.vehicleNumber?:"")
        binding.firstPinView.setText(digits)
        binding.secondPinView.setText(nonDigits)
        binding.toggleSwitch.isChecked= vehicleInfo.isHeavy?:false
    }
    private fun extractDigitsAndNonDigits(input: String): Pair<String, String> {
        val digitRegex = Regex("\\d+")
        val nonDigitRegex = Regex("\\D+")

        val digits = digitRegex.findAll(input).joinToString(", ") { it.value }
        val nonDigits = nonDigitRegex.findAll(input).joinToString(", ") { it.value }

        return Pair(digits, nonDigits)
    }
    private fun editeVehicleInfo(){
        binding.ivEditVehicleTypeCard.setOnClickListener{
            enableVehicleTypeCard()
        }
        binding.selectVehicleType.root.setSafeOnClickListener {
            VehicleTypeDialog.show(childFragmentManager, selectedVehicle?.isHeavy?:false)
        }

        binding.firstPinView.isEnabled = false

        binding.ivEditVehiclePlateCard.setOnClickListener{
            enableVehiclePlateCard()
        }
    }
    private fun enableVehicleTypeCard() {
        binding.ivEditVehicleTypeCard.visibility = View.GONE
        binding.selectVehicleType.root.visibility = View.VISIBLE
        binding.toggleSwitch.visibility = View.VISIBLE
        binding.vehicleType.visibility = View.GONE
    }

    private fun disableVehicleTypeCard() {
        binding.ivEditVehicleTypeCard.visibility = View.VISIBLE
        binding.selectVehicleType.root.visibility = View.GONE
        binding.toggleSwitch.visibility = View.GONE
        binding.vehicleType.visibility = View.VISIBLE
    }

    private fun enableVehiclePlateCard() {
        binding.ivEditVehiclePlateCard.visibility = View.GONE
        binding.ivVehiclePlate.setTextColor(resources.getColor(R.color.subtitle))
        binding.ivVehiclePlate.textSize = 12f
        binding.firstPinView.isEnabled = true
        binding.firstPinView.requestFocus()
    }

    private fun disableVehiclePlateCard() {
        binding.ivEditVehiclePlateCard.visibility = View.VISIBLE
        binding.ivVehiclePlate.setTextColor(resources.getColor(R.color.very_dark_grey))
        binding.ivVehiclePlate.textSize = 18f
         binding.firstPinView.isEnabled = false
    }

    private fun enableHeavyVehicle() {
        binding.toggleSwitch.setOnCheckedChangeListener { _, isChecked ->
            setSelectedVehicle(null)
            this.selectedVehicle = this.oldVehicleInfo?.copy(isHeavy =isChecked)
        }
    }
    private fun onSelectVehicleType() {
        lifecycleScope.launch {
            binding.selectVehicleType.root.setSafeOnClickListener {
                VehicleTypeDialog.show(childFragmentManager, selectedVehicle?.isHeavy?:false)
            }
        }
        viewModel.vehicleTypeSelected.observe(this) { vehicleType ->
            setSelectedVehicle(vehicleType?.toVehicleInfo())
        }
    }
    private fun setSelectedVehicle(vehicleType: VehicleInfo?) {
        this.selectedVehicle = this.selectedVehicle?.copy(
            vehicleTypeId = vehicleType?.vehicleTypeId,
            isHeavy = vehicleType?.isHeavy,
            vehicleTypeInfo = vehicleType?.vehicleTypeInfo
        )
        if (vehicleType == null) {
            binding.selectVehicleType.vehicleIcon.visibility = View.GONE
            binding.selectVehicleType.vehicleTypeText.setText(com.shgardi.authentication.R.string.vehicle_type)
            onEnableSaveButton(false)
        } else {
            vehicleType.let {
                binding.selectVehicleType.vehicleIcon.visibility = View.VISIBLE
                binding.selectVehicleType.vehicleIcon.setImageResource(
                    VehicleTypeEnum.getIconResourceId(
                        vehicleType.vehicleTypeId
                    )
                )
                binding.selectVehicleType.vehicleTypeText.text =
                    if (Locale.getDefault().language == "ar") {
                        vehicleType.vehicleTypeInfo?.name
                    } else {
                        vehicleType.vehicleTypeInfo?.nameEn
                    }
                if (selectedVehicle?.vehicleTypeId != oldVehicleInfo?.vehicleTypeId) {
                    onShowSaveButton(true)
                    onEnableSaveButton(true)
                }
            }
        }
    }
    private fun setPlateNumberHandlers() {
        binding.firstPinView.addTextChangedListener(
            createPinTextWatcher(
                binding.firstPinView, binding.secondPinView, true
            )
        )
        binding.secondPinView.addTextChangedListener(
            createPinTextWatcher(
                binding.secondPinView, null, false
            )
        )
    }

    private fun createPinTextWatcher(
        currentPinView: EditText,
        nextPinView: EditText?,
        isFirstPin: Boolean
    ): TextWatcher {
        return object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

            override fun afterTextChanged(s: Editable?) {
                val trimmedText = s.toString().trim()

                if (trimmedText.length == 4) {
                    nextPinView?.requestFocus()
                } else if (trimmedText.isEmpty()) {
                    val prevPinView =
                        if (currentPinView == binding.secondPinView) binding.firstPinView else null
                    prevPinView?.requestFocus()
                }
                if (!isFirstPin && trimmedText.length == 3) {
                    val keyPored = requireContext().getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
                    keyPored.hideSoftInputFromWindow(currentPinView.windowToken, 0)
                }
                if (binding.firstPinView.text?.length == 4 && binding.secondPinView.text?.length == 3) {
                    val plateNumber = getPlateNumber()
                    if(plateNumber.length == 7) {
                        updateVehiclePlateNumber(plateNumber)
                    }
                }
            }
        }
    }
    private fun getPlateNumber(): String {
        val firstPinText = binding.firstPinView.text.toString().trim()
        val secondPinText = binding.secondPinView.text.toString().trim()
        return "$firstPinText$secondPinText"
    }
    private fun updateVehiclePlateNumber(plateNumber: String) {
        if (plateNumber == this.oldVehicleInfo?.vehicleNumber) {
            return
        } else {
            this.selectedVehicle = this.selectedVehicle?.copy(vehicleNumber = plateNumber)
            onShowSaveButton(true)
            onEnableSaveButton(true)
        }
    }
    private fun updateVehicleInfo() {
        showDialogLoading()
        val list = documentAdapter?.documents ?: return

        val hasNewImages = list.any { it.newImageSelected != null }
        val vehicleTypeChanged = selectedVehicle?.vehicleTypeId != oldVehicleInfo?.vehicleTypeId
        val vehicleNumberChanged = selectedVehicle?.vehicleNumber != oldVehicleInfo?.vehicleNumber
        val noNewImagesSelected = list.none { it.newImageSelected != null }

        if (hasNewImages && (vehicleTypeChanged || vehicleNumberChanged)) {
            lifecycleScope.launch {
                profileViewModel.updateCourierVehicleType(selectedVehicle!!).collect {
                    when (it.status) {
                        Status.SUCCESS -> {
                            profileViewModel.updateProfileDocuments(list)
                            setVehicleInfoUi(selectedVehicle!!)
                            disableVehicleTypeCard()
                            disableVehiclePlateCard()
                        }

                        Status.ERROR -> {
                            ToastUtils.showErrorToast(
                                requireActivity(), getString(R.string.anErrorOccured)
                            )
                            profileViewModel.updateProfileDocuments(list)
                        }

                        else -> {}
                    }
                }
            }
        } else if ((vehicleTypeChanged || vehicleNumberChanged) && noNewImagesSelected) {
            lifecycleScope.launch {
                profileViewModel.updateCourierVehicleType(selectedVehicle!!).collect {
                    when (it.status) {
                        Status.SUCCESS -> {
                            hideDialogLoading()
                            DialogHandler.showDocumentsUpdateSuccessfullyDialog(requireContext())
                            onShowSaveButton(false)
                            onEnableSaveButton(false)
                            setVehicleInfoUi(selectedVehicle!!)
                            disableVehicleTypeCard()
                            disableVehiclePlateCard()
                        }

                        Status.ERROR -> {
                            ToastUtils.showErrorToast(
                                requireActivity(), getString(R.string.anErrorOccured)
                            )
                            profileViewModel.updateProfileDocuments(list)
                        }

                        else -> {}
                    }
                }
            }
        } else if ((!vehicleTypeChanged || !vehicleNumberChanged) && hasNewImages) {
            profileViewModel.updateProfileDocuments(list)

        }

    }

    override fun onDestroy() {
        super.onDestroy()
        LocalBroadcastManager
            .getInstance(requireContext())
            .unregisterReceiver(updateDocumentChangeListener)
    }

    private fun clearRequestFiles() {
        documentAdapter?.documents?.map {
            if (it.newImageSelected != null)
                it.newImageSelected = null
        }
    }

}