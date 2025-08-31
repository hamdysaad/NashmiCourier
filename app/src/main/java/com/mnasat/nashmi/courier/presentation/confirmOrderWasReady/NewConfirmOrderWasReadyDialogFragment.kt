package com.mnasat.nashmi.courier.presentation.confirmOrderWasReady

import android.app.AlertDialog
import android.app.Dialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import base.coreresource.BaseDrawables
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.NewConfirmOrderWasReadyDialogFragmentBinding
import com.shgardi.network.Status
import dagger.hilt.android.AndroidEntryPoint
import timber.log.Timber

@AndroidEntryPoint
class NewConfirmOrderWasReadyDialogFragment : DialogFragment() {
    private var selectedTime: String? = null
    private lateinit var binding: NewConfirmOrderWasReadyDialogFragmentBinding
    private lateinit var mListener: ConfirmOrderWasReadyInterface

    private val viewModel by viewModels<ConfirmOrderWasReadyViewModel>()

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        binding = NewConfirmOrderWasReadyDialogFragmentBinding.inflate(layoutInflater)
        val builder = AlertDialog.Builder(context).setView(binding.root)
        val dialog = builder.create()
        dialog.window?.decorView?.setBackgroundResource(R.drawable.white_border_bg)
        dialog.setCancelable(false)
        dialog.setCanceledOnTouchOutside(false)

        return dialog
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initListeners()

        lifecycleScope.launchWhenResumed {
            viewModel.waitingTimeList.collect {
                Timber.d("TimesPeriod/Response: ${it.data.toString()}")
                when (it.status) {
                    Status.SUCCESS -> {
                        binding.newConfirmOrderWasReadyShimmer.root.visibility = View.GONE
                        binding.rv.visibility = View.VISIBLE
                        initAdapter(it.data)
                    }
                    else -> {
                        binding.newConfirmOrderWasReadyShimmer.root.visibility = View.VISIBLE
                        binding.rv.visibility = View.GONE
                    }
                }
            }
        }
    }

    private fun initAdapter(list: List<UiState>?) {

        val similarLocationsAdapter = PeriodTimesAdapter(list, object : PeriodTimesListener {
            override fun onItemClickListener(uiState: UiState?) {
                selectedTime = uiState?.getModel()?.id
                binding.btnConfirm.isEnabled = true
                binding.btnConfirm.background = ContextCompat.getDrawable(
                    requireActivity(), BaseDrawables.orange_cornered_bg_10dp
                )
            }
        })
        binding.rv.adapter = similarLocationsAdapter
    }

    private fun initListeners() {
        binding.ivClose.setOnClickListener {
            mListener.skip()
        }

        binding.btnConfirm.setOnClickListener {
            mListener.onSubmitClicked(selectedTime ?: return@setOnClickListener)
        }
    }

    companion object {
        fun start(
            activity: AppCompatActivity, listener: ConfirmOrderWasReadyInterface
        ): NewConfirmOrderWasReadyDialogFragment {
            val dialog = NewConfirmOrderWasReadyDialogFragment()
            dialog.mListener = listener
            activity.supportFragmentManager.let {
                dialog.show(it, dialog.tag)
            }
            return dialog
        }
    }

    interface ConfirmOrderWasReadyInterface {
        fun onSubmitClicked(reasondId: String)
        fun skip()
    }

}