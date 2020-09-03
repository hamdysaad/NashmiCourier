package com.mnasat.nashmi.courier.ui.fragment.notifications

import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.addCallback
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.RecyclerView
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.model.notifications.NotificationsItem
import com.mnasat.nashmi.courier.ui.activity.base.BaseFragment
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity
import com.mnasat.nashmi.courier.utilis.doToast
import com.mnasat.nashmi.courier.utilis.isInternetConnected
import com.mnasat.nashmi.notifications.NotificationGroupAdapter
import com.mnasat.nashmi.notifications.NotificationItemAdapter
import kotlinx.android.synthetic.main.fragment_notifications.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import timber.log.Timber


class NotificationsFragment : BaseFragment(),
        NotificationItemAdapter.NotificationsItemClickListener {


    private var mainActivity: MainActivity? = null
    private lateinit var rootView: View
    private lateinit var mAdapterNotification: NotificationGroupAdapter
    val model by viewModels<NotificationsViewModel>()
    var hasNextPage: Boolean = false


    override fun onCreateView(
            inflater: LayoutInflater, container: ViewGroup?,
            savedInstanceState: Bundle?
    ): View? {
        rootView = inflater.inflate(R.layout.fragment_notifications, container, false)


        return rootView
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        showDialogLoading()

        initRecyclerView()

        requireActivity().onBackPressedDispatcher.addCallback(this, onBackPressed = {
            if (MainActivity.instance!!.navController != null)
                MainActivity.instance!!.navController?.popBackStack()
        })


        GlobalScope.launch(Dispatchers.Main) {

            checkInternetConnection(
                    action = {

                        model.extractedItems.postValue(mutableMapOf())
                        Timber.d("getNotifications")
                        model.isRequesting.value = true
                        showDialogLoading()
                        model.getNotifications()

                    },
                    onDisconnected = {
                        include_no_internet_notifications_fragment.visibility = View.GONE
                        rv_notifications_fragments.visibility = View.GONE
                        include_no_internet_notifications_fragment.visibility = View.VISIBLE
                    })
        }

        if (view != null) {
            model.hasNextPage.observe(viewLifecycleOwner, Observer {
                hasNextPage = it
            })
        }

        model.extractedItems.observe(viewLifecycleOwner, Observer {

            hideDialogLoading()

            if (it.isEmpty()) {
                include_no_internet_notifications_fragment.visibility = View.VISIBLE
                rv_notifications_fragments.visibility = View.GONE
                include_no_internet_notifications_fragment.visibility = View.GONE
                return@Observer
            }
            Timber.d( "size %s", it.size)
            mAdapterNotification.setNotifications(it)
            include_no_internet_notifications_fragment.visibility = View.GONE
            rv_notifications_fragments.visibility = View.VISIBLE

            include_no_internet_notifications_fragment.visibility = View.GONE
        })

        model.errorSingleLiveEvent.observe(viewLifecycleOwner, Observer {
            doToast(requireContext(), getString(it))
        })


    }

    private fun initRecyclerView() {

        try {
            rv_notifications_fragments.layoutManager = androidx.recyclerview.widget.LinearLayoutManager(activity)
            rv_notifications_fragments?.setHasFixedSize(true)
            rv_notifications_fragments?.addOnScrollListener(object :
                    RecyclerView.OnScrollListener() {
                override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
                    if (rv_notifications_fragments?.canScrollVertically(1) == false) {
                        if (!hasNextPage)
                            return
                        if (!model.isRequesting.value!!) {
                            model.isRequesting.value = true
                            model.findNextNotifications()
                        }
                    }
                }
            })
            mAdapterNotification =
                    NotificationGroupAdapter(
                            this,
                            requireContext()
                    )
            rv_notifications_fragments.adapter = mAdapterNotification
        }catch (ex : Exception) {
            ex.printStackTrace()
            context?.let { doToast(it, getString(R.string.anErrorOccured)) }
            activity?.onBackPressed()

        }
    }

    override fun onAttach(context: Context) {
        super.onAttach(context)

        if(context is MainActivity) {
            mainActivity = context
            mainActivity?.hideNotificationIcon()
        }
    }

    override fun onDetach() {
        super.onDetach()

        mainActivity?.showNotificationIcon()
    }

    override fun onNotificationsItemItemClick(position: Int, notifications: NotificationsItem) {
    }

    interface OnNotificationsFragmentInteractionListener {
        fun onNotificationsFragmentInteraction(type: Int)
    }
}
