package com.shgardi.intro.presentation

import android.media.MediaPlayer
import android.os.Bundle
import android.os.CountDownTimer
import android.view.View
import androidx.fragment.app.Fragment
import androidx.viewpager2.widget.ViewPager2
import com.shgardi.basecore.presentation.bases.BaseActivity
import com.shgardi.intro.R
import com.shgardi.intro.data.models.IntroResponse
import com.shgardi.intro.databinding.ActivityIntroBinding
import com.shgardi.intro.domain.utils.enableFullScreen
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class IntroActivity : BaseActivity<ActivityIntroBinding>(), IntroListener {

    override val layoutRes: Int
        get() = R.layout.activity_intro


    var media: MediaPlayer? = null
    private lateinit var slideViewPager: ViewPager2

    override fun initUI(savedInstanceState: Bundle?) {
        binding.listener = this
        skipButtonCounter()
        initViewPager()
        enableFullScreen(this)
        if (supportActionBar != null) {
            supportActionBar!!.hide()
        }
    }

    private fun getIntroItemList() : List<IntroResponse> {
            return emptyList()
    }

    private fun initViewPager() {
        slideViewPager = binding.introViewPager
        slideViewPager.adapter = IntroAdapter(this, this , getIntroItemList())
        slideViewPager.scrollBarFadeDuration = 500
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
}