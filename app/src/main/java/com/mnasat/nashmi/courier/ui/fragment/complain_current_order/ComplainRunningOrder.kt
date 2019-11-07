package com.mnasat.nashmi.courier.ui.fragment.complain_current_order

import android.content.Context
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProviders
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.adapters.ComplainReasonsAdapter
import com.mnasat.nashmi.courier.adapters.RadioAdapter
import com.mnasat.nashmi.courier.model.complain_reasons.Response
import com.mnasat.nashmi.courier.model.complains.ComplainsModel
import com.mnasat.nashmi.courier.ui.activity.suggest_complain.SuggestAndComplainViewModel
import com.mnasat.nashmi.courier.ui.dialogs.ComplainCustomDialog
import com.mnasat.nashmi.courier.utilis.*
import io.intercom.android.sdk.Intercom
import kotlinx.android.synthetic.main.layout_complain_order.*

class ComplainRunningOrder : Fragment(), RadioAdapter.OnRadiobuttonItemClick, View.OnClickListener {

    override fun onClick(v: View?) {
        when (v) {
            btnSend -> {
                if (NetworkingUtils.isNetworkConnected) {
                    complain()
                }
            }

            ibCall -> {
                makeCall(this.activity!!, supportCallNumber)
            }

            ibChat -> {
                if (NetworkingUtils.isNetworkConnected) {
                    Intercom.client().displayMessenger()
                } else {
                    Toast.makeText(activity, getString(R.string.no_internet_connection), Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    override fun onRadioButtonItemClick(position: Int) {
        complainReasonId = reasonsList!![position].id.toString()
    }

    private var mListener: OnComplainRunningOrderInteractionListener? = null
    private var orderNumber = ""
    private var orderId = ""
    private var complainReasonId = ""
    private var supportCallNumber = ""
    private var orderType = 0
    private lateinit var viewModel: SuggestAndComplainViewModel
    private var modelRequest: ComplainsModel? = null
    private var complainReasonsAdapter: ComplainReasonsAdapter? = null
    private var reasonsList: ArrayList<Response>? = null

    var rootView: View? = null
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        rootView = inflater.inflate(R.layout.layout_complain_order, container, false)

        viewModel = ViewModelProviders.of(this).get(SuggestAndComplainViewModel::class.java)

        orderNumber = arguments!!.getString(ORDER_NUMBER)!!
        orderId = arguments!!.getString(ORDER_ID)!!
        orderType = arguments!!.getInt(ORDER_TYPE)
        supportCallNumber = arguments!!.getString(PHONE_NUMBER)!!

        return rootView
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initComplainReasonsList()

        btnSend.setOnClickListener(this)
        ibCall.setOnClickListener(this)
        ibChat.setOnClickListener(this)
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        if (NetworkingUtils.isNetworkConnected) {
            viewModel.getComplainReasonsList(orderType)
        }

        observeComplainReasons()
        observeSendComplainApiResponse()
    }

    private fun observeComplainReasons() {
        viewModel.complainReasonsLiveData.observe(viewLifecycleOwner, Observer {
            if (it == null) return@Observer

            reasonsList?.clear()
            reasonsList?.addAll(it.response)
            complainReasonsAdapter?.notifyDataSetChanged()
        })
    }


    private fun observeSendComplainApiResponse() {
        viewModel.suggestResponse.observe(viewLifecycleOwner, Observer {
            if (it == null) return@Observer

            val complainDialog = ComplainCustomDialog()
            complainDialog.showComplainDialog(orderNumber, activity!!)
        })
    }


    private fun initComplainReasonsList() {
        rvComplainReasons?.layoutManager = androidx.recyclerview.widget.LinearLayoutManager(context)
        complainReasonsAdapter = ComplainReasonsAdapter(activity!!, reasonsList!!, this)
        rvComplainReasons?.adapter = complainReasonsAdapter
    }

    private fun complain() {
        modelRequest = ComplainsModel()
        modelRequest?.description = etComment.text.toString()
        modelRequest?.orderId = orderId
        modelRequest?.ComplaintTypeId = complainReasonId
        viewModel.sendComplain(modelRequest!!)
    }


    override fun onAttach(context: Context) {
        super.onAttach(context)
        if (context is OnComplainRunningOrderInteractionListener) {
            mListener = context
        } else {
            throw RuntimeException(context.toString() + " must implement OnFragmentInteractionListener")
        }
    }

    override fun onDetach() {
        super.onDetach()
        mListener = null
    }


    interface OnComplainRunningOrderInteractionListener {
        fun onComplainRunningOrderInteraction()
    }

}
