package com.mnasat.nashmi.courier.ui.fragment.notifications

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.addCallback
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.model.notifications.NotificationsItem
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity
import com.mnasat.nashmi.courier.utilis.BACK
import kotlinx.android.synthetic.main.fragment_notifications.*


class NotificationsFragment : Fragment(), NotificationsAdapter.NotificationsItemClickListener {

    lateinit var rootView: View
    private var mAdapter: androidx.recyclerview.widget.RecyclerView.Adapter<*>? = null
    private lateinit var notifications: MutableList<NotificationsItem>
    private var mListener: OnNotificationsFragmentInteractionListener? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        rootView = inflater.inflate(R.layout.fragment_notifications, container, false)

        return rootView
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initNotificationList()
        requireActivity().onBackPressedDispatcher.addCallback(this, onBackPressed = {
            mListener?.onNotificationsFragmentInteraction(BACK)
        })


    }

    private fun initNotificationList(){
        rvNotifications.layoutManager = LinearLayoutManager(activity)
        notifications = mutableListOf()
        notifications.add(NotificationsItem())
        notifications.add(NotificationsItem())
        notifications.add(NotificationsItem())
        notifications.add(NotificationsItem())
        notifications.add(NotificationsItem())

        mAdapter = NotificationsAdapter(this, notifications)
        rvNotifications.adapter = mAdapter
    }


    override fun onResume() {
        super.onResume()
        (activity as MainActivity).setToolbarTitle(getString(R.string.notifications))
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
