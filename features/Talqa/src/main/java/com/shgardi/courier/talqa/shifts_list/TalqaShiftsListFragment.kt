package com.shgardi.courier.talqa.shifts_list

import android.os.Bundle
import androidx.core.util.Pair
import androidx.lifecycle.lifecycleScope
import com.google.android.material.datepicker.CalendarConstraints
import com.google.android.material.datepicker.MaterialDatePicker
import com.shgardi.basecore.presentation.bases.BaseFragment
import com.shgardi.basecore.utils.toLocalizedDate
import com.shgardi.basecore.utils.toStringDateWithoutTime
import com.shgardi.courier.talqa.R
import com.shgardi.courier.talqa.databinding.FragmentTalqaShiftsListBinding
import java.text.SimpleDateFormat
import java.util.Date

class TalqaShiftsListFragment : BaseFragment<FragmentTalqaShiftsListBinding>() {
    override val layoutRes: Int
        get() = R.layout.fragment_talqa_shifts_list

    val adapter = TalqaShiftsListAdapter()
    private var editableShiftsListUiState = mutableListOf<TalqaShiftsListUiState>()
    private val initialShiftsList = mutableListOf<TalqaShiftsListUiState>()

    private var startDate = 0.0.toLong()
    private var endDate = 0.0.toLong()


    override fun initUI(savedInstanceState: Bundle?) {
        handleDatePicker()
        addTestData()
        initAdapter()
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
                    startDate = it.first
                    endDate = it.second
                    editableShiftsListUiState = initialShiftsList
                    updateDate()
                }
            }
        }
    }

    private fun updateDate() {
        binding.tvTimeFrom.text = Date(startDate).toStringDateWithoutTime().toLocalizedDate()
        binding.tvTimeTo.text = Date(endDate).toStringDateWithoutTime().toLocalizedDate()
        updateListItems()
    }

    private fun updateListItems() {
        val localDate = SimpleDateFormat("dd/MM/yyyy")
        editableShiftsListUiState.filter {
            val dateInLong = localDate.parse(it.date)
            dateInLong.after(Date(startDate)) && dateInLong.before(Date(endDate))
        }
        updateAdapterList()
    }

    private fun addTestData() {
        val list = listOf(
            TalqaShiftsListUiState(
                shiftStatus = TalqaShiftStatusEnum.SHIFT_ENDED.shiftState,
                date = "08/07/2023",
                shiftIncome = "150",
                endingTime = "09:00PM",
                startingTime = "09:00PM"
            ),
            TalqaShiftsListUiState(
                shiftStatus = TalqaShiftStatusEnum.SHIFT_RUNNING.shiftState,
                date = "06/07/2023",
                shiftIncome = "150",
                endingTime = "09:00PM",
                startingTime = "09:00PM"
            ),
            TalqaShiftsListUiState(
                shiftStatus = TalqaShiftStatusEnum.HAS_SHIFT.shiftState,
                date = "09/07/2023",
                shiftIncome = "150",
                endingTime = "09:00PM",
                startingTime = "09:00PM"
            ),
            TalqaShiftsListUiState(
                shiftStatus = TalqaShiftStatusEnum.DAYS_OFF.shiftState,
                date = "10/07/2023",
                shiftIncome = "150",
                endingTime = "09:00PM",
                startingTime = "09:00PM"
            ), TalqaShiftsListUiState(
                shiftStatus = TalqaShiftStatusEnum.SHIFT_ENDED.shiftState,
                date = "11/07/2023",
                shiftIncome = "150",
                endingTime = "09:00PM",
                startingTime = "09:00PM"
            ),
            TalqaShiftsListUiState(
                shiftStatus = TalqaShiftStatusEnum.SHIFT_RUNNING.shiftState,
                date = "12/07/2023",
                shiftIncome = "150",
                endingTime = "09:00PM",
                startingTime = "09:00PM"
            ),
            TalqaShiftsListUiState(
                shiftStatus = TalqaShiftStatusEnum.HAS_SHIFT.shiftState,
                date = "13/07/2023",
                shiftIncome = "150",
                endingTime = "09:00PM",
                startingTime = "09:00PM"
            ),
            TalqaShiftsListUiState(
                shiftStatus = TalqaShiftStatusEnum.DAYS_OFF.shiftState,
                date = "14/07/2023",
                shiftIncome = "150",
                endingTime = "09:00PM",
                startingTime = "09:00PM"
            )
        )
        editableShiftsListUiState.addAll(
            list
        )
        initialShiftsList.addAll(
            list
        )
    }

    private fun initAdapter() {
        updateAdapterList()
        binding.rvShifts.adapter = adapter
    }

    private fun updateAdapterList() {
        adapter.submitList(editableShiftsListUiState)
        adapter.notifyDataSetChanged()
    }

}