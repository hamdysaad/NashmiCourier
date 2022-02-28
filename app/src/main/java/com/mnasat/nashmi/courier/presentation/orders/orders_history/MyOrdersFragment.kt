package com.mnasat.nashmi.courier.presentation.orders.orders_history


import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.fragment.app.viewModels
import androidx.lifecycle.ViewModelProviders
import androidx.lifecycle.lifecycleScope
import androidx.paging.LoadState
import androidx.recyclerview.widget.LinearLayoutManager
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.FragmentMyOrdersBinding
import com.mnasat.nashmi.courier.domain.models.responses.OrderItem
import com.mnasat.nashmi.courier.presentation.base.CourierBaseBackFragment
import com.mnasat.nashmi.courier.presentation.invoiceorder.OrderDetailsActivity
import com.mnasat.nashmi.courier.presentation.listeners.OnOrderListener
import com.mnasat.nashmi.courier.presentation.orders.orders_history.adapters.MyOrdersRecyclerAdapter
import com.mnasat.nashmi.courier.presentation.supportchat.SupportChatFragmentViewModel
import com.mnasat.nashmi.courier.presentation.utiles.NetworkingUtils
import com.mnasat.nashmi.courier.presentation.utiles.ORDER_ID
import kotlinx.android.synthetic.main.fragment_my_orders.*
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import org.koin.androidx.viewmodel.ext.android.viewModel
import timber.log.Timber


class MyOrdersFragment : CourierBaseBackFragment<FragmentMyOrdersBinding>(), OnOrderListener {

    private var myOrdersAdapter: MyOrdersRecyclerAdapter? = null
    val viewModel by viewModel<OrdersHistoryViewModel>()


    override fun onMyOrderItemClick(orderOrderItem: OrderItem) {
        if (orderOrderItem.orderStatus != null) {
            openOrderDetails(orderOrderItem.id)
        }
    }

    private fun openOrderDetails(orderId: String?) {
        startActivity(
            Intent(requireContext(), OrderDetailsActivity::class.java).putExtra(ORDER_ID, orderId)
        )
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initOrdersList()

    }


    private fun initOrdersList() {
        val layoutManager = LinearLayoutManager(activity)
        myOrdersAdapter = activity?.let { MyOrdersRecyclerAdapter(it, this) }
        rvMyOrders?.layoutManager = layoutManager
        rvMyOrders?.setHasFixedSize(true)
        rvMyOrders?.adapter = myOrdersAdapter

        myOrdersAdapter?.addLoadStateListener { loadState ->

            if (loadState.refresh is LoadState.Loading && !isDetached) {
                progressBar?.visibility = View.VISIBLE
            } else {
                progressBar?.visibility = View.GONE
            }

            if (loadState.source.refresh is LoadState.NotLoading &&
                loadState.append.endOfPaginationReached && (myOrdersAdapter?.itemCount ?: 0) < 1
            ) {
                noOrdersFound()

                // getting the error
                val error = when {
                    loadState.prepend is LoadState.Error -> loadState.prepend as LoadState.Error
                    loadState.append is LoadState.Error -> loadState.append as LoadState.Error
                    loadState.refresh is LoadState.Error -> loadState.refresh as LoadState.Error
                    else -> null
                }

                error?.let {
                    if (it.error.message != null)
                        if (it.error.message?.isNotEmpty() == true)
                            Toast.makeText(requireContext(), it.error.message, Toast.LENGTH_LONG)
                                .show()
                }
            }
        }


        lifecycleScope.launchWhenResumed {
            viewModel.ordersHistory.collect {
                myOrdersAdapter?.submitData(it)
            }
        }

    }


    private fun noOrdersFound() {
        progressBar?.visibility = View.GONE
        rvMyOrders?.visibility = View.GONE
        noData?.visibility = View.VISIBLE
    }

    override val title: String?
        get() = context?.getString(R.string.my_orders)

    override val layoutRes: Int
        get() = R.layout.fragment_my_orders

    override fun initUI(savedInstanceState: Bundle?) {
    }

}