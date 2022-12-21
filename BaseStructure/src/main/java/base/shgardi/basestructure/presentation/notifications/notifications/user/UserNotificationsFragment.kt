package base.shgardi.basestructure.presentation.notifications.notifications.user

import android.os.Bundle
import androidx.core.view.isVisible
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.paging.LoadState
import base.shgardi.basestructure.R
import base.shgardi.basestructure.app_base.AppBaseFragment
import base.shgardi.basestructure.databinding.FragmentUserNotificationsBinding
import base.shgardi.basestructure.presentation.notifications.NotificationsActivityViewModel
import base.shgardi.basestructure.presentation.notifications.notifications.NotificationsEvents
import base.shgardi.basestructure.utils.Event
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChangedBy
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.launch
import timber.log.Timber

@AndroidEntryPoint
class UserNotificationsFragment : AppBaseFragment<FragmentUserNotificationsBinding>() {

    private val viewModel by viewModels<UserNotificationsViewModel>()
    private val sharedViewModel: NotificationsActivityViewModel by activityViewModels()

    override val layoutRes: Int
        get() = R.layout.fragment_user_notifications

    private val adapter: UserNotificationsListAdapter = UserNotificationsListAdapter()

    override fun initUI(savedInstanceState: Bundle?) {
        binding.notificationsViewModel = viewModel
        binding.notificationsList.adapter = adapter
        observe()
        viewModel.loadList()
    }

    private fun observe() {
        viewModel.events.observe(viewLifecycleOwner) {
            handleEvent(it)
        }

        sharedViewModel.notificationsEvents.observe(viewLifecycleOwner) {
            handleEvent(it)
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.uiState.collectLatest {
                Timber.i("After collecting data")
                setRead(true)
                adapter.submitData(it.paddingList)
            }
        }


        viewLifecycleOwner.lifecycleScope.launch {
            //repeatOnLifecycle(Lifecycle.State.RESUMED) {
                adapter.loadStateFlow.collect { loadState ->

                    // Show loading spinner during initial load or refresh.
                    binding.swipeRefreshLayout.isRefreshing =
                        loadState.source.refresh is LoadState.Loading

                    if (loadState.source.refresh is LoadState.Error) {
                        val error = (loadState.source.refresh as LoadState.Error).error
                        showErrorMsgDialog(error.localizedMessage?: getString(R.string.anErrorOccured))
                    }

                    (loadState.source.refresh is LoadState.NotLoading &&
                            loadState.append.endOfPaginationReached &&
                            adapter.itemCount < 1).let { isEmpty ->
                        binding.notificationsList.isVisible = !isEmpty
                        binding.emptyView.root.isVisible = isEmpty
                    }
                }
            }
        //}


        viewLifecycleOwner.lifecycleScope.launchWhenResumed {
            adapter.loadStateFlow
                .distinctUntilChangedBy { it.refresh }
                .filter { it.refresh is LoadState.NotLoading }
                .collect {
                    binding.notificationsList.scrollToPosition(0)
                }
        }
    }

    private fun handleEvent(event: Event<NotificationsEvents>?) {
        event?.getContentIfNotHandled()?.let { notificationsEvent ->
            when (notificationsEvent) {
                is NotificationsEvents.Error -> toast(notificationsEvent.errorMessage)
                is NotificationsEvents.Refresh -> refresh(notificationsEvent.scrollToTop)
                is NotificationsEvents.ResetCount -> sharedViewModel.resetNotificationsCount()
            }
        }
    }

    private fun refresh(scrollToTop: Boolean) {
        adapter.refresh()
        if (scrollToTop)
            binding.notificationsList.scrollToPosition(0)
        setRead()
    }

    private fun setRead(forceRead: Boolean = false) {
        viewModel.setRead(
            forceRead,
            currentNotificationsCount = sharedViewModel.getCurrentUnreadNotificationsCount()
        )
    }

    override fun onResume() {
        super.onResume()
        if (sharedViewModel.getCurrentUnreadNotificationsCount() > 0)
            viewModel.loadList()
    }

    companion object {
        @JvmStatic
        fun newInstance() = UserNotificationsFragment()
    }
}