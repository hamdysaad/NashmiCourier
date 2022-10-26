package com.mnasat.nashmi.courier.presentation.authentication.updateprofile

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.core.view.isVisible
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import base.shgardi.basestructure.app_base.AppBaseActivity
import base.shgardi.basestructure.presentation.authentication.completeprofile.courier.CourierCompleteProfileEvents
import base.shgardi.basestructure.presentation.authentication.completeprofile.courier.CourierCompleteProfileViewModel
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.ActivityCourierUpdateProfileBinding
import com.mnasat.nashmi.courier.presentation.home.main.MainActivity
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

@AndroidEntryPoint
class UpdateProfileActivity : AppBaseActivity<ActivityCourierUpdateProfileBinding>(),
    UpdateProfileInterface {


    override val layoutRes: Int
        get() = R.layout.activity_courier_update_profile

    private val viewModel: CourierCompleteProfileViewModel by viewModels()

    override fun initUI(savedInstanceState: Bundle?) {
        binding.viewInterface = this
        viewModel.setIsUpdate(true)

        observeEvents()
        observeUiState()

    }

    private fun observeUiState() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.state.map { it.isLoading }.distinctUntilChanged().collectLatest {
                    if (it) showDialogLoading()
                    else hideDialogLoading()
                }
            }
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.state.collectLatest {
                    if (it.isError) {
                        it.errorMessage?.let { msg -> toast(msg) }
                            ?: toast(getString(it.errorResId))
                    }
                }
            }
        }
    }


    private fun observeEvents() {
        viewModel.event.observe(this) {
            it.getContentIfNotHandled()?.let { event ->
                when (event) {
                    is CourierCompleteProfileEvents.SetStep -> setStep(event.step)
                    is CourierCompleteProfileEvents.GoToMain -> goToMain()
                    else -> {
                        //Should never happen
                    }
                }
            }
        }
    }

    private fun goToMain() {
        MainActivity.start(this)
        finish()
    }


    private fun setStep(step: Int) {
        binding.stepViewAuth.go(step, true)
        binding.imageCloseScreen.isVisible = step != 0
    }


    override fun onBackBtnClicked() {
        onBackPressed()
    }


    companion object {
        fun start(context: Context) {
            context.startActivity(
                Intent(context, UpdateProfileActivity::class.java)
            )
        }
    }

}