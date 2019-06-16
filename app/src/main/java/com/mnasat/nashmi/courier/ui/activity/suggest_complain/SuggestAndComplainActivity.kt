package com.mnasat.nashmi.courier.ui.activity.suggest_complain

import android.arch.lifecycle.Observer
import android.arch.lifecycle.ViewModelProviders
import android.support.v7.app.AppCompatActivity
import android.os.Bundle
import android.support.v4.content.ContextCompat
import android.support.v7.widget.LinearLayoutManager
import android.view.View
import android.widget.TextView
import android.widget.Toast
import com.jakewharton.rxbinding.widget.RxTextView
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.adapters.OrderNumberAdapter
import com.mnasat.nashmi.courier.model.complains.ComplainsModel
import com.mnasat.nashmi.courier.model.order_numbers.OrderNumbersResponse
import com.mnasat.nashmi.courier.ui.fragment.suggest_complain.SuggestAndComplainViewModel
import com.mnasat.nashmi.courier.utilis.NetworkingUtils
import kotlinx.android.synthetic.main.custom_toolbar.*
import kotlinx.android.synthetic.main.fragment_help.*
import rx.android.schedulers.AndroidSchedulers

const val COMPLAIN = 1
const val SUGGEST = 2

class SuggestAndComplainActivity : AppCompatActivity() ,View.OnClickListener, OrderNumberAdapter.OrderNumberItemClickListener{
    var ordersNumberList = ArrayList<OrderNumbersResponse>()
    var type = COMPLAIN  //1-->Complain
    private lateinit var viewModel: SuggestAndComplainViewModel
    private var modelRequest: ComplainsModel? = null
    // 2--> Suggest

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.fragment_help)

        ib_notification_main.visibility = View.GONE
        ib_menu_main_fragment.setImageDrawable(ContextCompat.getDrawable(this, R.drawable.ic_back))
        tvCustomToolbarText.text = getString(R.string.complains_suggestions)

        rvOrders.setHasFixedSize(true)
        rvOrders.layoutManager = LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)
        rvOrders.adapter = OrderNumberAdapter(ordersNumberList, this)

        checkTextChanges(etComplainAddress)
        checkTextChanges(etComment)

        viewModel = ViewModelProviders.of(this).get(SuggestAndComplainViewModel::class.java)
        viewModel.suggestResponse.observe(this, Observer {
            if (it != null) {
                progressBar.visibility = View.GONE
                btnSend.isEnabled = false
                Toast.makeText(this, it.message, Toast.LENGTH_SHORT).show()
                finish()
            }
        })

        orderNumbersContainer.setOnClickListener(this)
        tvComplain.setOnClickListener(this)
        tvSuggest.setOnClickListener(this)
        btnSend.setOnClickListener(this)
        ib_menu_main_fragment.setOnClickListener(this)
    }



    private fun checkTextChanges(view: TextView) {
        RxTextView.textChanges(view).observeOn(AndroidSchedulers.mainThread()).subscribe {
            if (view.text.toString().isNotEmpty())
                checkValidation()

            if (view == etComplainAddress)
                if (tvTitleError.visibility == View.VISIBLE) tvTitleError.visibility = View.GONE

            if (view == etComment) {
                if (tvCommentError.visibility == View.VISIBLE) tvCommentError.visibility = View.GONE
                tvNumber.text = "" + view.text.trim().length + "/300"
            }
        }
    }

    private fun checkValidation() {
        if (etComplainAddress.text.toString().trim().length >= 3 && etComment.text.toString().trim().length >= 15) {
            btnSend.background = ContextCompat.getDrawable(this, R.drawable.accept_button_bg)
        } else {
            btnSend.background = ContextCompat.getDrawable(this, R.drawable.unactive_btn_rounded_bg)
        }
    }

    private fun checkTextEntriesLength(): Boolean {
        var isTitleValid = true
        var isCommentValid = true
        if (etComplainAddress.text.toString().trim().length < 3) {
            tvTitleError.visibility = View.VISIBLE
            isTitleValid = false
        }
        if (etComment.text.toString().trim().length < 15) {
            tvCommentError.visibility = View.VISIBLE
            isCommentValid = false
        }
        return isTitleValid && isCommentValid

    }


    override fun onClick(v: View?) {
        when (v?.id) {
            R.id.ib_menu_main_fragment ->
                finish()

            R.id.orderNumbersContainer -> {
                if (rvOrders.visibility == View.VISIBLE) {
                    rvOrders.visibility = View.GONE
                    ivDownArrow.animate().rotation(360f).start()
                } else {
                    ivDownArrow.animate().rotation(180f).start()
                    rvOrders.visibility = View.VISIBLE
                }
            }
            R.id.tvComplain -> {
                type = COMPLAIN
                if (orderNumbersContainer.visibility == View.GONE)
                    orderNumbersContainer.visibility = View.VISIBLE
                activeAndDimmedBackground(tvComplain, tvSuggest)
                clearText()
            }
            R.id.tvSuggest -> {
                type = SUGGEST
                orderNumbersContainer.visibility = View.GONE
                activeAndDimmedBackground(tvSuggest, tvComplain)
                clearText()
            }
            R.id.btnSend -> {
                if (checkTextEntriesLength()) {
                    //complain
                    when (type) {
                       COMPLAIN -> {

                        }
                        //suggest
                        else -> if (NetworkingUtils.isNetworkConnected)
                            suggest()
                        else
                            Toast.makeText(this, getString(R.string.no_internet_connection), Toast.LENGTH_SHORT).show()
                    }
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
        activeView.background = ContextCompat.getDrawable(this, R.drawable.curved_yellow_bg)
        activeView.setTextColor(ContextCompat.getColor(this, R.color.white))
        dimmedView.background = ContextCompat.getDrawable(this, R.drawable.curved_white_bg)
        dimmedView.setTextColor(ContextCompat.getColor(this, R.color.outer_space))
    }

    private fun clearText() {
        etComplainAddress.setText("")
        etComment.setText("")
    }



    override fun onOrderNumberItemClick(position: Int, orderNumbersResponse: OrderNumbersResponse) {

    }

}
