package com.mnasat.nashmi.courier.presentation.orders.myorders


import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.addCallback
import androidx.lifecycle.ViewModelProviders
import androidx.lifecycle.lifecycleScope
import androidx.paging.LoadState
import androidx.recyclerview.widget.LinearLayoutManager
import com.appizona.yehiahd.fastsave.FastSave
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.domain.models.responses.OrderItem
import com.mnasat.nashmi.courier.presentation.MainActivity
import com.mnasat.nashmi.courier.presentation.listeners.OnOrderListener
import com.mnasat.nashmi.courier.presentation.utiles.DRIVER_DOESNT_HAVE_ORDER
import com.mnasat.nashmi.courier.presentation.utiles.DRIVER_HAS_ORDER_ASSIGNED
import com.mnasat.nashmi.courier.presentation.utiles.NetworkingUtils
import com.mnasat.nashmi.courier.presentation.utiles.ORDER_ID
import com.mnasat.nashmi.courier.ui.fragment.myorders.MyOrdersViewModel
import kotlinx.android.synthetic.main.fragment_my_orders.*
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import timber.log.Timber


class MyOrdersFragment : androidx.fragment.app.Fragment(), OnOrderListener {

    private var myOrdersAdapter: MyOrdersRecyclerAdapter? = null
    private lateinit var viewModel: MyOrdersViewModel
    private var mListener: OnMyOrdersFragmentInteractionListener? = null


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_my_orders, container, false)
    }


    override fun onMyOrderItemClick(orderOrderItem: OrderItem) {
        if (orderOrderItem.orderStatus != null) {
            when (orderOrderItem.id) {
                FastSave.getInstance()
                    .getString(ORDER_ID, "Driver_has_Order") ->
                    mListener?.onMyOrdersFragmentInteraction(
                        DRIVER_HAS_ORDER_ASSIGNED,
                        orderOrderItem.id!!
                    )
                else -> mListener?.onMyOrdersFragmentInteraction(
                    DRIVER_DOESNT_HAVE_ORDER,
                    orderOrderItem.id!!
                )
            }
        }
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        (activity as MainActivity).hideNotificationIcon()
        requireActivity().onBackPressedDispatcher.addCallback(this, onBackPressed = {
            (activity as MainActivity).navController.popBackStack()
            (activity as MainActivity).navController.navigate(R.id.mainFragment)
        })

        initOrdersList()
    }


    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        viewModel = ViewModelProviders.of(this).get(MyOrdersViewModel::class.java)

        if (NetworkingUtils.isNetworkConnected) {
            // Make sure we cancel the previous job before creating a new one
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
        rvMyOrders.layoutManager = layoutManager
        rvMyOrders.setHasFixedSize(true)
        rvMyOrders.adapter = myOrdersAdapter

        myOrdersAdapter?.addLoadStateListener { loadState ->

            if (loadState.refresh is LoadState.Loading) {
                progressBar.visibility = View.VISIBLE
            } else {
                progressBar.visibility = View.GONE
            }

            if (loadState.source.refresh is LoadState.NotLoading &&
                loadState.append.endOfPaginationReached && myOrdersAdapter?.itemCount!! < 1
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
                        if (it.error.message!!.isNotEmpty())
                            Toast.makeText(requireContext(), it.error.message, Toast.LENGTH_LONG)
                                .show()
                }
            }

        }
    }


    override fun onResume() {
        super.onResume()
        (activity as MainActivity).setToolbarTitle(getString(R.string.my_orders))
    }


    override fun onAttach(context: Context) {
        super.onAttach(context)
        if (context is OnMyOrdersFragmentInteractionListener) {
            mListener = context
        } else {
            throw RuntimeException("$context must implement OnFragmentInteractionListener")
        }
    }

    override fun onDetach() {
        super.onDetach()
        mListener = null
    }


    interface OnMyOrdersFragmentInteractionListener {
        fun onMyOrdersFragmentInteraction(type: String, orderId: String)
    }

    private fun noOrdersFound() {
        progressBar.visibility = View.GONE
        rvMyOrders.visibility = View.GONE
        noData.visibility = View.VISIBLE
    }

}