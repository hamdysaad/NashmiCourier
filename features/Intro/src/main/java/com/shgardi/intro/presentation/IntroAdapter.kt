package com.shgardi.intro.presentation

import android.content.Context
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter

class IntroAdapter(
    fragmentActivity: FragmentActivity,
    private val context: Context,
    private val itemList: List<IntroUiState.IntroItemsUiState>
) : FragmentStateAdapter(fragmentActivity) {

    override fun getItemCount(): Int {
        return itemList.size
    }

    override fun createFragment(position: Int): Fragment {
        return when(position){
            0 -> IntroFragment.newInstance(itemList[0])
            1 -> IntroFragment.newInstance(itemList[1])
            else -> IntroFragment.newInstance(itemList[2])
        }
//        for (i in 0..itemList.size)
//                when (position){
//                    i -> IntroFragment.newInstance(itemList[i])
//                    else -> {IntroFragment.newInstance(itemList[1])}
//                }
//                } IntroFragment.newInstance(itemList[i]) else IntroFragment.newInstance(
//                    IntroUiState.IntroItemsUiState(
//                        null, null, null, isImage = false, isVideo = false, videoSrc = null
//                    )
//                )
    }
}