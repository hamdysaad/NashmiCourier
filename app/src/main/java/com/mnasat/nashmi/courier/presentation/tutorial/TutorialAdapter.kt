package com.mnasat.nashmi.courier.presentation.tutorial

import android.content.Context
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.mnasat.nashmi.courier.R

class TutorialAdapter
    (
    fragmentActivity: FragmentActivity,
    private val context: Context
) : FragmentStateAdapter(fragmentActivity) {

    override fun getItemCount(): Int {
        return 4
    }

    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> TutorialFragment.newInstance(
                context.resources.getString(R.string.register_now_and_increase_your_income),
                R.drawable.ic_tutorial_screen1
            )

            1 -> TutorialFragment.newInstance(
                context.resources.getString(R.string.make_money_in_your_spare_time),
                R.drawable.ic_tutorial_screen2
            )

            2 -> TutorialFragment.newInstance(
                context.resources.getString(R.string.customer_service_is_available_seven_days_aweek),
                R.drawable.ic_tutorial_screen3
            )

            else -> TutorialFragment.newInstance(
                context.resources.getString(R.string.helping_you_making_alot_of_income_in_the_fastest_time),
                R.drawable.ic_tutorial_screen4
            )

        }
    }
}
