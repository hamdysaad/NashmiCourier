package base.shgardi.basestructure.presentation.notifications.inbox

import android.os.Bundle
import androidx.core.view.isVisible
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.paging.LoadState
import base.shgardi.basestructure.R
import base.shgardi.basestructure.app_base.AppBaseFragment
import base.shgardi.basestructure.databinding.FragmentInboxBinding
import base.shgardi.basestructure.presentation.notifications.NotificationsActivityViewModel
import base.shgardi.basestructure.presentation.notifications.inboxdetails.InboxDetailsFragment
import base.shgardi.basestructure.utils.Event
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChangedBy
import kotlinx.coroutines.flow.filter
import timber.log.Timber

@AndroidEntryPoint
class InboxFragment : AppBaseFragment<FragmentInboxBinding>() {

    override val layoutRes: Int
        get() = R.layout.fragment_inbox

    private val viewModel by viewModels<InboxViewModel>()
    private val sharedViewModel: NotificationsActivityViewModel by activityViewModels()


    private val adapter: InboxListAdapter = InboxListAdapter {
        goToInboxDetails(it)
    }

    override fun initUI(savedInstanceState: Bundle?) {
        binding.inboxViewModel = viewModel
        binding.inboxList.adapter = adapter
        observe()
        viewModel.loadList()
    }

    private fun observe() {
        viewModel.events.observe(viewLifecycleOwner) {
            handleEvent(it)
        }

        sharedViewModel.inboxEvents.observe(viewLifecycleOwner) {
            handleEvent(it)
        }

        viewLifecycleOwner.lifecycleScope.launchWhenResumed {
            viewModel.uiState.collectLatest {
                Timber.i("After collecting data")
                setRead(true)
                adapter.submitData(it.paddingList)
            }
        }

        viewLifecycleOwner.lifecycleScope.launchWhenResumed {
            adapter.loadStateFlow.collect { loadState ->

                // Show loading spinner during initial load or refresh.
                binding.swipeRefreshLayout.isRefreshing =
                    loadState.source.refresh is LoadState.Loading

                if (loadState.source.refresh is LoadState.Error) {
                    val error = (loadState.source.refresh as LoadState.Error).error
                    showErrorMsgDialog(error.localizedMessage ?: getString(R.string.anErrorOccured))
                }

                (loadState.source.refresh is LoadState.NotLoading &&
                        loadState.append.endOfPaginationReached &&
                        adapter.itemCount < 1).let { isEmpty ->
                    binding.inboxList.isVisible = !isEmpty
                    binding.emptyView.root.isVisible = isEmpty
                }
            }
        }

        viewLifecycleOwner.lifecycleScope.launchWhenResumed {
            adapter.loadStateFlow
                .distinctUntilChangedBy { it.refresh }
                .filter { it.refresh is LoadState.NotLoading }
                .collect {
                    binding.inboxList.scrollToPosition(0)
                }
        }

    }

    private fun handleEvent(event: Event<InboxEvents>?) {
        event?.getContentIfNotHandled()?.let { notificationsEvent ->
            when (notificationsEvent) {
                is InboxEvents.Error -> toast(notificationsEvent.errorMessage)
                is InboxEvents.Refresh -> refresh(notificationsEvent.scrollToTop)
                is InboxEvents.ResetCount -> sharedViewModel.resetInboxCount()
            }
        }
    }

    private fun refresh(scrollToTop: Boolean) {
        viewModel.loadList()
    }

    private fun setRead(forceRead: Boolean = false) {
        viewModel.setRead(
            forceRead,
            currentInboxCount = sharedViewModel.getCurrentUnreadInboxCount()
        )
    }

    private fun goToInboxDetails(inboxUiState: InboxUiState) {
        with(requireActivity()) {
            val fragment = InboxDetailsFragment.newInstance(inboxUiState)
            val transaction = supportFragmentManager.beginTransaction()
            transaction.addToBackStack(fragment.javaClass.canonicalName)
            transaction.add(R.id.fragmentContainer, fragment, fragment.javaClass.simpleName)
                .commit()
        }
    }

    override fun onResume() {
        super.onResume()
        if (sharedViewModel.getCurrentUnreadInboxCount() > 0) {
            viewModel.loadList()
        }
    }

    companion object {
        @JvmStatic
        fun newInstance() = InboxFragment()
    }

}