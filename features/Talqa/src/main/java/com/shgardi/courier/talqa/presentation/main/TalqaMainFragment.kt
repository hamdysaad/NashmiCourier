package com.shgardi.courier.talqa.presentation.main

import android.os.Bundle
import androidx.core.view.isVisible
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.shgardi.basecore.presentation.bases.BaseFragment
import com.shgardi.basenavigation.ChatNavigator
import com.shgardi.courier.talqa.R
import com.shgardi.courier.talqa.databinding.FragmentTalqaMainBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class TalqaMainFragment : BaseFragment<FragmentTalqaMainBinding>(), TalqaMainListener {
    override val layoutRes: Int
        get() = R.layout.fragment_talqa_main

    private val viewModel: TalqaMainViewModel by viewModels()

    @Inject
    lateinit var chatNavigator: ChatNavigator

    override fun initUI(savedInstanceState: Bundle?) {
        binding.listener = this
        observeUiState()
    }

    private fun observeUiState() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.errorUiState().collectLatest {
                    showErrorMsgDialog(it)
                }
            }
        }
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.loadingState().collectLatest {
                    binding.viewContainer.isVisible = it.not()
                    binding.loading.isVisible = it
                }
            }
        }
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.state().collect {
                    binding.uiState = it
                }
            }
        }
    }

    override fun onBack() {
        activity?.finish()
    }

    override fun openShiftDetails() {
        if (viewModel.getProgramId() != null)
            findNavController().navigate(
                TalqaMainFragmentDirections.actionTalqaMainFragmentToTalqaShiftsListFragment(
                    viewModel.getProgramId()!!
                )
            )
    }

    override fun clickContactCustomerService() {
        chatNavigator.openChatSessions(this.requireContext())
    }

}