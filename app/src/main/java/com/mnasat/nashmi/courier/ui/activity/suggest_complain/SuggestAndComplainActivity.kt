package com.mnasat.nashmi.courier.ui.activity.suggest_complain

import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProviders
import android.content.Intent
import android.graphics.Rect
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.appizona.yehiahd.fastsave.FastSave
import com.jakewharton.rxbinding.widget.RxTextView
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.adapters.OrderNumberAdapter
import com.mnasat.nashmi.courier.model.complains.ComplainsModel
import com.mnasat.nashmi.courier.model.orders_id.Response
import com.mnasat.nashmi.courier.ui.activity.base.BaseActivity
import com.mnasat.nashmi.courier.utilis.*
import kotlinx.android.synthetic.main.custom_toolbar.ib_menu_main_fragment
import kotlinx.android.synthetic.main.custom_toolbar.ibNotification
import kotlinx.android.synthetic.main.custom_toolbar.tvCustomToolbarText
import kotlinx.android.synthetic.main.fragment_help.*
import kotlinx.android.synthetic.main.suggest_complain_toolbar.*
import rx.android.schedulers.AndroidSchedulers

const val COMPLAIN = 1
const val SUGGEST = 2

class SuggestAndComplainActivity : BaseActivity(), View.OnClickListener, OrderNumberAdapter.OrderNumberItemClickListener {

    override fun onOrderNumberItemClick(position: Int, orderDetails: Response) {
        this.orderId = orderDetails.id
        tvOrderNumber.text = orderDetails.orderNumber
        hideList()
        tvOrderIdError.visibility = View.GONE
    }

    var ordersNumberList = ArrayList<Response>()
    var type = COMPLAIN
    private lateinit var viewModel: SuggestAndComplainViewModel
    private var modelRequest: ComplainsModel? = null
    private var orderId = ""
    private var adapter: OrderNumberAdapter? = null
    private var isValied = false
    private var chatActionsIntent: Intent? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.fragment_help)

        ibNotification.visibility = View.GONE
        ib_menu_main_fragment.setImageDrawable(ContextCompat.getDrawable(this, R.drawable.ic_back))
        tvCustomToolbarText.text = getString(R.string.complains_suggestions)


        when (getAppLanguage()) {
            "en-US" -> {
              //  ib_menu_main_fragment.rotationY = -180f
            }
            "ar-SA" -> {
                ib_menu_main_fragment.rotationY = 180f
            }
        }

        initOrdersList()

        chatActionsIntent = intent
        if (chatActionsIntent?.getStringExtra(MAKE_COMPLAINT_BUNDLE) == FROM_CHAT_ACTIONS) {
            complainAndSuggestContainer.visibility = View.GONE
            rvOrders.visibility = View.GONE
            orderNumbersContainer.visibility = View.GONE
            orderId = FastSave.getInstance().getString(ORDER_ID, "")
            orderNumber.visibility = View.VISIBLE
            orderNumber.text = FastSave.getInstance().getString(ORDER_NUMBER, "")
        }
        checkTextChanges(etComplainAddress)
        checkTextChanges(etComment)

        viewModel = ViewModelProviders.of(this).get(SuggestAndComplainViewModel::class.java)
        //observer for both suggest and complain
        viewModel.suggestResponse.observe(this, Observer {
            if (it != null) {
                progressBar.visibility = View.GONE
                btnSend.isEnabled = false
                Toast.makeText(this, it.message, Toast.LENGTH_SHORT).show()
                finish()
            }
        })

        val defaultTxtColor = tvOrderNumber.textColors
        viewModel.observedOrdersIdResponse.observe(this, Observer {
            if (it == null || it.response == null) return@Observer
            when {
                it.response.size > 0 -> {
                    ordersNumberList.clear()
                    tvOrderNumber.text = getString(R.string.order_number)
                    ordersNumberList.addAll(it.response)
                    adapter!!.notifyDataSetChanged()
                    tvOrderNumber.setTextColor(defaultTxtColor)
                    showList()
                }
                else -> {
                    hideList()
                    tvOrderNumber.text = getString(R.string.no_orders_found)
                    tvOrderNumber.setTextColor(ContextCompat.getColor(this, R.color.jasper))
                    Toast.makeText(this, getString(R.string.no_orders_found), Toast.LENGTH_SHORT).show()
                }
            }
        })

        viewModel.observeResponseMessage.observe(this, Observer {
            if (it != null)
                Toast.makeText(this, it, Toast.LENGTH_SHORT).show()
        })

        viewModel.suggestStatusCode.observe(this, Observer {
            if (it != null && (it == 400 || it == 500))
                Toast.makeText(this, getString(R.string.something_went_wrong), Toast.LENGTH_SHORT).show()
        })

        checkKeypadVisibility()
        orderNumbersContainer.setOnClickListener(this)
        tvComplain.setOnClickListener(this)
        tvSuggest.setOnClickListener(this)
        btnSend.setOnClickListener(this)
        ib_menu_main_fragment.setOnClickListener(this)
    }

    private fun checkKeypadVisibility() {
        //check keypad visibility
        rootView.viewTreeObserver.addOnGlobalLayoutListener {
            val r = Rect()
            rootView.getWindowVisibleDisplayFrame(r)
            val screenHeight = rootView.rootView.height
            val keypadHeight = screenHeight - r.bottom
            if (keypadHeight > screenHeight * 0.15) {
                if (rvOrders.visibility == View.VISIBLE) {
                    dummyView.visibility = View.GONE
                } else {
                    dummyView.visibility = View.INVISIBLE
                    btnSend.visibility = View.INVISIBLE
                }
            } else {
                dummyView.visibility = View.GONE
                btnSend.visibility = View.VISIBLE
            }
        }
    }

    private fun initOrdersList() {
        rvOrders.setHasFixedSize(true)
        rvOrders.layoutManager = LinearLayoutManager(this, RecyclerView.VERTICAL, false)
        adapter = OrderNumberAdapter(ordersNumberList, this)
        rvOrders.adapter = adapter
    }

    private fun suggest() {
        progressBar.visibility = View.VISIBLE
        modelRequest = ComplainsModel()
        modelRequest?.title = etComplainAddress.text.toString()
        modelRequest?.description = etComment.text.toString()
        viewModel.sendSuggest(modelRequest!!)
    }

    private fun getOrdersIds() {
        if (NetworkingUtils.isNetworkConnected)
            viewModel.getOrdersIds()
        else
            Toast.makeText(this, getString(R.string.no_internet_connection), Toast.LENGTH_SHORT).show()
    }

    private fun complain() {
        progressBar.visibility = View.VISIBLE
        modelRequest = ComplainsModel()
        modelRequest?.title = etComplainAddress.text.toString()
        modelRequest?.description = etComment.text.toString()
        modelRequest?.orderId = orderId
        viewModel.sendComplain(modelRequest!!)
    }


    override fun onClick(v: View?) {
        when (v) {
            ib_menu_main_fragment ->
                finish()

            orderNumbersContainer -> {
                ordersNumberList.clear()
                if (rvOrders.visibility == View.VISIBLE) {
                    hideList()
                } else {
                    getOrdersIds()
                }
            }
            tvComplain -> {
                type = COMPLAIN
                when {
                    chatActionsIntent != null && chatActionsIntent?.getStringExtra(MAKE_COMPLAINT_BUNDLE) == FROM_CHAT_ACTIONS ->
                        orderNumbersContainer.visibility == View.GONE

                    orderNumbersContainer.visibility == View.GONE ->
                        orderNumbersContainer.visibility = View.VISIBLE
                }
                activeAndDimmedBackground(tvComplain, tvSuggest)
                clearText()
            }
            tvSuggest -> {
                type = SUGGEST
                orderNumbersContainer.visibility = View.GONE
                activeAndDimmedBackground(tvSuggest, tvComplain)
                clearText()
            }
            btnSend -> {
                if (checkTextEntriesLength()) {
                    when (type) {
                        //complain
                        COMPLAIN -> {
                            if (isValied && orderId != "") {
                                if (orderNumbersContainer.visibility == View.VISIBLE) {
                                    if (tvOrderNumber.text != getString(R.string.order_number)) {
                                        if (NetworkingUtils.isNetworkConnected)
                                            complain()
                                        else
                                            Toast.makeText(this, getString(R.string.no_internet_connection), Toast.LENGTH_SHORT).show()
                                    }else{
                                        tvOrderIdError.visibility = View.VISIBLE
                                    }
                                } else{

                                    if (NetworkingUtils.isNetworkConnected)
                                        complain()
                                    else
                                        Toast.makeText(this, getString(R.string.no_internet_connection), Toast.LENGTH_SHORT).show()
                                }

                            } else {
                                tvOrderIdError.visibility = View.VISIBLE
                            }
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


    private fun checkTextChanges(view: TextView) {
        RxTextView.textChanges(view).observeOn(AndroidSchedulers.mainThread()).subscribe {
            if (rvOrders.visibility == View.VISIBLE) hideList()

            if (view.text.toString().isNotEmpty()) checkValidation()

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
            isValied = true
        } else {
            btnSend.background = ContextCompat.getDrawable(this, R.drawable.unactive_btn_rounded_bg)
            isValied = false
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

    private fun hideList() {
        ivDownArrow.animate().rotation(360f).start()
        rvOrders.visibility = View.GONE
    }

    private fun showList() {
        ivDownArrow.animate().rotation(180f).start()
        rvOrders.visibility = View.VISIBLE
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
}
