package com.shgardi.courier.talqa.main

import android.os.Bundle
import androidx.navigation.fragment.findNavController
import com.shgardi.basecore.presentation.bases.BaseFragment
import com.shgardi.courier.talqa.R
import com.shgardi.courier.talqa.databinding.FragmentTalqaMainBinding

class TalqaMainFragment : BaseFragment<FragmentTalqaMainBinding>(), TalqaMainListener {
    override val layoutRes: Int
        get() = R.layout.fragment_talqa_main

    override fun initUI(savedInstanceState: Bundle?) {
        binding.listener = this
        binding.uiState = TalqaMainUiState(
            "5000",
            "01 March, 2022",
            "09 March, 2022"
        )
    }

    override fun onBack() {
        activity?.finish()
    }

    override fun openShiftDetails() {
        findNavController().navigate(TalqaMainFragmentDirections.actionTalqaMainFragmentToTalqaShiftsListFragment())
    }

    override fun clickContactCustomerService() {
        toast("clickContactCustomerService()")
    }

}