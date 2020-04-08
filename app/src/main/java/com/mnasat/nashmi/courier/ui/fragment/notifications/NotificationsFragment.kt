package com.mnasat.nashmi.courier.ui.fragment.notifications

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.addCallback
import androidx.core.view.GravityCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.LinearLayoutManager
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.model.notifications.NotificationsItem
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity
import com.mnasat.nashmi.courier.utilis.BACK
import com.mnasat.nashmi.courier.utilis.NetworkingUtils
import kotlinx.android.synthetic.main.fragment_notifications.*
import kotlinx.android.synthetic.main.layout_no_orders.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch


class NotificationsFragment : Fragment(), NotificationsAdapter.NotificationsItemClickListener {

    lateinit var rootView: View
    private var mAdapter: androidx.recyclerview.widget.RecyclerView.Adapter<*>? = null
    private lateinit var notifications: MutableList<NotificationsItem>
    private var mListener: OnNotificationsFragmentInteractionListener? = null
    val model by viewModels<NotificationsViewModel>()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        rootView = inflater.inflate(R.layout.fragment_notifications, container, false)

        return rootView
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setNoNotificationView()

        initNotificationList()

        requireActivity().onBackPressedDispatcher.addCallback(this, onBackPressed = {
            (activity as MainActivity).navController!!.popBackStack()
            (activity as MainActivity).navController!!.navigate(R.id.mainFragment)
            (activity as MainActivity).removeMarginBetweenToolbarAndFrag()

        })



        GlobalScope.launch(Dispatchers.Main) {
            if (!NetworkingUtils.isNetworkConnected) {
                include_no_notifications_fragment.visibility = View.GONE
                rvNotifications.visibility = View.GONE
                include_no_internet_notifications_fragment.visibility = View.VISIBLE
                return@launch
            }

            model.getNotifications()
        }


        model.notificationsResponse.observe(this, Observer {
            if (it.response.items.isEmpty()) {
                include_no_notifications_fragment.visibility = View.VISIBLE
                rvNotifications.visibility = View.GONE
                include_no_internet_notifications_fragment.visibility = View.GONE
                return@Observer
            }


            it.response.items.forEach { notificationItem ->
                notifications.add(notificationItem)
            }

            mAdapter!!.notifyDataSetChanged()
            include_no_notifications_fragment.visibility = View.GONE
            rvNotifications.visibility = View.VISIBLE
            include_no_internet_notifications_fragment.visibility = View.GONE
        })

        model.errorMesage.observe(this, Observer {
            Toast.makeText(activity, it, Toast.LENGTH_SHORT).show()
        })


    }

    private fun setNoNotificationView() {
        tv_no_my_orders_layout.text = getString(R.string.there_are_no_notification)
        tv_add_item_my_orders_layout.visibility = View.GONE
        btn_order_layout_no_orders.visibility = View.GONE
    }

    private fun initNotificationList() {
        rvNotifications.layoutManager = LinearLayoutManager(activity)
        notifications = mutableListOf()
        mAdapter = NotificationsAdapter(this, notifications)
        rvNotifications.adapter = mAdapter
    }


    override fun onResume() {
        super.onResume()
        (activity as MainActivity).setToolbarTitle(getString(R.string.notifications))
        if (isAdded) {
            (activity as MainActivity).isNotificationNavigationEnabled(false)
        }
    }

    override fun onStop() {
        super.onStop()
        if (activity is MainActivity)
            (activity as MainActivity).isNotificationNavigationEnabled(true)

    }

    override fun onAttach(context: Context) {
        super.onAttach(context)
        if (context is OnNotificationsFragmentInteractionListener) {
            mListener = context
        } else {
            throw RuntimeException("$context must implement OnFragmentInteractionListener")
        }
    }

    override fun onDetach() {
        super.onDetach()
        mListener = null
    }


    interface OnNotificationsFragmentInteractionListener {
        fun onNotificationsFragmentInteraction(type: Int)
    }


    override fun onNotificationsItemItemClick(position: Int, notifications: NotificationsItem) {

    }


}
