package com.mnasat.nashmi.courier.presentation.tutorial


import android.content.Intent
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import base.shgardi.basestructure.presentation.authentication.AuthScreenName
import com.appizona.yehiahd.fastsave.FastSave
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.presentation.authentication.CourierAuthenticationActivity
import com.mnasat.nashmi.courier.presentation.base.BaseFragment
import com.mnasat.nashmi.courier.presentation.utiles.ARG_SETTING_TUTORIAL
import com.mnasat.nashmi.courier.presentation.utiles.DISPLAYED
import com.mnasat.nashmi.courier.presentation.utiles.TUTORIALS_BUNDLE
import com.mnasat.nashmi.courier.presentation.utiles.TUTORIAL_STATE
import com.ramotion.paperonboarding.PaperOnboardingFragment
import com.ramotion.paperonboarding.PaperOnboardingPage
import kotlinx.android.synthetic.main.fragment_tutorial.*


class TutorialFragment : BaseFragment() {

    private var tutorialType: String? = null


    var rootView: View? = null
    override fun onCreateView(
            inflater: LayoutInflater, container: ViewGroup?,
            savedInstanceState: Bundle?
    ): View? {

        rootView = inflater.inflate(R.layout.fragment_tutorial, container, false)


        return rootView
    }


    override fun onBackPressed(): Boolean {
        finishTutorial()
        return true
    }


    private fun getTypeofTutorial() {
        try {
            tutorialType = activity?.intent?.extras?.getString(TUTORIALS_BUNDLE)
        } catch (e: Exception) {
            tutorialType = ""
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        try {
            // Inflate the layout for this fragment
            val onBoardingFragment = PaperOnboardingFragment.newInstance(getDataForOnboarding())

            val fragmentTransaction = activity?.supportFragmentManager?.beginTransaction()
            fragmentTransaction?.add(R.id.cl_main_frame_tutorial, onBoardingFragment)
            fragmentTransaction?.commit()

            onBoardingFragment.setOnRightOutListener {
            }


            getTypeofTutorial()


            onBoardingFragment.setOnChangeListener { x, index ->


//                if (index > 0) {
//                    YoYo.with(Techniques.ZoomInUp).onStart {
//                        //                     btn_star_no_tutorial.visibility = View.GONE
//                    }.duration(0).playOn(btn_star_no_tutorial)
//                }

                if (index == 4) {
                    YoYo.with(Techniques.ZoomInUp).onStart {
                        btn_star_tutorial.visibility = View.VISIBLE
                    }.duration(1000).playOn(btn_star_tutorial)
                } else {
                    btn_star_tutorial.visibility = View.GONE
                }
            }


        } catch (e: RuntimeException) {
            e.printStackTrace()
        } catch (e: IllegalArgumentException) {
            e.printStackTrace()
        }

        btn_star_tutorial.text = if (tutorialType == ARG_SETTING_TUTORIAL) getString(R.string.exit) else getString(R.string.start_now)


        btn_star_tutorial.setOnClickListener {
            finishTutorial()
        }

        btn_skip_tutorial.setOnClickListener {
            finishTutorial()
        }
    }

    private fun finishTutorial() {
        if (tutorialType == ARG_SETTING_TUTORIAL) {
            activity?.finish()
        } else {
//            startActivity(Intent(context,
//                //CourierLoginWithPhoneActivity::class.java
//                  CourierAuthenticationActivity::class.java
//            ))
                CourierAuthenticationActivity.start(requireContext(),AuthScreenName.VerifyAccount)
            activity?.finish()
        }

        FastSave.getInstance().saveString(TUTORIAL_STATE, DISPLAYED)
    }


    private fun getDataForOnboarding(): ArrayList<PaperOnboardingPage> {

        var colorString = ""
        colorString = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            "#ffffff"//white
        } else {
            "#000000"//black
        }

        // prepare data
        val scr1 = PaperOnboardingPage(
                getString(R.string.tutorial_header_1),
                getString(R.string.tutorial_body_1),
                Color.parseColor("#faaf3b"),
                R.drawable.s_11,
                R.drawable.s_12
        )

        val scr2 = PaperOnboardingPage(
                getString(R.string.tutorial_header_2), getString(R.string.tutorial_body_2),
                Color.parseColor(colorString), R.drawable.group_649, R.drawable.money
        )

        val scr3 = PaperOnboardingPage(
                getString(R.string.tutorial_header_3), getString(R.string.tutorial_body_3),
                Color.parseColor("#faaf3b"), R.drawable.s_3, R.drawable.group_624
        )

        val scr4 = PaperOnboardingPage(
                getString(R.string.tutorial_header_4), getString(R.string.tutorial_body_4),
                Color.parseColor(colorString), R.drawable.group_637, R.drawable._45944
        )

        val scr5 = PaperOnboardingPage(
                getString(R.string.tutorial_header_5), getString(R.string.tutorial_body_5),
                Color.parseColor("#faaf3b"), R.drawable.s_5, R.drawable.group_626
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
