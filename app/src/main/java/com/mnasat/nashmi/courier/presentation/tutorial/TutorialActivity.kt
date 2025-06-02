package com.mnasat.nashmi.courier.presentation.tutorial

import android.os.Bundle
import androidx.core.view.isVisible
import androidx.viewpager2.widget.ViewPager2
import base.coreresource.BaseColors
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.ActivityTutorialBinding
import com.mnasat.nashmi.courier.presentation.authentication.loginandsignup.CourierLoginAndSignupActivity
import com.mnasat.nashmi.courier.presentation.utiles.ARG_SETTING_TUTORIAL
import com.mnasat.nashmi.courier.presentation.utiles.MyPrefs.setTutorialState
import com.mnasat.nashmi.courier.presentation.utiles.TUTORIALS_BUNDLE
import com.mnasat.nashmi.courier.presentation.utiles.enableFullScreen
import com.shgardi.basecore.presentation.bases.BaseActivity
import com.shgardi.basecore.utils.setSystemBarAppearance
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class TutorialActivity : BaseActivity<ActivityTutorialBinding>(), TutorialInterface {
    private lateinit var slideViewPager: ViewPager2
    private lateinit var tutorialType: String

    private fun getTypeofTutorial() {
        tutorialType = try {
            this.intent?.extras?.getString(TUTORIALS_BUNDLE) ?: ""
        } catch (e: Exception) {
            ""
        }
    }

    private fun initViewPager() {
        slideViewPager = binding.tutorialViewPager
        slideViewPager.adapter = TutorialAdapter(this, this)
        slideViewPager.scrollBarFadeDuration = 500
        val dotsIndicator = binding.pageIndicator
        dotsIndicator.attachTo(slideViewPager)

        slideViewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                checkLastPage(position)
                if (position == 0 || position == 4) binding.backView.isVisible = false
            }
        })
    }

    private fun checkLastPage(position: Int) {
        if (position == 3) {
            binding.tvSkip.isVisible = false
            binding.backView.isVisible = false
            binding.nextView.isVisible = false
            binding.btnContinue.isVisible = true

        } else {
            binding.tvSkip.isVisible = true
            binding.backView.isVisible = true
            binding.nextView.isVisible = true
            binding.btnContinue.isVisible = false
        }
    }
    private fun getItem(): Int {
        return slideViewPager.currentItem
    }

    override fun initUI(savedInstanceState: Bundle?) {
        binding.tutorialInterface = this
        initViewPager()
        getTypeofTutorial()
//        enableFullScreen(this)
        if (supportActionBar != null) {
            supportActionBar!!.hide()
        }

        setSystemBarAppearance(BaseColors.white)
    }

    override fun onNextClicked() {
        slideViewPager.setCurrentItem(getItem() + 1, true)
    }

    override fun onBackClicked() {
        slideViewPager.setCurrentItem(getItem() - 1, true)
    }

    override fun onContinueClicked() {
        finishTutorial()
    }

    override fun onSkipClicked() {
        finishTutorial()
    }

    override fun onBackPressed() {
        finish()
    }

    private fun finishTutorial() {
        if (tutorialType == ARG_SETTING_TUTORIAL)
            this.finish()
        else {
            CourierLoginAndSignupActivity.start(this)
            this.finish()
        }
        setTutorialState("displayed")
    }

    override val layoutRes: Int
        get() = R.layout.activity_tutorial
}
