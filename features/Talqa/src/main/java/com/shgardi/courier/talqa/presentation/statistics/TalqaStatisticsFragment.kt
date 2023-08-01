package com.shgardi.courier.talqa.presentation.statistics


import android.os.Bundle
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavArgs
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.shgardi.basecore.presentation.bases.BaseFragment
import com.shgardi.courier.talqa.R
import com.shgardi.courier.talqa.databinding.FragmentTalqaShiftStatisticsBinding
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class TalqaStatisticsFragment : BaseFragment<FragmentTalqaShiftStatisticsBinding>() {

     private val args :TalqaStatisticsFragmentArgs by navArgs()
    override val layoutRes: Int
        get() = R.layout.fragment_talqa_shift_statistics

    private val viewModel by viewModels<TalqaStatisticsViewModel>()

    override fun initUI(savedInstanceState: Bundle?) {
        observeUiState()
        viewModel.getStatistics(args.shiftId)
        onPressBack()
    }


    private fun observeUiState() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.state().collectLatest {
                binding.uiState = it
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.errorState().collectLatest {
                toast(it.first ?: getString(it.second))
            }
        }
    }
     private fun onPressBack() {
         binding.backBotton.setOnClickListener {
             findNavController().popBackStack()
         }
    }

}