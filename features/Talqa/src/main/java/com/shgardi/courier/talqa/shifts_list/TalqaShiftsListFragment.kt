package com.shgardi.courier.talqa.shifts_list

import android.os.Bundle
import androidx.core.util.Pair
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.google.android.material.datepicker.CalendarConstraints
import com.google.android.material.datepicker.MaterialDatePicker
import com.shgardi.basecore.presentation.bases.BaseFragment
import com.shgardi.basecore.utils.toLocalizedDate
import com.shgardi.basecore.utils.toStringDateWithoutTime
import com.shgardi.courier.talqa.R
import com.shgardi.courier.talqa.databinding.FragmentTalqaShiftsListBinding
import com.shgardi.network.Status
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import timber.log.Timber
import java.util.Date

@AndroidEntryPoint
class TalqaShiftsListFragment : BaseFragment<FragmentTalqaShiftsListBinding>(), ShiftsListListener {
    override val layoutRes: Int
        get() = R.layout.fragment_talqa_shifts_list

    val adapter = TalqaShiftsListAdapter(this)
    private val navArgs: TalqaShiftsListFragmentArgs by navArgs()

    val viewModel: TalqaShiftsListViewModel by viewModels()
    lateinit var dateRangePicker: MaterialDatePicker<Pair<Long, Long>>

    override fun initUI(savedInstanceState: Bundle?) {
        binding.listener = this
        initAdapter()
        observeUiState()
        observeDateChange()
        viewModel.getShiftsList(navArgs.programId.toString())
    }

    private fun observeDateChange() {
        lifecycleScope.launch {
            viewModel.dateFilterState.collect {
                updateDate(it.from, it.to)
                updateAdapterList(it.from, it.to)
            }
        }
    }

    private fun observeUiState() {
        lifecycleScope.launch {
            viewModel.getShiftListResponseUiState.collect {
                when (it.status) {
                    Status.LOADING -> showDialogLoading()
                    Status.SUCCESS -> {
                        hideDialogLoading()
                        viewModel.shiftsList = it.data?.shiftsList ?: emptyList()
                        initDatePicker(
                            it.data?.startingDate,
                            it.data?.endingDate
                        )
                    }

                    else -> {
                        hideDialogLoading()
                        showErrorMsgDialog(it.message)
                    }
                }
            }
        }
    }

    private fun updateAdapterList(from: Long?, to: Long?) {
        adapter.submitList(if (from == null || to == null) viewModel.shiftsList
        else viewModel.shiftsList.filter {
            (it.startingTime >= from) && (it.endingTime <= to)
        })
    }

    private fun updateDate(from: Long?, to: Long?) {
        binding.tvTimeFrom.text = from?.let { Date(it).toStringDateWithoutTime().toLocalizedDate() }
        binding.tvTimeTo.text = to?.let { Date(it).toStringDateWithoutTime().toLocalizedDate() }
    }


    private fun initAdapter() {
        binding.rvShifts.adapter = adapter
    }

    override fun onPressBack() {
        findNavController().popBackStack()
    }

    override fun onShiftClicked(shiftId: Int) {
        toast(shiftId.toString())
    }

    override fun onDatePickerClicked() {
        onOpenDatePicker()
    }

    private fun onOpenDatePicker() {
        dateRangePicker.show(
            this@TalqaShiftsListFragment.requireActivity().supportFragmentManager,
            "datePicker"
        )
        dateRangePicker.addOnPositiveButtonClickListener {
            viewModel.updateDate(it.first, it.second)
        }
    }

    private fun initDatePicker(from: Long?, to: Long?) {
        val constraintsBuilder = CalendarConstraints.Builder()
            .setStart(from!!)
            .setEnd(to!!)
        dateRangePicker =
            MaterialDatePicker.Builder.dateRangePicker()
                .setTitleText("Select dates")
                .setSelection(
                    Pair(
                        from,
                        to
                    )
                ).setCalendarConstraints(
                    constraintsBuilder.build()
                )
                .build()
        viewModel.updateDate(from, to)
    }


}