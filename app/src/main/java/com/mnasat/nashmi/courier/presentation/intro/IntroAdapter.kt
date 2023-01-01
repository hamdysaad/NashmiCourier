package com.mnasat.nashmi.courier.presentation.intro

import android.content.Context
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.mnasat.nashmi.courier.R

class IntroAdapter(
    fragmentActivity: FragmentActivity,
    private val context: Context,
    fragments: List<Fragment>
) : FragmentStateAdapter(fragmentActivity) {
    override fun getItemCount(): Int {
        return 6
    }


    private val videoUrl1 =
        "https://cdn.flowplayer.com/a30bd6bc-f98b-47bc-abf5-97633d4faea0/hls/de3f6ca7-2db3-4689-8160-0f574a5996ad/playlist.m3u8"

    private val videoUrl2 =
        "https://cdn.flowplayer.com/a30bd6bc-f98b-47bc-abf5-97633d4faea0/hls/de3f6ca7-2db3-4689-8160-0f574a5996ad/playlist.m3u8"

    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> {
                IntroFragment.newInstance(null, R.raw.intro_1_arabic, null)
            }
            1 -> {
                IntroFragment.newInstance(null, null, videoUrl1)
            }
            2 -> {
                IntroFragment.newInstance(null, R.raw.intro_3_arabic, null)
            }
            4 -> {
                IntroFragment.newInstance(null, null, videoUrl2)
            }
            else -> {
                IntroFragment.newInstance(null, null, null)
            }
        }
    }
}