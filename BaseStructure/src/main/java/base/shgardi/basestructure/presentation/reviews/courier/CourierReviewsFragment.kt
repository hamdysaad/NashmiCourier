package base.shgardi.basestructure.presentation.reviews.courier

import android.os.Bundle
import android.view.View
import androidx.activity.OnBackPressedCallback
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.paging.LoadState
import base.shgardi.basestructure.R
import base.shgardi.basestructure.base.BaseFragment
import base.shgardi.basestructure.data.identity.UserType
import base.shgardi.basestructure.databinding.FragmentCourierReviewsBinding
import base.shgardi.basestructure.presentation.reviews.ReviewsActivityListener
import base.shgardi.basestructure.presentation.reviews.ReviewsListAdapter
import base.shgardi.basestructure.presentation.reviews.UserReviewsViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class CourierReviewsFragment : BaseFragment<FragmentCourierReviewsBinding>(), ReviewsActivityListener {

    private val viewModel by viewModels<UserReviewsViewModel>()
    private val adapter = ReviewsListAdapter(UserType.DRIVER.typeId)

    override val layoutRes: Int
        get() = R.layout.fragment_courier_reviews

    override fun initUI(savedInstanceState: Bundle?) {

        binding.list.adapter = adapter
        binding.listener = this
        observeUiState()
        onClickBack()
    }

    private fun onClickBack(){
        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, object :
            OnBackPressedCallback(true){
            override fun handleOnBackPressed() {
                back()
            }
        })
    }

    private fun observeUiState() {

        lifecycleScope.launchWhenResumed {
            //repeatOnLifecycle(Lifecycle.State.RESUMED) {
            adapter.loadStateFlow.collect { loadState ->
                // Show loading spinner during initial load or refresh.
                binding.swipeToRefresh.isRefreshing =
                    loadState.source.refresh is LoadState.Loading

                if (loadState.source.refresh is LoadState.Error) {
                    val error = (loadState.source.refresh as LoadState.Error).error
                    showErrorMsgDialog(error.localizedMessage?: getString(R.string.anErrorOccured))
                }
                if (adapter.itemCount < 1) {
                    binding.list.visibility = View.GONE
                    binding.emptyReviewsView.root.visibility = View.VISIBLE
                } else {
                    binding.list.visibility = View.VISIBLE
                    binding.emptyReviewsView.root.visibility = View.GONE
                }
            }
        }


        lifecycleScope.launchWhenResumed {
            viewModel.getUiState().collect {
                binding.user = it.userInfo
                adapter.submitData(it.reviews)
            }
        }
    }

    override fun back() {
        requireActivity().finish()
    }

    override fun swipeRefresh() {
        adapter.refresh()
    }


    companion object {

        const val TAG = "CourierReviewsFragment"
        fun newInstance() = CourierReviewsFragment()
    }
}