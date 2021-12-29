package com.mnasat.nashmi.courier.presentation.complainorder

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProviders
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.utils.callUs
import com.jakewharton.rxbinding.widget.RxTextView
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.clean.presentation.order_process.handlers.NavigationHandler
import com.mnasat.nashmi.courier.domain.models.requests.ComplainsRequest
import com.mnasat.nashmi.courier.domain.models.responses.ComplainReasonsResponse
import com.mnasat.nashmi.courier.presentation.base.BaseFragment
import com.mnasat.nashmi.courier.presentation.dialog.ComplainCustomDialog
import com.mnasat.nashmi.courier.presentation.models.LauncherType
import com.mnasat.nashmi.courier.presentation.suggestcomplain.SuggestAndComplainViewModel
import com.mnasat.nashmi.courier.presentation.supportchat.startSupportChat
import com.mnasat.nashmi.courier.presentation.utiles.*
import com.mnasat.nashmi.courier.utilis.*
import kotlinx.android.synthetic.main.layout_complain_order.*
import org.koin.android.ext.android.inject
import rx.android.schedulers.AndroidSchedulers
import java.util.concurrent.TimeUnit

class ComplainRunningOrderFragment : BaseFragment(), RadioAdapter.OnRadiobuttonItemClick,
    View.OnClickListener {

    override fun onClick(v: View?) {
        when (v) {
            btnSend -> {
                if (NetworkingUtils.isNetworkConnected) {
                    when {
                        isValidReason && isValidDescription -> complain()
                        !isValidDescription -> Toast.makeText(
                            requireActivity(),
                            getString(R.string.minimum_destrcition),
                            Toast.LENGTH_SHORT
                        ).show()
                        !isValidReason -> Toast.makeText(
                            requireActivity(),
                            getString(R.string.select_complain_reason),
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }

            ibCall -> {
                supportCallNumber?.let {
                    activity?.let { it1 ->
                        makeCallInFragment(
                            it1,
                            it,
                            this
                        )
                    }
                }
            }

            ibChat -> {
                if (NetworkingUtils.isNetworkConnected) {
                    NavigationHandler.navigateToCustomerSupport(requireActivity())
                } else {
                    Toast.makeText(
                        activity,
                        getString(R.string.no_internet_connection),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    override fun onRadioButtonItemClick(position: Int) {
        try {
            complainReasonId = reasonsList[position].id.toString()
            complainTitle = reasonsList[position].name!!
            isValidReason = true
            if (isValidDescription) {
                btnSend.background =
                    ContextCompat.getDrawable(requireActivity(), R.drawable.active_btn_rounded_bg)
            }
        } catch (e: Exception) {
        }

    }

    private var mListener: OnComplainRunningOrderInteractionListener? = null
    private var orderNumber: String? = null
    private var orderId: String? = null
    private var complainReasonId: String? = null
    private var supportCallNumber: String? = null
    private var orderType: Int? = null
    private val viewModel: SuggestAndComplainViewModel by inject()
    private var requestRequest: ComplainsRequest? = null
    private var complainReasonsAdapter: ComplainReasonsAdapter? = null
    private var reasonsList: ArrayList<ComplainReasonsResponse> = ArrayList()
    private var complainTitle = ""
    private var isValidDescription = false
    private var isValidReason = false

    var rootView: View? = null
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        rootView = inflater.inflate(R.layout.layout_complain_order, container, false)


        orderNumber = arguments?.getString(ORDER_NUMBER)
        orderId = arguments?.getString(ORDER_ID)
        orderType = arguments?.getInt(ORDER_TYPE)
        supportCallNumber = arguments?.getString(PHONE_NUMBER)


        return rootView
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initComplainReasonsList()
        checkValidation()

        btnSend.setOnClickListener(this)
        ibCall.setOnClickListener(this)
        ibChat.setOnClickListener(this)
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        if (NetworkingUtils.isNetworkConnected) {
            orderType?.let { viewModel.getComplainReasonsList(it) }
        }

        observeComplainReasons()
        observeSendComplainApiResponse()
    }

    private fun observeComplainReasons() {
        viewModel.getComplainReasonsLiveData.observe(viewLifecycleOwner, Observer {

            when (it.status) {
                Status.SUCCESS -> {
                    hideDialogLoading()
                    reasonsList.clear()
                    it.data?.let { it1 -> reasonsList.addAll(it1) }
                    complainReasonsAdapter?.notifyDataSetChanged()
                }

                Status.ERROR ->{
                    hideDialogLoading()
                    getString(R.string.anErrorOccured).let { it1 -> doToast(requireContext(), it1, Toast.LENGTH_SHORT) }
                }
                Status.LOADING -> showDialogLoading()
                Status.EMPTY -> TODO()
            }

        })
    }

    private fun checkValidation() {
        RxTextView.textChanges(etComment!!).debounce(0, TimeUnit.SECONDS)
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe {
                isValidDescription = etComment!!.text.toString().trim().length >= 15

                when {
                    isValidReason && isValidDescription -> btnSend.background =
                        ContextCompat.getDrawable(
                            requireActivity(),
                            R.drawable.active_btn_rounded_bg
                        )
                    else -> btnSend.background = ContextCompat.getDrawable(
                        requireActivity(),
                        R.drawable.unactive_btn_rounded_bg
                    )
                }
            }
    }


    private fun observeSendComplainApiResponse() {
        viewModel.suggestResponse.observe(viewLifecycleOwner, Observer {
            if (it == null) return@Observer

            val complainDialog = ComplainCustomDialog()
            orderNumber?.let { it1 -> complainDialog.showComplainDialog(it1, requireActivity()) }
        })
    }


    private fun initComplainReasonsList() {
        rvComplainReasons?.layoutManager = androidx.recyclerview.widget.LinearLayoutManager(context)
        complainReasonsAdapter = activity?.let { ComplainReasonsAdapter(it, reasonsList, this) }
        rvComplainReasons?.adapter = complainReasonsAdapter
    }

    private fun complain() {
        requestRequest = ComplainsRequest()
        requestRequest?.description = etComment.text.toString()
        requestRequest?.title = complainTitle
        requestRequest?.orderId = orderId
        requestRequest?.ComplaintTypeId = complainReasonId
        viewModel.sendComplain(requestRequest!!)
    }


    override fun onAttach(context: Context) {
        super.onAttach(context)
        if (context is OnComplainRunningOrderInteractionListener) {
            mListener = context
        } else {
//            throw RuntimeException(context.toString() + " must implement OnFragmentInteractionListener")
        }
    }

    override fun onDetach() {
        super.onDetach()
        mListener = null
    }


    interface OnComplainRunningOrderInteractionListener {
        fun onComplainRunningOrderInteraction()
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        when (requestCode) {
            REQUEST_CALL_PERMISSIONS -> {
                orderId?.let { call(requireActivity(), it) }
            }
        }

    }

    companion object {
        fun newInstance(orderNumber: String?, orderId: String?, orderType: Int?) =
            ComplainRunningOrderFragment().apply {
                arguments = Bundle().apply {
                    putString(
                        ORDER_NUMBER, orderNumber
                    )
                    putString(
                        ORDER_ID, orderId
                    )
                    putInt(
                        ORDER_TYPE, orderType ?: OrderType.FOOD.type
                    )
                    putString(
                        PHONE_NUMBER, callUs
                    )
                }
            }
    }

}
