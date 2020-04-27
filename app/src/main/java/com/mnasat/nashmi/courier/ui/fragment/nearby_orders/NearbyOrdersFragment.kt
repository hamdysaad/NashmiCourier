package com.mnasat.nashmi.courier.ui.fragment.nearby_orders

import android.content.Context
import android.os.Bundle
import android.os.Handler
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.addCallback
import androidx.fragment.app.Fragment
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProviders
import androidx.recyclerview.widget.LinearLayoutManager
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.model.driver_has_order_or_not_response.Response
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity
import com.mnasat.nashmi.courier.ui.multiple.other.FragmentLifecycle
import com.mnasat.nashmi.courier.ui.multiple.other.ListQueueAdapter
import com.mnasat.nashmi.courier.ui.multiple.other.setTapsBackground
import com.mnasat.nashmi.courier.utilis.NetworkingUtils
import com.xwray.groupie.GroupAdapter
import com.xwray.groupie.ViewHolder
import kotlinx.android.synthetic.main.fragment_nearby_orders.*

const val NEARBY = 1
const val HIGHEST_PRICE = 2

class NearbyOrdersFragment : Fragment()
        , View.OnClickListener
        , ListQueueAdapter.OnListQueueOrdersItemClickListener
        , FragmentLifecycle {


    private val TAG = NearbyOrdersFragment::class.java.simpleName
    private var listener: OnNearbyOrdersFragmentInteractionListener? = null
    private lateinit var viewModel: NearbyOrdersViewModel
    private var listQueueAdapter = GroupAdapter<ViewHolder>()
    private var listQueueData = ArrayList<Response>()
    private var listQueueType = NEARBY

    var rootView: View? = null
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        rootView = inflater.inflate(R.layout.fragment_nearby_orders, container, false)
        viewModel = ViewModelProviders.of(this).get(NearbyOrdersViewModel::class.java)
        return rootView
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        addlisteners()
        initListQueue()
        tvNearby.setOnClickListener(this)
        tvHighestPrice.setOnClickListener(this)
    }

    private fun addlisteners() {
        requireActivity().onBackPressedDispatcher.addCallback(this, onBackPressed = {
            activity!!.moveTaskToBack(true)
        })
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)

        if (!MainActivity.instance!!.isConnected) {
            rvListQueue.visibility = View.GONE
            emptyViewContainer.visibility = View.VISIBLE
            return
        }

        viewModel.getListQueue()
        Handler().postDelayed({
            requestListQueue(false)
        }, 200)

        observeListQueue()
        observeOnOrderRemoved()
        observeOnOrderAddedToListQueue()
    }


    private fun initListQueue() {
        listQueueData.clear()
        listQueueAdapter.clear()
        rvListQueue.apply {
            layoutManager = LinearLayoutManager(activity)
            adapter = listQueueAdapter
        }
    }


    private fun requestListQueue(isHighestPrice: Boolean) {
        if (NetworkingUtils.isNetworkConnected)
            viewModel.requestListQueue(isHighestPrice)
    }

    private fun observeListQueue() {
        viewModel.nearbyOrdersLiveData.observe(viewLifecycleOwner, Observer {
            if (it == null) return@Observer
            Log.d(TAG, "Order received")

            when {
                it.isEmpty() -> {
                    rvListQueue.visibility = View.GONE
                    emptyViewContainer.visibility = View.VISIBLE
                }
                else -> setListQueueData(it)
            }
        })
    }

    private fun observeOnOrderRemoved() {
        viewModel.listenToOrderRemovedFromQueue()
        viewModel.itemRemovedLiveData.observe(viewLifecycleOwner, Observer {
            if (it == null) return@Observer

            if (it) {
                Log.d(TAG, "Order removed")
                observeListQueue()
                when (listQueueType) {
                    NEARBY -> requestListQueue(false)
                    HIGHEST_PRICE -> requestListQueue(true)
                }
            }
        })
    }

    private fun observeOnOrderAddedToListQueue() {
        viewModel.listenToOrderAddedToListQueue()
        viewModel.itemAddedLiveData.observe(viewLifecycleOwner, Observer {
            if (it == null) return@Observer

            if (it) {
                Log.d(TAG, "Order added")
                observeListQueue()
                when (listQueueType) {
                    NEARBY -> requestListQueue(false)
                    HIGHEST_PRICE -> requestListQueue(true)
                }
            }
        })
    }

    private fun setListQueueData(listQueueOrders: ArrayList<Response>) {
        listQueueData.clear()
        listQueueAdapter.clear()
        listQueueData.addAll(listQueueOrders)
        listQueueData.map {
            listQueueAdapter.add(ListQueueAdapter(listQueueData, activity!!, null, this))
        }
        //   listQueueAdapter.notifyDataSetChanged()
//        viewModel.nearbyOrdersLiveData.removeObservers(viewLifecycleOwner)
    }

    override fun onClick(v: View?) {
        when (v) {
            tvNearby -> {
                if (listQueueType != NEARBY) {
                    listQueueType = NEARBY
                    observeListQueue()
                    requestListQueue(false)
                    setTapsBackground(tvNearby, tvHighestPrice, NEARBY, activity!!)
                }

            }
            tvHighestPrice -> {
                if (listQueueType != HIGHEST_PRICE) {
                    listQueueType = HIGHEST_PRICE
                    observeListQueue()
                    requestListQueue(true)
                    setTapsBackground(tvHighestPrice, tvNearby, HIGHEST_PRICE, activity!!)
                }
            }
        }
    }

    override fun onListQueueOrdersItemClick(position: Int) {
        listener?.onNearbyOrdersFragmentInteraction(listQueueData[position])
    }

    override fun onAttach(context: Context) {
        super.onAttach(context)
        if (context is OnNearbyOrdersFragmentInteractionListener) {
            listener = context
        } else {
            throw RuntimeException(context.toString() + " must implement OnFragmentInteractionListener")
        }
    }

    override fun onDetach() {
        super.onDetach()
        listener = null
    }


    interface OnNearbyOrdersFragmentInteractionListener {
        fun onNearbyOrdersFragmentInteraction(listQueueOrderDetails: Response)
    }

    override fun onPauseFragment() {

    }

    override fun onResumeFragment() {
        if (!isAdded)
            return
    }

}