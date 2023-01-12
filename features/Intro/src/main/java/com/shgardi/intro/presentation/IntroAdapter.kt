package com.shgardi.intro.presentation

import android.content.Context
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.shgardi.intro.data.models.IntroResponse

class IntroAdapter(
    fragmentActivity: FragmentActivity,
    private val context: Context,
    private val itemList: List<IntroResponse>
) : FragmentStateAdapter(fragmentActivity) {

    override fun getItemCount(): Int {
        return itemList.size
    }

    override fun createFragment(position: Int): Fragment {
        var fragment: Fragment = IntroFragment()
        for (i in 0..itemList.size)
            fragment = if (position == i) IntroFragment.newInstance(itemList[i]) else IntroFragment.newInstance(null)

        return fragment
    }
}