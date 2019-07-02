/*
package com.mnasat.nashmi.courier.ui.activity.tutorial


import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo

import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.ui.activity.login.LoginActivity
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity
import com.mnasat.nashmi.courier.ui.activity.tutorial.TutorialActivity
import com.mnasat.nashmi.courier.ui.fragment.BaseFragment

import com.ramotion.paperonboarding.PaperOnboardingFragment
import com.ramotion.paperonboarding.PaperOnboardingPage
import kotlinx.android.synthetic.main.fragment_tutorial.*


class TutorialFragment : BaseFragment() {

    override fun onCreateView(
            inflater: LayoutInflater, container: ViewGroup?,
            savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        val onBoardingFragment = PaperOnboardingFragment.newInstance(getDataForOnboarding())

        val fragmentTransaction = fragmentManager!!.beginTransaction()
        fragmentTransaction.add(R.id.cl_main_frame_tutorial, onBoardingFragment)
        fragmentTransaction.commit()

        onBoardingFragment.setOnRightOutListener {
        }

        onBoardingFragment.setOnChangeListener { x, index ->

            if (index == 4) {
                YoYo.with(Techniques.ZoomInUp).onStart { btn_star_no_tutorial.visibility = View.VISIBLE }.duration(1000).playOn(btn_star_no_tutorial)
            } else {
                btn_star_no_tutorial.visibility = View.GONE
            }
        }



        return inflater.inflate(R.layout.fragment_tutorial, container, false)
    }

    override fun onBackPressed(): Boolean {
        finishTutorial()
        return true
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        btn_star_no_tutorial.bringToFront()
        btn_star_no_tutorial.text = if (activity is TutorialActivity) "ابدا الان" else "انهاء"


        btn_star_no_tutorial.setOnClickListener {
            finishTutorial()
        }
    }

    private fun finishTutorial() {
        if (activity is MainActivity) {
            activity!!.supportFragmentManager.popBackStack()
        }

        if (activity is TutorialActivity) {
            startActivity(Intent(context!!, LoginActivity::class.java))
            activity!!.finish()
        }
    }

    private fun getDataForOnboarding(): ArrayList<PaperOnboardingPage> {
        // prepare data
        val scr1 = PaperOnboardingPage(
                getString(R.string.tutorial_header_1), getString(R.string.tutorial_body_1),
                Color.parseColor("#faaf3b"), R.drawable.ic_tutorial_1, R.drawable.ic_small_tutorial_1
        )

        val scr2 = PaperOnboardingPage(
                getString(R.string.tutorial_header_2), getString(R.string.tutorial_body_2),
                Color.parseColor("#333333"), R.drawable.ic_tutorial_2, R.drawable.ic_small_tutorial_2
        )

        val scr3 = PaperOnboardingPage(
                getString(R.string.tutorial_header_3), getString(R.string.tutorial_body_3),
                Color.parseColor("#faaf3b"), R.drawable.ic_tutorial_3, R.drawable.ic_small_tutorial_3
        )

        val scr4 = PaperOnboardingPage(
                getString(R.string.tutorial_header_4), getString(R.string.tutorial_body_4),
                Color.parseColor("#333333"), R.drawable.ic_tutorial_4, R.drawable.ic_small_tutorial_4
        )

        val scr5 = PaperOnboardingPage(
                getString(R.string.tutorial_header_5), getString(R.string.tutorial_body_5),
                Color.parseColor("#faaf3b"), R.drawable.ic_tutorial_5, R.drawable.ic_small_tutorial_5
        )


        val elements = ArrayList<PaperOnboardingPage>()
        elements.add(scr1)
        elements.add(scr2)
        elements.add(scr3)
        elements.add(scr4)
        elements.add(scr5)
        return elements
    }
}
*/
