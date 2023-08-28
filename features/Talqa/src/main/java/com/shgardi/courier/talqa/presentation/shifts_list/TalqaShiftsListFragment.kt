package com.shgardi.courier.talqa.presentation.shifts_list

import android.os.Bundle
import androidx.appcompat.content.res.AppCompatResources
import androidx.core.view.isVisible
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.google.android.material.datepicker.CalendarConstraints
import com.google.android.material.datepicker.CompositeDateValidator
import com.google.android.material.datepicker.DateValidatorPointBackward
import com.google.android.material.datepicker.DateValidatorPointForward
import com.google.android.material.datepicker.MaterialDatePicker
import com.shgardi.base.utils.datetime.DateFormats
import com.shgardi.base.utils.datetime.DateTimeUtils
import com.shgardi.basecore.presentation.bases.BaseFragment
import com.shgardi.courier.talqa.R
import com.shgardi.courier.talqa.databinding.FragmentTalqaShiftsListBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@AndroidEntryPoint
class TalqaShiftsListFragment : BaseFragment<FragmentTalqaShiftsListBinding>(), ShiftsListListener {
    override val layoutRes: Int
        get() = R.layout.fragment_talqa_shifts_list

    val adapter = TalqaShiftsListAdapter(this)
    private val navArgs: TalqaShiftsListFragmentArgs by navArgs()

    private val isScrolled = false

    val viewModel: TalqaShiftsListViewModel by viewModels()
    private lateinit var dateRangePicker: MaterialDatePicker<Long>

    val job = Job()

    override fun initUI(savedInstanceState: Bundle?) {
        binding.listener = this
        initAdapter()
        observeUiState()
        observeDate()
        viewModel.getShiftsList(navArgs.programId.toString())
    }

    private fun observeDate() {
        lifecycleScope.launch(Dispatchers.Main + job) {
            lifecycleScope.launchWhenResumed {
                viewModel.dateFilterState.collectLatest {
                    if (it.to == null && it.from == null) return@collectLatest
                    binding.pickerTo.background =
                        if (it.to == null) AppCompatResources.getDrawable(
                            this@TalqaShiftsListFragment.requireContext(),
                            R.drawable.bg_white_border_red_5
                        )
                        else AppCompatResources.getDrawable(
                            this@TalqaShiftsListFragment.requireContext(),
                            R.drawable.bg_white_5
                        )
                    binding.pickerFrom.background = if (it.from == null)
                        AppCompatResources.getDrawable(
                            this@TalqaShiftsListFragment.requireContext(),
                            R.drawable.bg_white_border_red_5
                        )
                    else AppCompatResources.getDrawable(
                        this@TalqaShiftsListFragment.requireContext(),
                        R.drawable.bg_white_5
                    )
                }
            }
        }
    }

    override fun onPause() {
        super.onPause()
        job.cancel()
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
                    updateAdapterList(it.shiftsList)
                    if (!isScrolled) {
                        handleScroll(it.shiftsList)
                        initDatePicker(
                            it.startingDate ?: return@collect, it.endingDate ?: return@collect
                        )
                    }
                }
            }
        }
    }

    private fun handleScroll(shiftsList: List<ShiftItemUiState>) {
        val itemIndex =
            shiftsList.indexOf(shiftsList.find {
                (it.shiftStatus == TalqaShiftStatusEnum.SHIFT_RUNNING.shiftState
                        || it.shiftStatus == TalqaShiftStatusEnum.HAS_SHIFT.shiftState)
            })
        scrollToPosition(itemIndex)
    }

    private fun scrollToPosition(position: Int) {
        binding.rvShifts.scrollToPosition(position)
    }

    private fun updateAdapterList(shiftsList: List<ShiftItemUiState>) {
        adapter.submitList(shiftsList)
    }

    private fun updateFromDate(from: Long?) {
        viewModel.dateFilterState.value.to.let {
            if (it == null || from!! <= it) {
                binding.tvFrom.text =
                    from?.let { it1 -> DateTimeUtils.format(it1, DateFormats.DD_MM_YY) }
                viewModel.dateFilterState.update {
                    it.copy(from = from)
                }
            } else {
                showErrorMsgDialog(context?.getString(R.string.date_not_valid))
            }
        }
    }

    private fun updateToDate(to: Long?) {
        viewModel.dateFilterState.value.from.let {
            if (it == null || to!! >= it) {
                binding.tvTo.text =
                    to?.let { it1 -> DateTimeUtils.format(it1, DateFormats.DD_MM_YY) }
                viewModel.dateFilterState.update {
                    it.copy(to = to)
                }
            } else {
                showErrorMsgDialog(context?.getString(R.string.date_not_valid))
            }
        }
    }


    private fun initAdapter() {
        binding.rvShifts.adapter = adapter
    }

    override fun onPressBack() {
        findNavController().popBackStack()
    }

    override fun onShiftClicked(shiftId: Int) {
        findNavController().navigate(TalqaShiftsListFragmentDirections.actionTalqaShiftsListFragmentToTalqaStatisticsFragment(shiftId))
    }

    override fun onFromClick() {
        onOpenDatePickerFrom()
    }

    override fun onToClick() {
        openDatePickerTo()
    }

    private fun openDatePickerTo() {
        if (dateRangePicker.isAdded) return
        dateRangePicker.show(
            this@TalqaShiftsListFragment.requireActivity().supportFragmentManager, "datePicker"
        )
        dateRangePicker.addOnPositiveButtonClickListener {
            updateToDate(it)
        }
        dateRangePicker.addOnDismissListener {
            dateRangePicker.clearOnPositiveButtonClickListeners()
        }
    }

    private fun onOpenDatePickerFrom() {
        if (dateRangePicker.isAdded) return
        dateRangePicker.show(
            this@TalqaShiftsListFragment.requireActivity().supportFragmentManager, "datePicker"
        )
        dateRangePicker.addOnPositiveButtonClickListener {
            updateFromDate(it)
        }
        dateRangePicker.addOnDismissListener {
            dateRangePicker.clearOnPositiveButtonClickListeners()
        }
    }

    private fun initDatePicker(from: Long, to: Long) {
        val dateValidatorFrom = DateValidatorPointForward.from(DateTimeUtils.removeDay(from))
        val dateValidatorTo = DateValidatorPointBackward.before(to)
        val validator = CompositeDateValidator.allOf(listOf(dateValidatorFrom, dateValidatorTo))
        val constraintsBuilder = CalendarConstraints.Builder().setValidator(validator).build()
        dateRangePicker =
            MaterialDatePicker.Builder.datePicker().setCalendarConstraints(
                constraintsBuilder
            ).build()
    }


}