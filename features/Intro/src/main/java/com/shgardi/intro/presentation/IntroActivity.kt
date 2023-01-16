package com.shgardi.intro.presentation

import android.media.MediaPlayer
import android.os.Bundle
import android.os.CountDownTimer
import android.view.View
import androidx.activity.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.viewpager2.widget.ViewPager2
import com.shgardi.basecore.presentation.bases.BaseActivity
import com.shgardi.intro.R
import com.shgardi.intro.databinding.ActivityIntroBinding
import com.shgardi.intro.domain.utils.enableFullScreen
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@AndroidEntryPoint
class IntroActivity : BaseActivity<ActivityIntroBinding>(), IntroListener {

    override val layoutRes: Int
        get() = R.layout.activity_intro

    private val viewModel by viewModels<IntroViewModel>()

    var media: MediaPlayer? = null
    private lateinit var slideViewPager: ViewPager2

    override fun initUI(savedInstanceState: Bundle?) {
        binding.listener = this
        skipButtonCounter()
        enableFullScreen(this)
        if (supportActionBar != null) {
            supportActionBar!!.hide()
        }
        observeUiState()
        viewModel.getIntroPages()
    }

    private fun observeUiState() {
        lifecycleScope.launch {
            viewModel.loadingState().collectLatest {
                if (it) showDialogLoading()
                else hideDialogLoading()
            }
        }

        lifecycleScope.launch {
            viewModel.errorState().collectLatest {
                showErrorMsgDialog(it.first ?: getString(it.second))
            }
        }

        lifecycleScope.launch {
            viewModel.state().collectLatest {
                initViewPager(it.list)
            }
        }
    }

    private fun initViewPager(list: List<IntroUiState.IntroItemsUiState>) {
        slideViewPager = binding.introViewPager
        slideViewPager.adapter = IntroAdapter(this, list)
        slideViewPager.scrollBarFadeDuration = 500
        slideViewPager.isUserInputEnabled = false
        val dotsIndicator = binding.pageIndicator
        dotsIndicator.attachTo(slideViewPager)
    }

    private fun skipButtonCounter() {
        object : CountDownTimer(30000, 1000) {
            override fun onTick(millisUntilFinished: Long) {
            }

            override fun onFinish() {
                binding.btnSkip.visibility = View.VISIBLE
            }
        }.start()
    }

    private fun getItem(): Int {
        return slideViewPager.currentItem
    }

    override fun onClickNext() {
        slideViewPager.setCurrentItem(getItem() + 1, true)
    }

    override fun onClickGetStart() {

    }

    override fun onClickSkip() {
        finish()
    }

    override fun onClickBack() {
        slideViewPager.setCurrentItem(getItem() - 1, true)
    }

    interface IntroListener{
        fun onClickNext()
        fun onClickBack()
    }
}