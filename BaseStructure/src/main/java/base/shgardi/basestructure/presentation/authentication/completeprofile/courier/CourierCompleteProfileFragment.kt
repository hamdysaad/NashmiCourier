package base.shgardi.basestructure.presentation.authentication.completeprofile.courier

import android.os.Bundle
import androidx.core.view.isVisible
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.fragment.findNavController
import base.shgardi.basestructure.R
import base.shgardi.basestructure.databinding.FragmentCourierCompleteProfileBinding
import base.shgardi.basestructure.presentation.authentication.AuthScreenName
import base.shgardi.basestructure.presentation.authentication.BaseAuthenticationFragment
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

@AndroidEntryPoint
class CourierCompleteProfileFragment :
    BaseAuthenticationFragment<FragmentCourierCompleteProfileBinding>(),
    CourierCompleteProfileInterface {

    override val layoutRes: Int
        get() = R.layout.fragment_courier_complete_profile

    override val authScreenName: AuthScreenName
        get() = AuthScreenName.CreateProfile

    private var completeProfileNavController: NavController? = null

    private val viewModel: CourierCompleteProfileViewModel by activityViewModels()

    override fun initUI(savedInstanceState: Bundle?) {
        binding.viewInterface = this

        val nestedNavHostFragment =
            childFragmentManager.findFragmentById(R.id.completeProfileNanHost) as? NavHostFragment
        completeProfileNavController = nestedNavHostFragment?.navController

        observeEvents()
        observeUiState()
    }

    private fun observeUiState() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.state.map { it.isLoading }.distinctUntilChanged().collectLatest {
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


    private fun observeEvents() {
        viewModel.event.observe(viewLifecycleOwner) {
            it.getContentIfNotHandled()?.let { event ->
                when (event) {
                    is CourierCompleteProfileEvents.SetStep -> setStep(event.step)
                    is CourierCompleteProfileEvents.ShowWaitingForReviewDialog -> goToCreatePasswordFragment()
                    else -> {
                        // should not happen
                    }
                }
            }
        }
    }

    private fun goToCreatePasswordFragment(){
        findNavController().navigate(CourierCompleteProfileFragmentDirections.actionCourierCompleteProfileFragmentToCreateNewPassword())
    }

    private fun setStep(step: Int) {
        binding.stepViewAuth.go(step, true)
        binding.imageCloseScreen.isVisible = step != 0
    }

    override fun onBackBtnClicked() {
        completeProfileNavController?.popBackStack()
    }


}
