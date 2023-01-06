package base.shgardi.basestructure.presentation.authentication.completeprofile.user

import android.os.Bundle
import androidx.activity.OnBackPressedCallback
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import base.shgardi.basestructure.R
import base.shgardi.basestructure.app_base.GENDER_FEMALE
import base.shgardi.basestructure.app_base.GENDER_MALE
import base.shgardi.basestructure.base.authentication.ProfilePref
import base.shgardi.basestructure.base.authentication.completeProfile.dialog.SelectGenderDialog
import base.shgardi.basestructure.databinding.FragmentUserCompleteProfileBinding
import base.shgardi.basestructure.presentation.authentication.AuthScreenName
import base.shgardi.basestructure.presentation.authentication.AuthenticationInteraction
import base.shgardi.basestructure.presentation.authentication.BaseAuthenticationFragment
import base.shgardi.basestructure.utils.ClickUtils
import base.shgardi.basestructure.utils.ImageHandlerSelection
import base.shgardi.basestructure.utils.isInternetConnected
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class UserCompleteProfileFragment
    : BaseAuthenticationFragment<FragmentUserCompleteProfileBinding>() {


    override val authScreenName: AuthScreenName
        get() = AuthScreenName.CreateProfile

    private val viewModel: UserCompleteProfileViewModel by viewModels()

    override val layoutRes: Int
        get() = R.layout.fragment_user_complete_profile

    @Inject
    lateinit var profilePref: ProfilePref
    private var imageHandlerSelection: ImageHandlerSelection? = null


    override fun initUI(savedInstanceState: Bundle?) {

        binding.viewModel = viewModel
        initImageSelectorHandlers()
        observeEvent()
        observeUiState()
        binding()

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
                    if (it.isSuccess) {
                        toast(getString(R.string.account_successfully_created))
                        openCreatePassword()
                    }
                }
            }
        }
    }

    private fun observeEvent() {
        viewModel.event.observe(viewLifecycleOwner) {
            it?.getContentIfNotHandled()?.let { event ->
                when (event) {
                    is UserCompleteProfileEvent.InvalidName -> binding.etFullName.error =
                        null

                    is UserCompleteProfileEvent.InvalidEmail -> binding.etEmail.error =
                        null
                }

            }
        }
    }

    private fun initImageSelectorHandlers() {
        imageHandlerSelection = ImageHandlerSelection(
            fragment = this,
            imageView = binding.ivProfilePicture,
            onImageSelectedCallback = {
                viewModel.setProfilePicture(
                    imageHandlerSelection?.getSelectedImageBase64()
                )
            }
        )
    }

    private fun binding() {
        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, object :
            OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                toast(getString(R.string.please_complete_your_profile))
            }
        })

        binding.btnConfirmChanges.setOnClickListener {
            onConfirmClicked()
        }
        binding.genderPicker.setOnClickListener {
            showGenderDialog()
        }
        binding.ivProfilePicture.setOnClickListener {
            changeProfilePic()
        }
        binding.imageCloseScreen.setOnClickListener {
            onBackImgPressed()
        }
        binding.btnSignOut.setOnClickListener {
            if (requireActivity() is AuthenticationInteraction) {
                (requireActivity() as AuthenticationInteraction).logout(true)
            }
        }
    }


    private fun onBackImgPressed() {
        toast(getString(R.string.please_complete_your_profile))
        return
    }

    private fun changeProfilePic() {
        ClickUtils.canClick {
            imageHandlerSelection?.openPickupImageDialog()
        }
    }

    private fun openCreatePassword() {
        findNavController().navigate(UserCompleteProfileFragmentDirections.actionCompleteProfileToCreateNewPassword())
    }

    private fun onConfirmClicked() {
        ClickUtils.canClick {

            if (!isInternetConnected(requireContext())) {
                toast(getString(R.string.no_internet_connection))
                return@canClick
            }

            viewModel.completeProfile()
        }
    }

    private fun showGenderDialog() {
        ClickUtils.canClick {
            SelectGenderDialog.showDialog(
                requireContext(),
                object : SelectGenderDialog.GenderSelectionListener {
                    override fun onChooseMale() {
                        viewModel.setSelectedGender(GENDER_MALE)
                        binding.tvGenderType.text = getString(R.string.male)
                    }

                    override fun onChooseFemale() {
                        viewModel.setSelectedGender(GENDER_FEMALE)
                        binding.tvGenderType.text = getString(R.string.female)
                    }
                },
                viewModel.getSelectedGender()
            )
        }
    }
}