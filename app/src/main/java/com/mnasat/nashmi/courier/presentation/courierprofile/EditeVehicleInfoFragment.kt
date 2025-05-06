package com.mnasat.nashmi.courier.presentation.courierprofile

import android.content.Context
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.widget.AppCompatImageView
import androidx.constraintlayout.widget.Group
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.enableSavedStateHandles
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import base.coreresource.BaseColors
import base.coreresource.BaseStrings
import base.shgardi.basestructure.utils.ToastUtils
import com.bumptech.glide.Glide
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.clean.presentation.order_process.handlers.DialogHandler
import com.mnasat.nashmi.courier.databinding.FragmentEditeVehicleInfoBinding
import com.mnasat.nashmi.courier.presentation.utiles.setImage
import com.shgardi.authentication.presentation.completeprofile.courier.step4.CourierProfileVehicleViewModel
import com.shgardi.authentication.presentation.completeprofile.courier.step4.VehicleTypeDialog
import com.shgardi.authentication.presentation.completeprofile.courier.step4.VehicleTypeEnum
import com.shgardi.basecore.data.VehicleInfo
import com.shgardi.basecore.data.VehicleInfoSave
import com.shgardi.basecore.data.toVehicleInfo
import com.shgardi.basecore.data.utils.images.imageIdentityURL
import com.shgardi.basecore.pref.ProfilePref
import com.shgardi.basecore.presentation.bases.BaseFragment
import com.shgardi.basecore.utils.setSafeOnClickListener
import com.shgardi.imageselector.ImageHandlerSelection
import com.shgardi.imageselector.objects.ShgardiFileUtils
import com.shgardi.network.Status
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.io.File
import java.util.Locale
import javax.inject.Inject

@AndroidEntryPoint
class EditeVehicleInfoFragment : BaseFragment<FragmentEditeVehicleInfoBinding>(),OnDocumentListener {

    @Inject
    lateinit var profilePref: ProfilePref
    private val profileViewModel by viewModels<ProfileViewModel>()

    private val viewModel: CourierProfileVehicleViewModel by activityViewModels()

    private var oldVehicleInfo:VehicleInfo?=null
    private var editeVehicle=VehicleInfoSave()
    private var frontCarImageHandlerSelection: ImageHandlerSelection? = null
    private var backCarImageHandlerSelection: ImageHandlerSelection? = null

    override val layoutRes: Int
        get() = R.layout.fragment_edite_vehicle_info

    override fun initUI(savedInstanceState: Bundle?) {
        binding.lifecycleOwner = viewLifecycleOwner
        binding.toolbar.tvTitle.setText(R.string.vehicle_info)
        setActions()
        getVehicleType()
        enableHeavyVehicle()
        onSelectVehicleType()
        editeVehicleInfo()
        setPlateNumberHandlers()
        setupImageSelectorHandlers()
        clearImage()
        updateVehiclePlateNumber()
    }
    override fun onShowSaveButton(show: Boolean, checkOtherItems: Boolean) {
        binding.toolbar.saveBtn.visibility = if (show) View.VISIBLE else View.INVISIBLE
    }

    override fun onEnableSaveButton(enable: Boolean) {
        binding.toolbar.saveBtn.isEnabled = enable
    }

    private fun setActions() {
        binding.toolbar.saveBtn.setOnClickListener {
            DialogHandler.showConfirmSaveVehicleDialog(requireContext()) {
                updateVehicleInfo()
            }
        }

        binding.toolbar.ivBack.setOnClickListener {
            findNavController().popBackStack()
        }
    }

    private fun getVehicleType(){
        showDialogLoading()
        val userId = profilePref.getUserInfo().id?:return
        lifecycleScope.launch {
            val result = profileViewModel.getVehicleInfo(userId).first()
            when (result.status) {
                Status.SUCCESS -> {
                    hideDialogLoading()
                    this@EditeVehicleInfoFragment.oldVehicleInfo = result.data
                    setVehicleInfoUi(oldVehicleInfo!!)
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

        setImage(
            imageIdentityURL + vehicleInfo.frontImage,
            binding.vehiclePhoto.ivFrontCar,
            requireContext(),
            R.drawable.empty_document_placeholder
        )
        setImage(
            imageIdentityURL + vehicleInfo.backImage,
            binding.vehiclePhoto.ivBackCar,
            requireContext(),
            R.drawable.empty_document_placeholder
        )

        binding.vehiclePhoto.ivEditedFrontCard.setSafeOnClickListener {
            frontCarImageHandlerSelection?.openPickupImageDialog()
        }

        binding.vehiclePhoto.ivEditedBackCard.setSafeOnClickListener {
            backCarImageHandlerSelection?.openPickupImageDialog()
        }
    }

    private fun extractDigitsAndNonDigits(input: String): Pair<String, String> {
        val digitRegex = Regex("\\d+")
        val nonDigitRegex = Regex("\\D+")

        val digits = digitRegex.findAll(input).joinToString(", ") { it.value }
        val nonDigits = nonDigitRegex.findAll(input).joinToString(", ") { it.value }

        return Pair(digits, nonDigits)
    }
    private fun editeVehicleInfo() {
        disableVehicleTypeCard()
        binding.ivEditVehicleTypeCard.setOnClickListener {
            enableVehicleTypeCard()
        }
        binding.selectVehicleType.root.setSafeOnClickListener {
            VehicleTypeDialog.show(childFragmentManager, editeVehicle.isHeavy ?: false)
        }
        disableVehiclePlateCard()
        binding.ivEditVehiclePlateCard.setOnClickListener {
            enableVehiclePlateCard()
        }
        val frontGroup = binding.vehiclePhoto.frontUpdateGroup
        val editeFrontPin = binding.vehiclePhoto.ivEditFrontCard
        val backGroup = binding.vehiclePhoto.backUpdateGroup
        val editeBackPin = binding.vehiclePhoto.ivEditBackCard

        disableEditedImage(frontGroup, editeFrontPin)
        editeFrontPin.setOnClickListener {
            enableEditedImage(frontGroup, editeFrontPin)
        }

        disableEditedImage(backGroup, editeBackPin)
        editeBackPin.setOnClickListener {
            enableEditedImage(backGroup, editeBackPin)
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
        binding.ivVehiclePlate.setTextColor(resources.getColor(BaseColors.subtitle))
        binding.ivVehiclePlate.textSize = 12f
        binding.firstPinView.isEnabled = true
        binding.secondPinView.isEnabled = true
        binding.firstPinView.requestFocus()
        binding.secondPinView.requestFocus()
    }

    private fun disableVehiclePlateCard() {
        binding.ivEditVehiclePlateCard.visibility = View.VISIBLE
        binding.ivVehiclePlate.setTextColor(resources.getColor(BaseColors.very_dark_grey))
        binding.ivVehiclePlate.textSize = 18f
        binding.firstPinView.isEnabled = false
        binding.secondPinView.isEnabled = false
    }
    private fun enableEditedImage(group: Group, editeBin:View) {
        group.visibility = View.VISIBLE
        editeBin.visibility = View.GONE
    }
    private fun disableEditedAllImage() {
        with(binding.vehiclePhoto) {
            frontUpdateGroup.visibility = View.GONE
            ivEditFrontCard.visibility = View.VISIBLE
            backUpdateGroup.visibility = View.GONE
            ivEditBackCard.visibility = View.VISIBLE
            closeFrontEdit.visibility = View.GONE
            closeBackEdit.visibility = View.GONE
        }
    }
    private fun disableEditedImage(group: Group, editeBin:View) {
        group.visibility = View.GONE
        editeBin.visibility = View.VISIBLE
    }
    private fun enableHeavyVehicle() {
        binding.toggleSwitch.setOnCheckedChangeListener { _, isChecked ->
            setSelectedVehicle(null)
            this.editeVehicle = this.editeVehicle.copy(isHeavy =isChecked)
        }
    }
    private fun onSelectVehicleType() {
        lifecycleScope.launch {
            binding.selectVehicleType.root.setSafeOnClickListener {
                VehicleTypeDialog.show(childFragmentManager, editeVehicle.isHeavy?:false)
            }
        }
        viewModel.vehicleTypeSelected.observe(this) { vehicleType ->
            setSelectedVehicle(vehicleType?.toVehicleInfo())
        }
    }
    private fun setSelectedVehicle(vehicleType: VehicleInfo?) {
        this.editeVehicle = this.editeVehicle.copy(
            vehicleTypeId = vehicleType?.vehicleTypeId,
            isHeavy = vehicleType?.isHeavy,
        )
        if (vehicleType == null) {
            binding.selectVehicleType.vehicleIcon.visibility = View.GONE
            binding.selectVehicleType.vehicleTypeText.setText(BaseStrings.vehicle_type)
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
                if (editeVehicle.vehicleTypeId != oldVehicleInfo?.vehicleTypeId) {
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
                val plateNumber = getPlateNumber()
               profileViewModel.updateVehiclePlateNumber(plateNumber)
            }
        }
    }
    private fun getPlateNumber(): String {
        val firstPinText = binding.firstPinView.text.toString().trim()
        val secondPinText = binding.secondPinView.text.toString().trim()
        return "$firstPinText$secondPinText"
    }
    private fun updateVehiclePlateNumber() {
        lifecycleScope.launch {
            profileViewModel.vehiclePlateNumber.collect{
                if (it == this@EditeVehicleInfoFragment.oldVehicleInfo?.vehicleNumber) {
                    return@collect
                } else if (it.length!=7){
                    onEnableSaveButton(false)
                }else {
                    onShowSaveButton(true)
                    onEnableSaveButton(true)
                    this@EditeVehicleInfoFragment.editeVehicle =
                        this@EditeVehicleInfoFragment.editeVehicle.copy(vehicleNumber = it)
                }
            }
        }
    }

    private fun updateVehicleInfo() {
        showDialogLoading()
            lifecycleScope.launch {
                profileViewModel.updateCourierVehicleType(editeVehicle).collect {
                    when (it.status) {
                        Status.SUCCESS -> {
                            onShowSaveButton(false)
                            onEnableSaveButton(false)
                            disableVehicleTypeCard()
                            disableVehiclePlateCard()
                            disableEditedAllImage()
                            getVehicleType()
                            hideDialogLoading()
                        }

                        Status.ERROR -> {
                            ToastUtils.showErrorToast(
                                requireActivity(), getString(R.string.anErrorOccured)
                            )
                        }

                        else -> {}
                    }
                }
            }
        }
    private fun setupImageSelectorHandlers() {
        frontCarImageHandlerSelection =
            ImageHandlerSelection(fragment = this, onImageSelectedCallback = {
                onVehicleFrontImageSelected(it?.file ?: return@ImageHandlerSelection)
            })

        backCarImageHandlerSelection =
            ImageHandlerSelection(fragment = this, onImageSelectedCallback = {
                onVehicleBackImageSelected(it?.file ?: return@ImageHandlerSelection)
            })
    }

    private fun onVehicleFrontImageSelected(image: File?) {
        onVehicleImageSelected(
            image,
            binding.vehiclePhoto.updateFrontText,
            binding.vehiclePhoto.ivEditedFrontCard,
            binding.vehiclePhoto.closeFrontEdit,
            binding.vehiclePhoto.ivCameraEditedFrontCard
        )
    }

    private fun onVehicleBackImageSelected(image: File?) {
        onVehicleImageSelected(
            image,
            binding.vehiclePhoto.updateBackText,
            binding.vehiclePhoto.ivEditedBackCard,
            binding.vehiclePhoto.closeBackEdit,
            binding.vehiclePhoto.ivCameraEditedBackCard
        )
    }
    private fun onVehicleImageSelected(image: File?, updateTextButton: TextView, imageView: AppCompatImageView, closeView: View, cameraImage:ImageView) {
        image?.let {
            if (ShgardiFileUtils.isValidCourierRegistrationFileSize(it)) {
              updateTextButton.setText(R.string.retake_photo)
                onShowSaveButton(true)
                onEnableSaveButton(true)
                updateVehicleImage(it, imageView)
                cameraImage.visibility =View.GONE
                closeView.visibility = View.VISIBLE

                return
            }
        }
        toast(getString(BaseStrings.error_message_large_image))
    }
    private fun updateVehicleImage(image: File, imageView: AppCompatImageView) {
        val preparedImage = ShgardiFileUtils.prepareCourierRegistrationImage(requireContext(), image)
        loadImageFile(imageView, preparedImage)
        if (imageView == binding.vehiclePhoto.ivEditedFrontCard) {
            this@EditeVehicleInfoFragment.editeVehicle =
                this@EditeVehicleInfoFragment.editeVehicle.copy(vehicleFrontImgUpload = preparedImage)
        } else {
            this@EditeVehicleInfoFragment.editeVehicle =
                this@EditeVehicleInfoFragment.editeVehicle.copy(vehicleBackImgUpload = preparedImage)
        }
    }
    private fun loadImageFile(view: AppCompatImageView, imageFile: File) {
        Glide.with(requireContext()).load(imageFile).into(view)
    }

    private fun clearImage() {
        with(binding.vehiclePhoto) {
            closeFrontEdit.setSafeOnClickListener {
                clearVehicleImage(
                    ivEditedFrontCard,
                    frontUpdateGroup,
                    ivEditFrontCard,
                    closeFrontEdit,
                    ivCameraEditedFrontCard,
                    updateFrontText
                )
            }
            closeBackEdit.setSafeOnClickListener {
                clearVehicleImage(
                    ivEditedBackCard,
                    backUpdateGroup,
                    ivEditBackCard,
                    closeBackEdit,
                    ivCameraEditedBackCard,
                    updateBackText
                )
            }
        }
    }

    private fun clearVehicleImage(
        imageView: AppCompatImageView,
        updateGroup: Group,
        editImageView: ImageView,
        closeView: View,
        cameraImage:ImageView,
        updateText:TextView
    ) {
        this@EditeVehicleInfoFragment.editeVehicle = this@EditeVehicleInfoFragment.editeVehicle.copy(
            vehicleFrontImgUpload = if (imageView == binding.vehiclePhoto.ivEditedFrontCard) null else editeVehicle.vehicleFrontImgUpload,
            vehicleBackImgUpload = if (imageView == binding.vehiclePhoto.ivEditedBackCard) null else editeVehicle.vehicleBackImgUpload
        )
        disableEditedImage(updateGroup,editImageView)
        cameraImage.visibility =View.VISIBLE
        imageView.setImageResource(R.drawable.gray1_border_bg)
        closeView.visibility = View.GONE
        updateText.setText(R.string.upload)
        onEnableSaveButton(true)
        onShowSaveButton(false)
    }
}