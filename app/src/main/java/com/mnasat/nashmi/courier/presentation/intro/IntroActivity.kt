package com.mnasat.nashmi.courier.presentation.intro

import android.media.MediaPlayer
import android.os.Bundle
import android.os.CountDownTimer
import android.view.View
import androidx.fragment.app.Fragment
import androidx.viewpager2.widget.ViewPager2
import base.shgardi.basestructure.base.BaseActivity
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.ActivityIntroBinding
import com.mnasat.nashmi.courier.presentation.utiles.enableFullScreen
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class IntroActivity : BaseActivity<ActivityIntroBinding>(), IntroListener {

    override val layoutRes: Int
        get() = R.layout.activity_intro


    var media: MediaPlayer? = null
    private lateinit var slideViewPager: ViewPager2

    override fun initUI(savedInstanceState: Bundle?) {
        binding.listener = this
        showSkipButton()
        initViewPager()
        enableFullScreen(this)
        if (supportActionBar != null) {
            supportActionBar!!.hide()
        }
    }

    private fun createFragments() : List<Fragment> {
            return emptyList()
    }

    private fun initViewPager() {
        slideViewPager = binding.introViewPager
        slideViewPager.adapter = IntroAdapter(this, this , createFragments())
        slideViewPager.scrollBarFadeDuration = 500
        val dotsIndicator = binding.pageIndicator
        dotsIndicator.attachTo(slideViewPager)
    }

    private fun showSkipButton() {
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
        this.finish()
    }

    override fun onClickBack() {
        slideViewPager.setCurrentItem(getItem() - 1, true)
    }
}