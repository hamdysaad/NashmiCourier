package com.shgardi.courier.talqa.shifts_list

import android.os.Bundle
import androidx.core.util.Pair
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.google.android.material.datepicker.MaterialDatePicker
import com.shgardi.basecore.presentation.bases.BaseFragment
import com.shgardi.basecore.utils.toLocalizedDate
import com.shgardi.basecore.utils.toStringDateWithoutTime
import com.shgardi.courier.talqa.R
import com.shgardi.courier.talqa.databinding.FragmentTalqaShiftsListBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import java.util.Date

@AndroidEntryPoint
class TalqaShiftsListFragment : BaseFragment<FragmentTalqaShiftsListBinding>(), ShiftsListListener {
    override val layoutRes: Int
        get() = R.layout.fragment_talqa_shifts_list

    val adapter = TalqaShiftsListAdapter(this)
    private val navArgs: TalqaShiftsListFragmentArgs by navArgs()

    val viewModel: TalqaShiftsListViewModel by viewModels()

    override fun initUI(savedInstanceState: Bundle?) {
        binding.listener = this
        observeUiState()
        showDialogLoading()
        viewModel.getShiftsList(navArgs.programId.toString())
        initAdapter()
    }

    private fun observeUiState() {
        lifecycleScope.launch {
            viewModel.dateFilterState.collect {
                if (it.from != null && it.to != null ){
                    updateDate(it.from , it.to)
//                    updateAdapterList()
                }
                hideDialogLoading()
            }
        }
    }

    private fun updateAdapterList() {

    }

    private fun updateDate(from: Long, to: Long) {
        binding.tvTimeFrom.text = Date(from).toStringDateWithoutTime().toLocalizedDate()
        binding.tvTimeTo.text = Date(to).toStringDateWithoutTime().toLocalizedDate()
    }


    private fun initAdapter() {
        binding.rvShifts.adapter = adapter
    }

    override fun onPressBack() {
        findNavController().popBackStack()
    }

    override fun onShiftClicked(shiftId: Int) {
        toast(shiftId)
    }

    override fun onDatePickerClicked() {
        onOpenDatePicker()
    }

    private fun onOpenDatePicker() {
        lifecycleScope.launchWhenResumed {
//            val constraintsBuilder = CalendarConstraints.Builder()
//                .setStart(startDate)
//                .setEnd(endDate)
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
                updateDate(it.first, it.second)
            }
        }
    }

}