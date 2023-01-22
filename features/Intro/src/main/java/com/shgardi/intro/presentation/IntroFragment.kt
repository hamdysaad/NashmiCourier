package com.shgardi.intro.presentation

import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.Bundle
import android.webkit.WebChromeClient
import android.webkit.WebViewClient
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.lifecycleScope
import com.shgardi.basecore.presentation.bases.BaseFragment
import com.shgardi.intro.R
import com.shgardi.intro.databinding.FragmentIntroBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch


@AndroidEntryPoint
class IntroFragment : BaseFragment<FragmentIntroBinding>() {
    override val layoutRes: Int
        get() = R.layout.fragment_intro

    private var mediaPlayer: MediaPlayer? = null
    lateinit var itemsUiState: IntroUiState.IntroItemsUiState
    private val mute = MutableLiveData(false)


    override fun initUI(savedInstanceState: Bundle?) {
        val item =
            arguments?.getSerializable(INTRO_PARAM_RESPONSE) as IntroUiState.IntroItemsUiState?
        if (item != null) itemsUiState = item
        binding.introUiState = item
        muteClick()
    }

    override fun onResume() {
        super.onResume()
        checkValues()
    }

    private fun checkValues() {
        if (itemsUiState.isVideo) handleVideo()
        else handleAudio()
    }

    private fun handleAudio() {
            if (!itemsUiState.audioSrc.isNullOrEmpty()) {
                mediaPlayer = MediaPlayer()
                mediaPlayer?.setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build())
                mediaPlayer!!.setDataSource(itemsUiState.audioSrc!!.trim())
                mediaPlayer!!.isLooping = true
                mediaPlayer!!.prepare()
                mediaPlayer!!.start()
        }
    }

    private fun muteClick() {
        binding.btnMute.setOnClickListener {
            handleMute()
        }

        mute.observe(this) {
            when (it) {
                true -> binding.btnMute.setImageDrawable(context?.getDrawable(R.drawable.volume_high))
                false -> binding.btnMute.setImageDrawable(context?.getDrawable(R.drawable.mute_icon))
            }
        }
    }

    private fun handleMute() {
        if (mediaPlayer!!.isPlaying && mute.value == false) {
            mediaPlayer?.setVolume(0F, 0F)
            mute.value = true
        } else {
            mediaPlayer?.setVolume(1F, 1F)
            mute.value = false
        }
    }

    private fun handleVideo() {
        binding.videoView.settings.javaScriptEnabled = true
        binding.videoView.settings.allowFileAccess = true
        binding.videoView.settings.domStorageEnabled = true
        binding.videoView.settings.mediaPlaybackRequiresUserGesture = false
        binding.videoView.loadUrl("about:blank")
        itemsUiState.videoSrc?.let { binding.videoView.loadUrl("https://www.youtube.com/embed/$it") }
        binding.videoView.webChromeClient = WebChromeClient()
    }

    override fun onPause() {
        super.onPause()
        if (mediaPlayer?.isPlaying == true){
            mediaPlayer?.stop()
        }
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