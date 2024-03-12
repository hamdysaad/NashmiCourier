package com.mnasat.nashmi.courier.presentation.courierprofile

import android.content.Context
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.EditText
import androidx.appcompat.widget.AppCompatImageView
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import base.shgardi.basestructure.utils.ToastUtils
import com.bumptech.glide.Glide
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.clean.presentation.order_process.handlers.DialogHandler
import com.mnasat.nashmi.courier.databinding.FragmentUpdateVechliBinding
import com.shgardi.authentication.presentation.completeprofile.courier.step4.CourierProfileVehicleViewModel
import com.shgardi.authentication.presentation.completeprofile.courier.step4.VehicleTypeDialog
import com.shgardi.authentication.presentation.completeprofile.courier.step4.VehicleTypeEnum
import com.shgardi.basecore.data.VehicleInfoSave
import com.shgardi.basecore.data.VehicleType
import com.shgardi.basecore.presentation.bases.BaseFragment
import com.shgardi.basecore.utils.setSafeOnClickListener
import com.shgardi.imageselector.ImageHandlerSelection
import com.shgardi.imageselector.objects.ShgardiFileUtils
import com.shgardi.network.Status
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import java.io.File
import java.util.Locale

@AndroidEntryPoint

class UpdateVehicleFragment : BaseFragment<FragmentUpdateVechliBinding>(),
    UploadVehicleInterFace {

    override val layoutRes: Int
    get() = R.layout.fragment_update_vechli

    var isHeavy = false

    private var frontCarImageHandlerSelection: ImageHandlerSelection? = null
    private var backCarImageHandlerSelection: ImageHandlerSelection? = null

    private var uploadedVehicle:VehicleInfoSave? = VehicleInfoSave()
    private var imageFile:File?=null


    private val profileViewModel by viewModels<ProfileViewModel>()


    private val viewModel: CourierProfileVehicleViewModel by activityViewModels()

    override fun initUI(savedInstanceState: Bundle?) {
        binding.viewInterface = this
        observeUi()
        onSelectVehicleType()
        validate()
        setActions()
    }

    private fun observeUi() {
        binding.toolbar.tvTitle.setText(R.string.vehicle_info)
        setupImageSelectorHandlers()
        setPlateNumberHandlers()
        enableHeavyVehicle()
    }

    private fun enableHeavyVehicle() {
        binding.toggleSwitch.setOnCheckedChangeListener { _, isChecked ->
            setSelectedVehicle(null)
            this.isHeavy = isChecked
        }
    }

    private fun onSelectVehicleType() {
        lifecycleScope.launch {
            binding.selectVehicleType.root.setSafeOnClickListener {
                VehicleTypeDialog.show(childFragmentManager, isHeavy)
            }
        }

        viewModel.vehicleTypeSelected.observe(this) { vehicleType ->
            setSelectedVehicle(vehicleType)
        }

    }

    private fun setSelectedVehicle(vehicleType:VehicleType?) {
       this@UpdateVehicleFragment.uploadedVehicle =this@UpdateVehicleFragment.uploadedVehicle?.copy(
            vehicleTypeId = vehicleType?.category?.toInt(),
            isHeavy = vehicleType?.isHeavy,
        )
        profileViewModel.updateVehicleInfo(this@UpdateVehicleFragment.uploadedVehicle!!)
        if (vehicleType == null) {
            binding.selectVehicleType.vehicleIcon.visibility = View.GONE
            binding.selectVehicleType.vehicleTypeText.setText(com.shgardi.authentication.R.string.vehicle_type)
        } else {
            vehicleType.let {
                binding.selectVehicleType.vehicleIcon.visibility = View.VISIBLE
                binding.selectVehicleType.vehicleIcon.setImageResource(
                    VehicleTypeEnum.getIconResourceId(
                        vehicleType.category?.toInt()
                    )
                )
                binding.selectVehicleType.vehicleTypeText.text =
                    if (Locale.getDefault().language == "ar") {
                        vehicleType.name
                    } else {
                        vehicleType.nameEn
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
                    val keyPored =
                        requireContext().getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
                    keyPored.hideSoftInputFromWindow(currentPinView.windowToken, 0)
                }
                val plateNumber = getPlateNumber()
                this@UpdateVehicleFragment.uploadedVehicle =
                    this@UpdateVehicleFragment.uploadedVehicle?.copy(vehicleNumber = plateNumber)
                profileViewModel.updateVehicleInfo(this@UpdateVehicleFragment.uploadedVehicle!!)
            }
        }
    }
    private fun getPlateNumber(): String {
        val firstPinText = binding.firstPinView.text.toString().trim()
        val secondPinText = binding.secondPinView.text.toString().trim()
        return "$firstPinText$secondPinText"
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

    private fun onVehicleFrontImageSelected(image: File) {
        if (ShgardiFileUtils.isValidCourierRegistrationFileSize(image)) {
            changeBtnToRetake(binding.butFront)
            this@UpdateVehicleFragment.uploadedVehicle =this@UpdateVehicleFragment.uploadedVehicle?.copy(vehicleFrontImgUpload=ShgardiFileUtils.prepareCourierRegistrationImage(
                requireContext(), image
            ).also { file ->
                loadImageFile(binding.ivFrontCar, file)
            })
            profileViewModel.updateVehicleInfo(this@UpdateVehicleFragment.uploadedVehicle!!)
        } else {
            toast(getString(com.shgardi.authentication.R.string.error_message_large_image))
        }
    }

    private fun onVehicleBackImageSelected(image: File) {
        if (ShgardiFileUtils.isValidCourierRegistrationFileSize(image)) {
            changeBtnToRetake(binding.butBack)
            this@UpdateVehicleFragment.uploadedVehicle =this@UpdateVehicleFragment.uploadedVehicle?.copy(vehicleBackImgUpload= ShgardiFileUtils.prepareCourierRegistrationImage(
                requireContext(), image
            ).also { file ->
                loadImageFile(binding.ivBackCar, file)
            })
            profileViewModel.updateVehicleInfo(this@UpdateVehicleFragment.uploadedVehicle!!)
        } else {
            toast(getString(com.shgardi.authentication.R.string.error_message_large_image))
        }
    }
    private fun loadImageFile(view: AppCompatImageView, imageFile: File) {
        Glide.with(requireContext()).load(imageFile).into(view)
    }
    private fun changeBtnToRetake(button: Button) {
        button.setText(com.shgardi.authentication.R.string.retake_photo)
    }

    override fun onUploadFrontCarBtnClicked() {
        frontCarImageHandlerSelection?.openPickupImageDialog()
    }

    override fun onUploadBackCarBtnClicked() {
        backCarImageHandlerSelection?.openPickupImageDialog()
    }

    override fun setToggleButton(): Boolean =!(uploadedVehicle?.isHeavy?:false)

    private fun setActions() {
        binding.toolbar.saveBtn.setOnClickListener {
            DialogHandler.showConfirmSaveDocumentsDialog(requireContext()) {
                updateVehicleTypeInfo()
            }
        }
        binding.toolbar.ivBack.setOnClickListener {
            findNavController().popBackStack()
        }
    }

    private fun updateVehicleTypeInfo() {
        val newVehicleInfo: VehicleInfoSave? = uploadedVehicle
        lifecycleScope.launch {
            showDialogLoading()
            profileViewModel.updateCourierVehicleType(newVehicleInfo!!).collect {
                when (it.status) {
                    Status.SUCCESS -> {
                        hideDialogLoading()
                        binding.toolbar.saveBtn.visibility = View.GONE
                        binding.toolbar.saveBtn.isEnabled = false
                        DialogHandler.showDocumentsUpdateSuccessfullyDialog(requireContext())
                    }

                    Status.ERROR -> {
                        ToastUtils.showErrorToast(
                            requireActivity(),
                            getString(R.string.anErrorOccured)
                        )
                        hideDialogLoading()
                    }

                    else -> {}
                }
            }
        }
    }

    private fun validate() {
        binding.toolbar.saveBtn.visibility = View.GONE
        binding.toolbar.saveBtn.isEnabled = false

        lifecycleScope.launch {
            profileViewModel.updateVehicleInfo.collect { vehicleInfo ->
                val vehicleTypeId = vehicleInfo.vehicleTypeId
                val vehicleNumber = vehicleInfo.vehicleNumber
                val vehicleBackImgUpload = vehicleInfo.vehicleBackImgUpload
                val vehicleFrontImgUpload = vehicleInfo.vehicleFrontImgUpload
                if (vehicleTypeId != null &&
                    vehicleNumber != null &&
                    vehicleBackImgUpload != null &&
                    vehicleFrontImgUpload != null
                ) {
                    if (vehicleNumber.length == 7) {
                        binding.toolbar.saveBtn.visibility = View.VISIBLE
                        binding.toolbar.saveBtn.isEnabled = true
                    } else {
                        binding.toolbar.saveBtn.visibility = View.VISIBLE
                        binding.toolbar.saveBtn.isEnabled = false
                    }
                } else {
                    binding.toolbar.saveBtn.visibility = View.GONE
                    binding.toolbar.saveBtn.isEnabled = false
                }
            }
        }
    }


    override fun onDestroyView() {
        viewModel.updateVehicleTypeSelected(null)
        super.onDestroyView()
    }

}