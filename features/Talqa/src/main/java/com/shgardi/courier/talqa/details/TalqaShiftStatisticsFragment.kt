package com.shgardi.courier.talqa.details


import android.os.Bundle
import com.shgardi.basecore.presentation.bases.BaseFragment
import com.shgardi.courier.talqa.R
import com.shgardi.courier.talqa.databinding.FragmentTalqaShiftStatisticsBinding



class TalqaShiftStatisticsFragment : BaseFragment<FragmentTalqaShiftStatisticsBinding>() {

    override val layoutRes: Int
        get() = R.layout.fragment_talqa_shift_statistics

    override fun initUI(savedInstanceState: Bundle?) {
        binding.uiState =
            TalqaStatisticsUiState(
                "Mar 02 , 2023",
                192,
                "4:35",
                9,
                10,
                8,
                2,
                "+192.31SAR",
                "-12.42 SAR",
                "+00.00 SAR",
                "-68.70 SAR",
                "-11.00 SAR",
                "-57.70 SAR",
                "-00.00 SAR"
            )
    }
}