package com.shgardi.intro.presentation

import android.app.ProgressDialog
import android.os.Bundle
import android.webkit.WebChromeClient
import android.webkit.WebView
import androidx.fragment.app.activityViewModels
import com.shgardi.basecore.presentation.bases.BaseFragment
import com.shgardi.intro.R
import com.shgardi.intro.databinding.FragmentIntroBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class IntroFragment : BaseFragment<FragmentIntroBinding>() {
    override val layoutRes: Int
        get() = R.layout.fragment_intro

    private var itemsUiState: IntroUiState.IntroItemsUiState? = null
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
        if (itemsUiState?.isVideo == true) handleVideo()
        else handleAudio()
    }

    private fun handleAudio() {
        itemsUiState?.audioSrc?.let { viewModel.startAudio(it) }
    }

    private fun muteClick() {
        binding.btnMute.setOnClickListener {
            viewModel.muteAudio()
        }
        viewModel.mute.observe(this) {
            when (it) {
                true -> binding.btnMute.setImageDrawable(context?.getDrawable(R.drawable.volume_high))
                false -> binding.btnMute.setImageDrawable(context?.getDrawable(R.drawable.mute_icon))
            }
        }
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