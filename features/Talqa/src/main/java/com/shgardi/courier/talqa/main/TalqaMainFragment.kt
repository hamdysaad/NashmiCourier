package com.shgardi.courier.talqa.main

import android.os.Bundle
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.shgardi.basecore.presentation.bases.BaseFragment
import com.shgardi.basenavigation.ChatNavigator
import com.shgardi.courier.talqa.R
import com.shgardi.courier.talqa.databinding.FragmentTalqaMainBinding
import com.shgardi.network.Status
import dagger.hilt.android.AndroidEntryPoint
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
        lifecycleScope.launch {
            viewModel.uiState.collect {
                when (it.status) {
                    Status.LOADING -> showDialogLoading()
                    Status.SUCCESS -> {
                        hideDialogLoading()
                        binding.uiState = it.data
                    }

                    else -> {
                        hideDialogLoading()
                        showErrorMsgDialog(it.message)
                    }
                }
            }
        }
    }

    override fun onBack() {
        activity?.finish()
    }

    override fun openShiftDetails() {
        if (viewModel.programId != null)
            findNavController().navigate(
                TalqaMainFragmentDirections.actionTalqaMainFragmentToTalqaShiftsListFragment(
                    viewModel.programId!!
                )
            )
    }

    override fun clickContactCustomerService() {
        chatNavigator.openChatSessions(this.requireContext())
    }

}