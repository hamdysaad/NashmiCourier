package com.mnasat.nashmi.courier.presentation.notifications

import android.os.Bundle
import android.view.View
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.RecyclerView
import base.shgardi.basestructure.app_base.toolbar.BackToolbarFragment
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.FragmentNotificationsBinding
import com.mnasat.nashmi.courier.domain.models.responses.NotificationsItem
import com.mnasat.nashmi.courier.presentation.base.CourierBaseBackFragment
import com.mnasat.nashmi.courier.presentation.utiles.doToast
import kotlinx.android.synthetic.main.fragment_notifications.*
import timber.log.Timber

@Deprecated("")
class NotificationsFragment : CourierBaseBackFragment<FragmentNotificationsBinding>(), NotificationItemAdapter.NotificationsItemClickListener {

    private lateinit var rootView: View
    private lateinit var mAdapterNotification: NotificationGroupAdapter
    val notificationsViewModel by viewModels<NotificationsViewModel>()
    var hasNextPage: Boolean = false


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        showDialogLoading()

        initRecyclerView()


//        GlobalScope.launch(Dispatchers.Main) {
//
//            checkInternetConnection(
//                    action = {
//                        Timber.d("getNotifications")
//                        notificationsViewModel.isRequesting.value = true
//                        showDialogLoading()
//                        notificationsViewModel.getNotifications()
//                    },
//                    onDisconnected = {
//                       startActivity(Intent(requireActivity(), NoInternetConnection::class.java))
//                    })
//        }

        Timber.d("getNotifications")
        showDialogLoading()
        notificationsViewModel.getNotifications()

        notificationsViewModel.hasNextPage.observe(viewLifecycleOwner, Observer {
            hasNextPage = it
        })

        notificationsViewModel.extractedItems.observe(viewLifecycleOwner, Observer {

            hideDialogLoading()

            if (it.isEmpty()) {
                include_no_notifications_fragment.visibility = View.VISIBLE
                rv_notifications_fragments.visibility = View.GONE
                return@Observer
            }
            Timber.d("size %s", it.size)
            mAdapterNotification.setNotifications(it)
            include_no_notifications_fragment.visibility = View.GONE
            rv_notifications_fragments.visibility = View.VISIBLE
        })

        notificationsViewModel.errorSingleLiveEvent.observe(viewLifecycleOwner, Observer {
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
                        if (!notificationsViewModel.isRequesting.value!!) {
                            notificationsViewModel.isRequesting.value = true
                            notificationsViewModel.findNextNotifications()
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
        } catch (ex: Exception) {
            ex.printStackTrace()
            context?.let { doToast(it, getString(R.string.anErrorOccured)) }
            activity?.onBackPressed()

        }
    }


    override fun onNotificationsItemItemClick(position: Int, notifications: NotificationsItem) {}

    override val title: String?
        get() = context?.getString(R.string.notifications)


    override val layoutRes: Int
        get() = R.layout.fragment_notifications

    override fun initUI(savedInstanceState: Bundle?) {
        rootView = binding.root
    }

}
