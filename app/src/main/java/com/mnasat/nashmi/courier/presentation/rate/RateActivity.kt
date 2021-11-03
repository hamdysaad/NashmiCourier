package com.mnasat.nashmi.courier.presentation.rate

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.core.widget.doOnTextChanged
import androidx.lifecycle.Observer
import base.shgardi.basestructure.utils.ToastUtils
import base.shgardi.basestructure.utils.doToast
import com.bumptech.glide.Glide
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.ActivityRateBinding
import com.mnasat.nashmi.courier.domain.models.requests.RateUserRequest
import com.mnasat.nashmi.courier.presentation.MainActivityViewModel
import com.mnasat.nashmi.courier.presentation.base.CourierAppBaseActivity
import com.mnasat.nashmi.courier.presentation.models.OrderModel
import com.mnasat.nashmi.courier.presentation.models.RateInfo
import com.mnasat.nashmi.courier.presentation.utiles.ORDER_DETAILS
import org.koin.androidx.viewmodel.ext.android.viewModel
import javax.annotation.meta.When

open class RateActivity : CourierAppBaseActivity<ActivityRateBinding>() {

    val mainActivityViewModel: MainActivityViewModel by viewModel()

    protected var orderModel: OrderModel? = null


    override val layoutRes: Int
        get() = R.layout.activity_rate

    override fun initUI(savedInstanceState: Bundle?) {

        getPassedArgs()

        addListeners()

        addObservers()

        setInfo()

    }

    private fun addObservers() {
        mainActivityViewModel.rateStatusCode.observe(this, {
            finishRate()
        })
    }

    private fun setInfo() {
        binding?.orderNumber?.append(" " + orderModel?.orderNumber)
        binding?.includeRateDriver?.apply {
            name.text = orderModel?.buyerInfo?.fullName
            commentLabel.text = getString(R.string.tell_us_what_you_dislike)
            rateLabel.text = getString(R.string.rate_shgardi_user)
            Glide.with(this@RateActivity)
                .load(orderModel?.buyerInfo?.getProfilePictureUrlPath())
                .placeholder(R.drawable.ic_avatar_person)
                .error(R.drawable.ic_avatar_person)
                .into(photo)
        }
    }

    open fun getPassedArgs() {
        orderModel = OrderModel.toOrderModel(intent.getStringExtra(ORDER_DETAILS))
    }

    private fun addListeners() {

        binding?.imageClose?.setOnClickListener {
            finishRate()

        }

        binding?.btnSend?.setOnClickListener {
            if (!validate())
                return@setOnClickListener

            submitRate()
            showDialogLoading()
        }

        binding?.includeRateDriver?.driverRateBar?.setOnStarChangeListener { ratingBar, star ->
            binding?.includeRateDriver?.linearRequired?.apply {
                visibility = if (star <= 3f) View.VISIBLE else View.GONE
            }
        }


    }

    private fun submitRate() {
        val rateUserModel =
            RateUserRequest()
        rateUserModel.let {
            it.value = binding?.includeRateDriver?.driverRateBar?.stars?.toDouble()?.div(2) ?: 5.0
            it.comment = binding?.includeRateDriver?.editTextSahre?.text.toString()
            it.orderId = orderModel?.id
            it.userId = orderModel?.buyerInfo?.id
        }.apply {
            mainActivityViewModel.rateUser(rateUserModel)
        }
    }

    private fun validate(): Boolean {
        if (binding?.includeRateDriver?.driverRateBar?.stars!! <= 0f) {
            YoYo.with(Techniques.Shake).duration(500)
                .playOn(binding?.includeRateDriver?.driverRateBar)
            return false
        }

        binding?.includeRateDriver?.apply {
            if (driverRateBar.stars <= 3f
                && editTextSahre.text?.trim()?.isEmpty() != false
            ) {
                ToastUtils.showErrorToast(
                    this@RateActivity,
                    getString(R.string.enter_minimum_3_letters)
                )
                YoYo.with(Techniques.Shake).duration(500).playOn(this.root)
                return false
            }
        }

        binding?.includeRateDriver?.apply {
            if (editTextSahre.text?.isNotEmpty() == true
                && editTextSahre.text?.trim()?.length ?: 0 < 3
            ) {
                ToastUtils.showErrorToast(
                    this@RateActivity,
                    getString(R.string.enter_minimum_3_letters)
                )
                YoYo.with(Techniques.Shake).duration(500).playOn(this.root)
                return false
            }
        }

        binding?.includeRateDriver?.apply {
            if (editTextSahre.text?.matches("[A-Za-z ]*".toRegex()) == false
                && editTextSahre.text?.matches("[ ء-ي]*".toRegex()) == false
            ) {
                ToastUtils.showErrorToast(
                    this@RateActivity,
                    getString(R.string.only_letters_allowed)
                )
                YoYo.with(Techniques.Shake).duration(500).playOn(this.root)
                return false
            }
        }

        return true
    }

    private fun finishRate() {
        hideKeyboard()
        finish()

    }

    companion object {

        fun start(context: Context?, orderModel: OrderModel? = null) {

            context?.startActivity(
                Intent(context, RateActivity::class.java).apply {
                    orderModel?.let { putExtra(ORDER_DETAILS, it.toString()) }
                })
        }
    }
}