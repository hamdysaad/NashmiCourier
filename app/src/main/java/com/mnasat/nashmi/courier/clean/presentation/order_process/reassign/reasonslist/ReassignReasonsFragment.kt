package com.mnasat.nashmi.courier.clean.presentation.order_process.reassign.reasonslist

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.clean.presentation.order_process.NewOrderProcessActivity
import com.mnasat.nashmi.courier.clean.presentation.order_process.reassign.underproccessing.RequestUnderProcessingDialogFragment
import com.mnasat.nashmi.courier.data.reassign.models.ReassignBody
import com.mnasat.nashmi.courier.databinding.FragmentReassignReasonsBinding
import com.shgardi.basecore.presentation.extensions.showErrorMsgDialog
import com.shgardi.basecore.presentation.extensions.showLoadingDialog
import com.shgardi.basecore.utils.setSafeOnClickListener
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import timber.log.Timber

@AndroidEntryPoint
class ReassignReasonsFragment : BottomSheetDialogFragment() {

    private lateinit var binding: FragmentReassignReasonsBinding
    private lateinit var adapter: ReassignAdapter

    private val viewModel by viewModels<ReassignReasonsViewModel>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        binding = FragmentReassignReasonsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.startIcon.setSafeOnClickListener {
            dismiss()
        }

        binding.btnConfirm.setSafeOnClickListener {
            val reasonId = adapter.getSelectedReasonId()
            if (reasonId.isNullOrEmpty()) {
                showErrorMessageAndDismiss(getString(R.string.anErrorOccured))
                return@setSafeOnClickListener
            }
            Timber.i("selectedID: $reasonId")

            val body = ReassignBody().apply {
                orderId = (activity as? NewOrderProcessActivity)?.orderModel?.id ?: ""
                generalReasonId = reasonId
            }

            viewModel.createReassignRequest(body)
            {
                dismiss()
                RequestUnderProcessingDialogFragment.show(
                    activity?.supportFragmentManager ?: return@createReassignRequest
                )
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.loadReasons()


            viewModel.loadingState().collectLatest {
                showLoadingDialog(it)
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.errorState().collectLatest {
                showErrorMessageAndDismiss(it.first ?: getString(it.second))
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.state().collectLatest {
                adapter = ReassignAdapter(requireContext(),it.list) {
                    binding.btnConfirm.isEnabled = true
                }
                binding.recyclerView.adapter = adapter
            }
        }
    }


    private fun showErrorMessageAndDismiss(error: String) {
        showErrorMsgDialog(error)
        dismiss()
    }


    companion object {

        private const val TAG = "ReassignReasonsFragment"

        fun show(fragmentManager: FragmentManager) {
            ReassignReasonsFragment().show(fragmentManager, TAG)
        }
    }

}