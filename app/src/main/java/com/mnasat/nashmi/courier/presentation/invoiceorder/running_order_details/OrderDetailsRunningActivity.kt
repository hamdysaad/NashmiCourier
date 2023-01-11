package com.mnasat.nashmi.courier.presentation.invoiceorder.running_order_details

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import androidx.activity.viewModels
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.makeramen.roundedimageview.RoundedImageView
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.ActivityOrderDetailsRunningBinding
import com.mnasat.nashmi.courier.presentation.invoiceorder.InvoiceOrderProductsAdapter
import com.mnasat.nashmi.courier.presentation.invoiceorder.InvoiceOrderViewModel
import com.mnasat.nashmi.courier.presentation.models.*
import com.mnasat.nashmi.courier.presentation.orders.FinalOrderDetailsAdapter
import com.mnasat.nashmi.courier.presentation.utiles.*
import com.shgardi.basecore.data.utils.imageCatalogUrl
import com.shgardi.basecore.data.utils.imageOrderingURL
import com.shgardi.basecore.presentation.bases.BaseActivity
import com.shgardi.network.Status
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.*

@AndroidEntryPoint
class OrderDetailsRunningActivity : BaseActivity<ActivityOrderDetailsRunningBinding>() {

    private lateinit var rvExtraStoreItems: RecyclerView
    private lateinit var rvMainItems: RecyclerView
    private lateinit var image_view_billing: RoundedImageView
    private lateinit var ivBack: ImageView
    private lateinit var layout_products: ConstraintLayout
    private lateinit var layout_invoice_image_container: ConstraintLayout
    val orderViewModel: InvoiceOrderViewModel by viewModels()
    var order: Order? = Order()
    private var invoiceOrderProductsAdapter: InvoiceOrderProductsAdapter? = null
    private var extraStoreInvoiceOrderProductsAdapter: InvoiceOrderProductsAdapter? = null
    override val layoutRes: Int
        get() = R.layout.activity_order_details_running

    override fun initUI(savedInstanceState: Bundle?) {
        val orderId = intent?.getStringExtra(ORDER_ID)
        val isRunning = intent?.getBooleanExtra(IS_RUNNING, false)

        layout_invoice_image_container = binding.layoutInvoiceImageContainer
        layout_products = binding.layoutProducts
        ivBack = binding.includeViewToolBar.ivBack
        image_view_billing = binding.imageViewBilling
        rvMainItems = binding.rvMainItems
        rvExtraStoreItems = binding.rvExtraStoreItems

        orderViewModel.getOrderDetails.value = Pair(orderId ?: "", isRunning ?: false)

        orderViewModel.orderDetails.observe(this@OrderDetailsRunningActivity) {
            when (it.status) {
                Status.LOADING -> {
                }
                Status.SUCCESS -> {
                    if (it.data?.response != null)
                        order = it?.data?.response?.order ?: Order()
                    val result = NewRunningOrderDetailsInvoiceUiState(order)
                    binding.orderDetails = result
                    binding.activity = this@OrderDetailsRunningActivity
                    binding.order = order
                    setUi()

                }
                else -> {
                    doToast(
                        this,
                        String.format(Locale.ENGLISH, getString(R.string.api_limit_msg), 10)
                    )
                    finish()
                }
            }
        }
        ivBack.setOnClickListener { onBackPressed() }
    }


    private fun setUi() {
        setInvoice()
        inflateOrderItems()
    }

    private fun inflateOrderItems() {
        val items = arrayListOf<Item>()
        val extraItems = arrayListOf<Item>()

        if (!order?.items.isNullOrEmpty())
            order?.items?.forEach {
                it.itemDetailsModel = Parser.parseItemDetails(
                    it.itemDetail
                        ?: ""
                )

                if (it.isExtra == true)
                    extraItems.add(it) else items.add(it)
            }
        else
            layout_products.visibility = View.GONE

        initListItems(items, extraItems)
    }

    private fun setInvoice() {
        if (!order?.invoiceImageUrl.isNullOrEmpty()) {
            layout_invoice_image_container.visibility = View.VISIBLE
            Glide.with(this@OrderDetailsRunningActivity)
                .load(imageOrderingURL.plus(order?.invoiceImageUrl))
                .into(image_view_billing)
        }
    }

    fun setNotes(): String? {
        return if (order?.notes.isNullOrBlank()) getString(R.string.no_notes) else order?.notes
    }

    private fun initListItems(items: ArrayList<Item>, extraItems: ArrayList<Item>) {
        if (!items.isNullOrEmpty()) {
            if (order?.isFood() == true) {
                CoroutineScope(Dispatchers.IO).launch {
                    val finalList = withContext(Dispatchers.IO) {
                        val mainList = mutableListOf<CustomOrderItemHandler>()
                        items.forEach { item ->
                            val itemsModel: ItemDetailsModel? = item.itemDetailsModel
                            val additions = mutableListOf<ItemModel>()
                            itemsModel?.additions?.let { additions.addAll(it) }
                            itemsModel?.options?.let { additions.addAll(it) }

                            mainList.add(
                                CustomOrderItemHandler(
                                    additions = additions,
                                    removals = itemsModel?.removes,
                                    note = item.note,
                                    itemName = itemsModel?.info?.getName(),
                                    quantity = item.quantity,
                                    sandwichPrice = itemsModel?.skus?.get(0)?.priceAfterDiscount,
                                    totalPrice = itemsModel?.price,
                                    image = handleImageUrl(item.imageUrl),
                                    sandSize = itemsModel?.skus?.get(0)?.localizedName?.getName()
                                )
                            )
                        }
                        mainList
                    }
                    withContext(Dispatchers.Main) {
                        rvMainItems?.layoutManager = LinearLayoutManager(
                            this@OrderDetailsRunningActivity,
                            RecyclerView.VERTICAL,
                            false
                        )
                        rvMainItems?.adapter =
                            FinalOrderDetailsAdapter(finalList, this@OrderDetailsRunningActivity)
                    }
                }
            }
            else {
                rvMainItems?.layoutManager = LinearLayoutManager(this, RecyclerView.VERTICAL, false)
                invoiceOrderProductsAdapter =
                    InvoiceOrderProductsAdapter(items, this, order?.orderType ?: 0)
                rvMainItems?.adapter = invoiceOrderProductsAdapter
            }
        }
        if (!extraItems.isNullOrEmpty()) {
            if (order?.isFood() == false) {
                rvExtraStoreItems.visibility = View.VISIBLE
                rvExtraStoreItems?.layoutManager = LinearLayoutManager(this)
                extraStoreInvoiceOrderProductsAdapter = InvoiceOrderProductsAdapter(
                    extraItems, this, order?.orderType
                        ?: 0
                )
                rvExtraStoreItems?.adapter = extraStoreInvoiceOrderProductsAdapter
            }
        }
    }

    companion object {
        fun start(context: Context, id: String, isRunning: Boolean) {
            context.startActivity(Intent(context, OrderDetailsRunningActivity::class.java).apply {
                putExtra(ORDER_ID, id)
                putExtra(IS_RUNNING, isRunning)

            })
        }
    }
}