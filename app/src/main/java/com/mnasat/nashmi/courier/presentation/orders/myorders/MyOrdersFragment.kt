package com.mnasat.nashmi.courier.presentation.orders.myorders


import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.lifecycle.ViewModelProviders
import androidx.lifecycle.lifecycleScope
import androidx.paging.LoadState
import androidx.recyclerview.widget.LinearLayoutManager
import base.shgardi.basestructure.App_base.toolbar.BackToolbarFragment
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.FragmentMyOrdersBinding
import com.mnasat.nashmi.courier.domain.models.responses.OrderItem
import com.mnasat.nashmi.courier.presentation.base.CourierBaseBackFragment
import com.mnasat.nashmi.courier.presentation.invoiceorder.OrderDetailsActivity
import com.mnasat.nashmi.courier.presentation.listeners.OnOrderListener
import com.mnasat.nashmi.courier.presentation.utiles.NetworkingUtils
import com.mnasat.nashmi.courier.presentation.utiles.ORDER_ID
import com.mnasat.nashmi.courier.ui.fragment.myorders.MyOrdersViewModel
import kotlinx.android.synthetic.main.fragment_my_orders.*
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import timber.log.Timber


class MyOrdersFragment : CourierBaseBackFragment<FragmentMyOrdersBinding>(), OnOrderListener {

    private var myOrdersAdapter: MyOrdersRecyclerAdapter? = null
    private lateinit var viewModel: MyOrdersViewModel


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
        viewModel = ViewModelProviders.of(this).get(MyOrdersViewModel::class.java)

        if (NetworkingUtils.isNetworkConnected) {
            lifecycleScope.launch {
                viewModel.getMyOrdersList().collectLatest {
                    Timber.d("order response is $it")
                    myOrdersAdapter?.submitData(it)
                }
            }
        } else
            Toast.makeText(activity, getString(R.string.no_internet_connection), Toast.LENGTH_SHORT)
                .show()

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