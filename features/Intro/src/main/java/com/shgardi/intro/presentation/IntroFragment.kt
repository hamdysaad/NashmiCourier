package com.shgardi.intro.presentation

import android.media.MediaPlayer
import android.os.Build
import android.os.Bundle
import android.webkit.WebViewClient
import androidx.annotation.RequiresApi
import com.shgardi.basecore.presentation.bases.BaseFragment
import com.shgardi.intro.R
import com.shgardi.intro.databinding.FragmentIntroBinding
import dagger.hilt.android.AndroidEntryPoint


@AndroidEntryPoint
class IntroFragment : BaseFragment<FragmentIntroBinding>() {
    override val layoutRes: Int
        get() = R.layout.fragment_intro

    private lateinit var mediaPlayer: MediaPlayer
    lateinit var itemsUiState: IntroUiState.IntroItemsUiState


    override fun initUI(savedInstanceState: Bundle?) {
        val item =
            arguments?.getSerializable(INTRO_PARAM_RESPONSE) as IntroUiState.IntroItemsUiState?
        if (item != null) {
            itemsUiState = item
        }
        binding.introUiState = item
        checkValues()
        muteClick()

    }

    private fun checkValues() {
        if (itemsUiState.isVideo) handleVideo()
        else handleAudio()
    }

    private fun handleAudio() {
        mediaPlayer = MediaPlayer()
        mediaPlayer.setDataSource(itemsUiState.audioSrc)
        mediaPlayer.isLooping = true
        mediaPlayer.prepare()
        mediaPlayer.start()
    }

    private fun muteClick() {
        binding.btnMute.setOnClickListener {
            setMute()
        }
    }

    private fun setMute() {
        if (mediaPlayer.isPlaying) {
            mediaPlayer.setVolume(0F, 0F)
        }
    }

    private fun deleteMediaPlayer(mediaPlayer: MediaPlayer) {
        mediaPlayer.stop()
        mediaPlayer.release()
    }

    private fun handleVideo() {
        binding.videoView.loadUrl("https://www.geeksforgeeks.org/play-audio-from-url-in-android-using-kotlin/")
        binding.videoView.webViewClient = WebViewClient()
    }

    companion object {

        private const val INTRO_PARAM_RESPONSE = "intro1"

        fun newInstance(
            response: IntroUiState.IntroItemsUiState
        ) =
            IntroFragment().apply {
                val fragment = IntroFragment()
                val args = Bundle()
                args.putSerializable(INTRO_PARAM_RESPONSE, response as java.io.Serializable)
                fragment.arguments = args
                return fragment

            }
    }
}