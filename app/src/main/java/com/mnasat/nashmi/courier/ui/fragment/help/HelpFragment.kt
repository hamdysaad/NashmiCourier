package com.mnasat.nashmi.courier.ui.fragment.help

import android.arch.lifecycle.Observer
import android.arch.lifecycle.ViewModelProviders
import android.os.Bundle
import android.support.v4.app.Fragment
import android.support.v4.content.ContextCompat
import android.support.v7.widget.LinearLayoutManager
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.TextView
import android.widget.Toast
import com.jakewharton.rxbinding.widget.RxTextView
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.adapters.OrderNumberAdapter
import com.mnasat.nashmi.courier.model.complains.ComplainsModel
import com.mnasat.nashmi.courier.model.order_numbers.OrderNumbersResponse
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity
import com.mnasat.nashmi.courier.utilis.NetworkingUtils
import com.mnasat.nashmi.courier.utilis.keyboardAdjustNothing
import com.mnasat.nashmi.courier.utilis.keyboardAdjustResize
import com.mnasat.nashmi.courier.utilis.showSuccessToast
import kotlinx.android.synthetic.main.fragment_help.*
import rx.android.schedulers.AndroidSchedulers

class HelpFragment : Fragment(), View.OnClickListener, OrderNumberAdapter.OrderNumberItemClickListener {
    var ordersNumberList = ArrayList<OrderNumbersResponse>()
    var type = 1  //1-->Complain
    // 2--> Suggest
    private lateinit var viewModel: HelpViewModel
    private var modelRequest: ComplainsModel? = null


    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_help, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        rvOrders.setHasFixedSize(true)
        rvOrders.layoutManager = LinearLayoutManager(activity, LinearLayoutManager.VERTICAL, false)
        rvOrders.adapter = OrderNumberAdapter(ordersNumberList, this)

        checkTextChanges(etComplainAddress)
        checkTextChanges(etComment)

        orderNumbersContainer.setOnClickListener(this)
        tvComplain.setOnClickListener(this)
        tvSuggest.setOnClickListener(this)
        btnSend.setOnClickListener(this)
    }


    override fun onResume() {
        super.onResume()
        if (isAdded) {
            keyboardAdjustResize(activity!!)
            (activity as MainActivity).setMarginBetweenToolbarAndFrag()
            (activity as MainActivity).setToolbarTitle(getString(R.string.complains_suggestions))
            (activity as MainActivity).showOrHideNotificationButton(false)
        }
    }

    override fun onStop() {
        super.onStop()
        keyboardAdjustNothing(activity!!)
    }

    private fun checkTextChanges(view: TextView) {
        RxTextView.textChanges(view).observeOn(AndroidSchedulers.mainThread()).subscribe {
            if (view.text.toString().isNotEmpty())
                checkValidation()

            if (view == etComment) tvNumber.text = "" + view.length() + "/300"
        }
    }

    private fun checkValidation() {
        if (etComplainAddress.text.toString().length >= 3 && etComment.text.toString().length >= 15) {
            btnSend.isEnabled = true
            btnSend.background = ContextCompat.getDrawable(activity!!, R.drawable.accept_button_bg)
        } else {
            btnSend.isEnabled = false
            btnSend.background = ContextCompat.getDrawable(activity!!, R.drawable.unactive_btn_rounded_bg)
        }
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        viewModel = ViewModelProviders.of(this).get(HelpViewModel::class.java)

        viewModel.suggestResponse.observe(this, Observer {
            if (it != null) {
                progressBar.visibility = View.GONE
                showSuccessToast(activity!!, it.message)
            }
        })
    }

    override fun onClick(v: View?) {
        when (v?.id) {
            R.id.orderNumbersContainer -> {
                if (rvOrders.visibility == View.VISIBLE) {
                    rvOrders.visibility = View.GONE
                    ivDownArrow.animate().rotation(360f).start();
                } else {
                    ivDownArrow.animate().rotation(180f).start();
                    rvOrders.visibility = View.VISIBLE
                }
            }
            R.id.tvComplain -> {
                type = 1
                if (orderNumbersContainer.visibility == View.GONE)
                    orderNumbersContainer.visibility = View.VISIBLE
                activeAndDimmedBackground(tvComplain, tvSuggest)
                clearText()
            }
            R.id.tvSuggest -> {
                type = 2
                orderNumbersContainer.visibility = View.GONE
                activeAndDimmedBackground(tvSuggest, tvComplain)
                clearText()
            }
            R.id.btnSend -> {
                //complain
                if (type == 1) {

                }
                //suggest
                else {
                    if (NetworkingUtils.isNetworkConnected)
                        suggest()
                    else
                        Toast.makeText(activity, getString(R.string.no_internet_connection), Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun suggest() {
        progressBar.visibility = View.VISIBLE
        modelRequest = ComplainsModel()
        modelRequest?.title = etComplainAddress.text.toString()
        modelRequest?.description = etComment.text.toString()
        viewModel.sendSuggest(modelRequest!!)
    }

    private fun activeAndDimmedBackground(activeView: TextView, dimmedView: TextView) {
        activeView.background = ContextCompat.getDrawable(activity!!, R.drawable.curved_yellow_bg)
        activeView.setTextColor(ContextCompat.getColor(activity!!, R.color.white))
        dimmedView.background = ContextCompat.getDrawable(activity!!, R.drawable.curved_white_bg)
        dimmedView.setTextColor(ContextCompat.getColor(activity!!, R.color.outer_space))
    }

    private fun clearText() {
        etComplainAddress.setText("")
        etComment.setText("")
    }

    override fun onOrderNumberItemClick(position: Int, orderNumbersResponse: OrderNumbersResponse) {

    }
}
