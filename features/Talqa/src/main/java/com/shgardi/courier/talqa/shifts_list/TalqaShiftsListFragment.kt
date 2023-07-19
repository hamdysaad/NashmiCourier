package com.shgardi.courier.talqa.shifts_list

import android.os.Bundle
import androidx.core.util.Pair
import androidx.core.view.isVisible
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.google.android.material.datepicker.CalendarConstraints
import com.google.android.material.datepicker.MaterialDatePicker
import com.shgardi.basecore.presentation.bases.BaseFragment
import com.shgardi.courier.talqa.R
import com.shgardi.courier.talqa.databinding.FragmentTalqaShiftsListBinding
import com.shgardi.courier.talqa.dateTimeUtils.DateFormats.DAY_TIMESTAMP
import com.shgardi.courier.talqa.dateTimeUtils.DateFormats.DD_MM_YY
import com.shgardi.courier.talqa.dateTimeUtils.DateTimeUtils.convertUtcToDeviceTimeZone
import com.shgardi.courier.talqa.dateTimeUtils.DateTimeUtils.format
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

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
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.errorUiState().collectLatest {
                    showErrorMsgDialog(it)
                }
            }
        }
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.loadingState().collectLatest {
                    binding.rvShifts.isVisible = it.not()
                    binding.loading.isVisible = it
                }
            }
        }
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.state().collect {
                    viewModel.shiftsList = it.shiftsList
                    initDatePicker(
                        it.startingDate, it.endingDate
                    )
                }
            }
        }
    }

    private fun updateAdapterList(from: Long?, to: Long?) {
        adapter.submitList(if (from == null || to == null) viewModel.shiftsList
        else viewModel.shiftsList.filter {
            (convertUtcToDeviceTimeZone(it.startingTime) >= from)
                    && (convertUtcToDeviceTimeZone(it.endingTime) <= (to + DAY_TIMESTAMP))
        })
    }

    private fun updateDate(from: Long?, to: Long?) {
        binding.tvTimeFrom.text = from?.let { format(it, DD_MM_YY) }
        binding.tvTimeTo.text = to?.let { format(it, DD_MM_YY) }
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
            this@TalqaShiftsListFragment.requireActivity().supportFragmentManager, "datePicker"
        )
        dateRangePicker.addOnPositiveButtonClickListener {
            viewModel.updateDate(it.first, it.second)
        }
    }

    private fun initDatePicker(from: Long?, to: Long?) {
        val constraintsBuilder = CalendarConstraints.Builder().setStart(from!!).setEnd(to!!)
        dateRangePicker =
            MaterialDatePicker.Builder.dateRangePicker().setSelection(
                Pair(
                    from, to
                )
            ).setCalendarConstraints(
                constraintsBuilder.build()
            ).build()
        viewModel.updateDate(from, to)
    }


}