package base.shgardi.basestructure.presentation.authentication.completeprofile.courier.step1

import android.os.Bundle
import androidx.activity.OnBackPressedCallback
import androidx.annotation.StringRes
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import base.shgardi.basestructure.R
import base.shgardi.basestructure.app_base.GENDER_FEMALE
import base.shgardi.basestructure.app_base.GENDER_MALE
import base.shgardi.basestructure.base.authentication.completeProfile.dialog.SelectGenderDialog
import base.shgardi.basestructure.databinding.FragmentCourierCompleteBasicInfoBinding
import base.shgardi.basestructure.presentation.authentication.LoginAndSignupActivity
import base.shgardi.basestructure.presentation.authentication.completeprofile.courier.CourierCompleteProfileStepsBaseFragment
import base.shgardi.basestructure.presentation.authentication.completeprofile.courier.step1.nationaliddialog.NationalIdAvailabilityDialog
import base.shgardi.basestructure.presentation.authentication.completeprofile.courier.step1.regionsdialog.SelectRegionDialog
import base.shgardi.basestructure.utils.ClickUtils
import base.shgardi.basestructure.utils.FileUtils
import base.shgardi.basestructure.utils.ImageHandlerSelection
import base.shgardi.basestructure.utils.isInternetConnected
import com.bumptech.glide.Glide
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.io.File

@AndroidEntryPoint
class CourierCompleteBasicInfoFragment :
    CourierCompleteProfileStepsBaseFragment<FragmentCourierCompleteBasicInfoBinding>(),
    CourierCompleteBasicInfoInterface {

    override val layoutRes: Int
        get() = R.layout.fragment_courier_complete_basic_info

    override val step: Int
        get() = 0

    private val viewModel: CourierCompleteBasicInfoViewModel by viewModels()
    private var profilePictureHandler: ImageHandlerSelection? = null

    override fun initUI(savedInstanceState: Bundle?) {
        binding.viewInterface = this
        binding.viewModel = viewModel

        checkCachedRequest()
        observeRequestChanges()
        observeUiState()
        observeEvents()
        initImageSelectorHandlers()
        disableBackBtn()
    }

    private fun disableBackBtn() {
        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, object :
            OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                toast(getString(R.string.please_complete_your_profile))
            }
        })
    }

    private fun initImageSelectorHandlers() {
        profilePictureHandler = ImageHandlerSelection(
            fragment = this,
            onImageSelectedCallback = {
                onProfileImageSelected(it?.file ?: return@ImageHandlerSelection)
            }
        )
    }

    private fun onProfileImageSelected(image: File) {
        if (FileUtils.isValidCourierRegistrationFileSize(image)) {
            viewModel.setProfilePicture(
                FileUtils.prepareCourierRegistrationImage(
                    requireContext(),
                    image
                ).also { file ->
                    Glide.with(requireContext()).load(file).into(binding.ivProfilePicture)
                }
            )
        } else {
            toast(getString(R.string.error_message_large_image))
        }
    }

    private fun checkCachedRequest() {
        completeProfileViewModel.getFirstStepIfCached { request ->
            viewModel.setRequest(request)

            binding.etFullName.setText(request.fullName)
            binding.etEmail.setText(request.email)
            binding.etIdNumber.setText(request.nationalId)

            request.profilePicture?.let { file ->
                Glide.with(requireContext()).load(file).into(binding.ivProfilePicture)
            }
        }
    }

    private fun observeRequestChanges() {
        viewModel.request.observe(viewLifecycleOwner) {
            it?.let { request ->
                binding.tvGenderType.setText(getGenderLocalizedGender(request.gender))
                val regionText =
                    if (request.area != null && request.city != null)
                        "${requireContext().getString(R.string.ksa)}, ${request.area!!.name}, ${request.city!!.name}"
                    else getString(R.string.select)
                binding.tvRegion.text = regionText
            }
        }
    }

    @StringRes
    private fun getGenderLocalizedGender(gender: String?): Int {
        return if (gender.isNullOrEmpty())
            R.string.select
        else if (gender == GENDER_MALE) R.string.male else R.string.female
    }

    private fun observeEvents() {
        viewModel.event.observe(viewLifecycleOwner) {
            it?.getContentIfNotHandled()?.let { event ->
                when (event) {
                    is CourierCompleteBasicInfoEvent.ShowIdNotAvailible -> {
                        NationalIdAvailabilityDialog.showDialog(
                            requireContext(),
                            event.encryptedPhoneNumber
                        ) {

                            if (requireActivity() is LoginAndSignupActivity) {
                                //If we are registering new user
                                requireMainNavController().popBackStack(R.id.verifyAccount, false)
                            } else {
                                //If we are updating current user profile then, ignore
                            }
                        }
                    }

                    is CourierCompleteBasicInfoEvent.GoToNextStep -> {
                        completeProfileViewModel.setFirstStepRequest(event.request)
                        findNavController().navigate(CourierCompleteBasicInfoFragmentDirections.actionCourierCompleteBasicInfoFragmentToCourierIdentityCardsFragment())
                    }
                    CourierCompleteBasicInfoEvent.InvalidEmail -> binding.etEmail.requestFocus()
                    CourierCompleteBasicInfoEvent.InvalidName -> binding.etFullName.requestFocus()
                    CourierCompleteBasicInfoEvent.InvalidNationalID -> binding.etIdNumber.requestFocus()
                }
            }
        }
    }

    private fun observeUiState() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.state.map { it.isLoading }
                    .distinctUntilChanged().collect {
                        if (it) showDialogLoading()
                        else hideDialogLoading()
                    }
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.state.collectLatest {
                    if (it.isError) {
                        it.errorMessage?.let { msg -> toast(msg) }
                            ?: toast(getString(it.errorResId))
                    }
                }
            }
        }
    }


    override fun onProfilePictureClicked() {
        profilePictureHandler?.openPickupImageDialog()
    }

    override fun onSelectGenderClicked() {
        ClickUtils.canClick {
            SelectGenderDialog.showDialog(
                requireContext(),
                object : SelectGenderDialog.GenderSelectionListener {
                    override fun onChooseMale() {
                        viewModel.setSelectedGender(GENDER_MALE)
                    }

                    override fun onChooseFemale() {
                        viewModel.setSelectedGender(GENDER_FEMALE)
                    }
                },
                viewModel.getSelectedGender()
            )
        }
    }

    override fun onSelectRegionClicked() {
        ClickUtils.canClick {
            viewModel.getRegions { it ->
                if (it.isNotEmpty()) {
                    SelectRegionDialog.showDialog(requireContext(), it) {
                        viewModel.setSelectedAreaAndCity(
                            it.first,
                            it.second
                        )
                    }
                } else {
                    toast(getString(R.string.anErrorOccured))
                }
            }
        }
    }

    override fun onBtnNextClicked() {
        ClickUtils.canClick {
            if (!isInternetConnected(requireContext())) {
                toast(getString(R.string.no_internet_connection))
                return@canClick
            }
            viewModel.next()
        }
    }

}