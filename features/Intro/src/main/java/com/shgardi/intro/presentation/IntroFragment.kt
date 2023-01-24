package com.shgardi.intro.presentation

import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.Bundle
import android.webkit.WebChromeClient
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.MutableLiveData
import com.shgardi.basecore.presentation.bases.BaseFragment
import com.shgardi.intro.R
import com.shgardi.intro.databinding.FragmentIntroBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch


@AndroidEntryPoint
class IntroFragment : BaseFragment<FragmentIntroBinding>() {
    override val layoutRes: Int
        get() = R.layout.fragment_intro

    private var itemsUiState: IntroUiState.IntroItemsUiState? = null
    private val mute = MutableLiveData(false)

    private val viewModel: IntroViewModel by activityViewModels()


    override fun initUI(savedInstanceState: Bundle?) {
        val item = arguments?.let { viewModel.getItem(it.getInt(INTRO_PARAM_RESPONSE)) }
        if (item != null) itemsUiState = item
        binding.introUiState = item
        muteClick()
    }

    override fun onResume() {
        super.onResume()
        checkValues()
    }

    private fun checkValues() {
        if (itemsUiState?.isVideo == true)
            handleVideo()
        else handleAudio()
    }

    private fun handleAudio() {
        itemsUiState?.audioSrc?.let { viewModel.startAudio(it) }
//
//        if (!itemsUiState?.audioSrc.isNullOrEmpty()) {
//           stopAudio()
//            audioJop = CoroutineScope(Dispatchers.Default).launch {
//                mediaPlayer = MediaPlayer()
//                mediaPlayer?.setAudioAttributes(
//                    AudioAttributes.Builder()
//                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
//                        .setUsage(AudioAttributes.USAGE_MEDIA)
//                        .build()
//                )
//                mediaPlayer!!.setDataSource(itemsUiState?.audioSrc!!.trim())
//                mediaPlayer!!.isLooping = true
//                mediaPlayer!!.prepare()
//                mediaPlayer!!.start()
//            }
//        }
    }

    private fun muteClick() {
        binding.btnMute.setOnClickListener {
            viewModel.muteAudio(mute)
//            handleMute()
        }

        mute.observe(this) {
            when (it) {
                true -> binding.btnMute.setImageDrawable(context?.getDrawable(R.drawable.volume_high))
                false -> binding.btnMute.setImageDrawable(context?.getDrawable(R.drawable.mute_icon))
            }
        }
    }

    private fun handleMute() {
//        if (mediaPlayer!!.isPlaying && mute.value == false) {
//            mediaPlayer?.setVolume(0F, 0F)
//            mute.value = true
//        } else {
//            mediaPlayer?.setVolume(1F, 1F)
//            mute.value = false
//        }
    }

    private fun handleVideo() {
        binding.videoView.settings.javaScriptEnabled = true
        binding.videoView.settings.allowFileAccess = true
        binding.videoView.settings.domStorageEnabled = true
        binding.videoView.settings.mediaPlaybackRequiresUserGesture = false
        binding.videoView.loadUrl("about:blank")
        itemsUiState?.videoSrc?.let { binding.videoView.loadUrl("https://www.youtube.com/embed/$it") }
        binding.videoView.webChromeClient = WebChromeClient()
    }

    override fun onPause() {
        super.onPause()
        viewModel.stopAudio()
//        if (mediaPlayer?.isPlaying == true) {
//            stopAudio()
//        }
    }


    companion object {

        private const val INTRO_PARAM_RESPONSE = "intro1"

        fun newInstance(
            position: Int
        ) =
            IntroFragment().apply {
                val fragment = IntroFragment()
                val args = Bundle()
                args.putInt(INTRO_PARAM_RESPONSE, position)
                fragment.arguments = args
                return fragment

            }
    }
}