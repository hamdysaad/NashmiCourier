package com.mnasat.nashmi.courier.presentation.customerProfile

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.paging.LoadState
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.ActivityCustomerProfileBinding
import com.mnasat.nashmi.courier.presentation.home.main.MainActivityViewModel
import com.mnasat.nashmi.courier.presentation.base.CourierAppBaseActivity
import com.mnasat.nashmi.courier.presentation.models.BuyerInfoModel
import com.mnasat.nashmi.courier.presentation.utiles.ARG_BUYER_INFO
import com.mnasat.nashmi.courier.presentation.utiles.ARG_ORDER_ID
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import org.koin.androidx.viewmodel.ext.android.viewModel

@AndroidEntryPoint
class CustomerProfileActivity : CourierAppBaseActivity<ActivityCustomerProfileBinding>() {

    private var buyerInfoModel: BuyerInfoModel? = null

    private val mainActivityVM: MainActivityViewModel by viewModels()
    private val rateViewModel: RateViewModel by viewModel()
    private var reviewsAdapter: UserReviewPagedAdapter? = null

    override val layoutRes: Int
        get() = R.layout.activity_customer_profile

    override fun initUI(savedInstanceState: Bundle?) {
        super.initUI(savedInstanceState)
        initSeekBare()
        reviewsAdapter = UserReviewPagedAdapter()
        getPassedArgs()
        addListeners()
        addObservers()
        updateUI()

    }

    private fun initSeekBare() {
        val window = this.window
        window.statusBarColor = ContextCompat.getColor(this, R.color.white)
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
    }

    private fun addObservers() {
        mainActivityVM.mLDDriverStateResponse.observe(this, { response ->
            hideDialogLoading()
            response?.driverOrderResponse?.driverStatuesOrder?.buyerInfo?.let { user ->
                buyerInfoModel = BuyerInfoModel.copy(user)
                updateUI()
            }
        })
    }

    private fun updateUI() {
        buyerInfoModel?.let {
            binding?.model = it

            lifecycleScope.launch {
                buyerInfoModel?.id?.let { it1 -> rateViewModel.getUserReviews(it1) }
                    ?.collectLatest {
                        reviewsAdapter?.submitData(it)
                    }
            }
        }
    }


    private fun getPassedArgs() {
        binding?.rvReviews?.adapter = reviewsAdapter
        intent.getParcelableExtra<BuyerInfoModel>(ARG_BUYER_INFO)?.let {
            buyerInfoModel = it
            return
        }

        intent.getStringExtra(ARG_ORDER_ID)?.let { orderId ->
            mainActivityVM.getDriverStates(orderId)
            showDialogLoading()
        }

    }

    private fun addListeners() {

        binding?.cancel?.setOnClickListener {
            finish()
        }

        reviewsAdapter?.addLoadStateListener { loadState ->

            if (loadState.refresh is LoadState.Loading) {
                showDialogLoading()
            } else {
                hideDialogLoading()
            }

            if (loadState.source.refresh is LoadState.NotLoading &&
                loadState.append.endOfPaginationReached && (reviewsAdapter?.itemCount ?: 0) < 1
            ) {
                noRatingFound()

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
                            Toast.makeText(this, it.error.message, Toast.LENGTH_LONG)
                                .show()
                }
            }

        }
    }

    private fun noRatingFound() {
        binding?.noRatesFound?.visibility = View.VISIBLE
    }

    companion object {

        fun start(context: Context?, buyerInfoModel: BuyerInfoModel) {
            context?.startActivity(Intent(context, CustomerProfileActivity::class.java).apply {
                putExtra(ARG_BUYER_INFO, buyerInfoModel)
            })
        }

        fun start(context: Context?, orderId: String) {
            context?.startActivity(Intent(context, CustomerProfileActivity::class.java).apply {
                putExtra(ARG_ORDER_ID, orderId)
            })
        }
    }


}