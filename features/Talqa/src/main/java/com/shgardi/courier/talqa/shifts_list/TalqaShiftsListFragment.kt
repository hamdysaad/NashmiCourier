package com.shgardi.courier.talqa.shifts_list

import android.os.Bundle
import androidx.core.util.Pair
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.google.android.material.datepicker.CalendarConstraints
import com.google.android.material.datepicker.MaterialDatePicker
import com.shgardi.basecore.presentation.bases.BaseFragment
import com.shgardi.basecore.utils.toLocalizedDate
import com.shgardi.basecore.utils.toStringDateWithoutTime
import com.shgardi.courier.talqa.R
import com.shgardi.courier.talqa.databinding.FragmentTalqaShiftsListBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date

@AndroidEntryPoint
class TalqaShiftsListFragment : BaseFragment<FragmentTalqaShiftsListBinding>() {
    override val layoutRes: Int
        get() = R.layout.fragment_talqa_shifts_list

    val adapter = TalqaShiftsListAdapter()

    val viewModel: TalqaShiftsListViewModel by viewModels()

    private var startDate = 0.0.toLong()
    private var endDate = 0.0.toLong()


    override fun initUI(savedInstanceState: Bundle?) {
        handleDatePicker()
        addTestData()
        initAdapter()
        observeUiState()
    }

    private fun observeUiState() {
        lifecycleScope.launch {
            viewModel.uiState.collect {
                adapter.submitList(it)
                updateDate()
            }
        }
    }

    private fun handleDatePicker() {
        binding.datePickerView.setOnClickListener {
            lifecycleScope.launchWhenResumed {
                val constraintsBuilder = CalendarConstraints.Builder()
                    .setStart(startDate)
                    .setEnd(endDate)
                val dateRangePicker =
                    MaterialDatePicker.Builder.dateRangePicker()
                        .setTitleText("Select dates")
                        .setSelection(
                            Pair(
                                MaterialDatePicker.thisMonthInUtcMilliseconds(),
                                MaterialDatePicker.todayInUtcMilliseconds()
                            )
                        )
                        .build()
                dateRangePicker.show(
                    this@TalqaShiftsListFragment.requireActivity().supportFragmentManager,
                    "datePicker"
                )

                dateRangePicker.addOnPositiveButtonClickListener {
                    updateDateFilter(it.first, it.second)
                    updateDate()
                }
            }
        }
    }

    private fun updateDateFilter(first: Long, second: Long) {
//        _dateFilterState.value = DateFilterUIState(from = first, to = second)
    }

    private fun updateDate() {
//        binding.tvTimeFrom.text =
//            _dateFilterState.value.from?.let {
//                Date(it).toStringDateWithoutTime().toLocalizedDate()
//            }
//        binding.tvTimeTo.text =
//            _dateFilterState.value.to?.let { Date(it).toStringDateWithoutTime().toLocalizedDate() }
    }

    private fun addTestData() {
//        val list = listOf(
//            TalqaShiftsListUiState(
//                shiftStatus = TalqaShiftStatusEnum.SHIFT_ENDED.shiftState,
//                date = "08/07/2023",
//                shiftIncome = "150",
//                endingTime = "09:00PM",
//                startingTime = "09:00PM"
//            ),
//            TalqaShiftsListUiState(
//                shiftStatus = TalqaShiftStatusEnum.SHIFT_RUNNING.shiftState,
//                date = "06/07/2023",
//                shiftIncome = "150",
//                endingTime = "09:00PM",
//                startingTime = "09:00PM"
//            ),
//            TalqaShiftsListUiState(
//                shiftStatus = TalqaShiftStatusEnum.HAS_SHIFT.shiftState,
//                date = "09/07/2023",
//                shiftIncome = "150",
//                endingTime = "09:00PM",
//                startingTime = "09:00PM"
//            ),
//            TalqaShiftsListUiState(
//                shiftStatus = TalqaShiftStatusEnum.DAYS_OFF.shiftState,
//                date = "10/07/2023",
//                shiftIncome = "150",
//                endingTime = "09:00PM",
//                startingTime = "09:00PM"
//            ), TalqaShiftsListUiState(
//                shiftStatus = TalqaShiftStatusEnum.SHIFT_ENDED.shiftState,
//                date = "11/07/2023",
//                shiftIncome = "150",
//                endingTime = "09:00PM",
//                startingTime = "09:00PM"
//            ),
//            TalqaShiftsListUiState(
//                shiftStatus = TalqaShiftStatusEnum.SHIFT_RUNNING.shiftState,
//                date = "12/07/2023",
//                shiftIncome = "150",
//                endingTime = "09:00PM",
//                startingTime = "09:00PM"
//            ),
//            TalqaShiftsListUiState(
//                shiftStatus = TalqaShiftStatusEnum.HAS_SHIFT.shiftState,
//                date = "13/07/2023",
//                shiftIncome = "150",
//                endingTime = "09:00PM",
//                startingTime = "09:00PM"
//            ),
//            TalqaShiftsListUiState(
//                shiftStatus = TalqaShiftStatusEnum.DAYS_OFF.shiftState,
//                date = "14/07/2023",
//                shiftIncome = "150",
//                endingTime = "09:00PM",
//                startingTime = "09:00PM"
//            )
//        )
//        _shiftListUiState.value = list
    }

    private fun initAdapter() {
        binding.rvShifts.adapter = adapter
    }

}