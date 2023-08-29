package com.shgardi.courier.talqa.presentation.runningshift

import android.os.Bundle
import androidx.core.view.isVisible
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.shgardi.basecore.presentation.bases.BaseFragment
import com.shgardi.courier.talqa.R
import com.shgardi.courier.talqa.databinding.FragmentTalqaRunningShiftBinding
import com.shgardi.courier.talqa.presentation.TalqaProgramActivity
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@AndroidEntryPoint
class TalqaRunningShiftFragment : BaseFragment<FragmentTalqaRunningShiftBinding>(),
    TalqaRunningShiftInterface {

    override val layoutRes: Int
        get() = R.layout.fragment_talqa_running_shift

    private val viewModel by viewModels<TalqaRunningShiftViewModel>()

    override fun initUI(savedInstanceState: Bundle?) {
        binding.viewInterface = this
        observeUiState()
    }

    private fun observeUiState() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.state().collectLatest {
                binding.uiState = it
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.loadingState().collectLatest {
                binding.viewContainer.isVisible = it.not()
                binding.loading.isVisible = it
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.errorState().collectLatest {
                toast(it.first ?: getString(it.second))
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.toEndTimeState.collectLatest {
                binding.runningView.timeToEnd = it
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.toStartTimeState.collectLatest {
                binding.beforeView.timeToStart = it
            }
        }
    }

    override fun onViewProgramBtnClicked() {
        viewModel.getProgramId()?.let {
            TalqaProgramActivity.start(requireContext())
        }
    }

    companion object {
        const val TAG = "TalqaRunningShiftFragment"
    }

}