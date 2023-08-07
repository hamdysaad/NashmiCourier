package com.shgardi.courier.talqa.presentation.statistics


import android.os.Bundle
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.shgardi.basecore.presentation.bases.BaseFragment
import com.shgardi.basecore.utils.setSafeOnClickListener
import com.shgardi.courier.talqa.R
import com.shgardi.courier.talqa.databinding.FragmentTalqaStatisticsBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@AndroidEntryPoint
class TalqaStatisticsFragment : BaseFragment<FragmentTalqaStatisticsBinding>() {

    private val args: TalqaStatisticsFragmentArgs by navArgs()
    override val layoutRes: Int
        get() = R.layout.fragment_talqa_statistics

    val viewModel: TalqaStatisticsViewModel by viewModels()

    override fun initUI(savedInstanceState: Bundle?) {
        observeUiState()
        viewModel.getStatistics(args.shiftId)
        initBackButtonClicks()
    }


    private fun observeUiState() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.state().collectLatest {
                binding.uiState = it
            }
        }
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.loadingState().collectLatest {
                if (it) showDialogLoading()
                else hideDialogLoading()
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.errorUiState().collectLatest {
                showErrorMsgDialog(it)
            }
        }
    }

    private fun initBackButtonClicks() {
        binding.backBotton.setSafeOnClickListener {
            findNavController().popBackStack()
        }
    }

}