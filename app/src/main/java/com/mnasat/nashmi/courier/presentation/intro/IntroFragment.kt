package com.mnasat.nashmi.courier.presentation.intro

import android.media.MediaPlayer
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.widget.MediaController
import base.shgardi.basestructure.base.BaseFragment
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.FragmentIntroBinding
import com.mnasat.nashmi.courier.gone
import com.mnasat.nashmi.courier.presentation.utiles.enableFullScreen
import com.mnasat.nashmi.courier.visible
import dagger.hilt.android.AndroidEntryPoint


@AndroidEntryPoint
class IntroFragment : BaseFragment<FragmentIntroBinding>() {
    override val layoutRes: Int
        get() = R.layout.fragment_intro

    private var mediaPlayer: MediaPlayer? = null

    override fun initUI(savedInstanceState: Bundle?) {
        Log.i("INTRO_PARAM3", arguments?.getString(INTRO_PARAM3).toString())
        Log.i("INTRO_PARAM2", arguments?.getInt(INTRO_PARAM2).toString())
        Log.i("INTRO_PARAM1", arguments?.getInt(INTRO_PARAM1).toString())

        if (arguments != null) {
            checkAudio()
            checkVideo()
            checkImage()
            muteClick()
        }
    }

    private fun checkAudio() {
        if (requireArguments().getInt(INTRO_PARAM2) == 0) {
            binding.btnMute.gone()
        } else {
            binding.btnMute.visible()
            val audioResource = arguments?.getInt(INTRO_PARAM2)
            mediaPlayer = MediaPlayer.create(this.requireContext(), audioResource!!)
            mediaPlayer?.isLooping = true
            mediaPlayer?.start()
        }
    }

    private fun muteClick() {
        binding.btnMute.setOnClickListener {
            if (mediaPlayer!!.isPlaying) {
                mediaPlayer!!.setVolume(0F, 0F)
            } else {
                mediaPlayer!!.setVolume(1F, 1F)
            }
        }
    }

    private fun checkVideo() {
        if (arguments?.getString(INTRO_PARAM3) != null) {
            val videoUrl = arguments?.getString(INTRO_PARAM3)
            val uri: Uri = Uri.parse(videoUrl)
            binding.videoView.visible()
            binding.videoView.setVideoURI(uri)
            val mediaController = MediaController(this.requireContext())
            mediaController.setAnchorView(binding.videoView)
            mediaController.setMediaPlayer(binding.videoView)
            binding.videoView.setMediaController(mediaController)
            binding.videoView.start()

            binding.videoView.setOnCompletionListener {
                binding.videoView.start()
            }
        } else {
            binding.videoView.gone()
        }
    }

    private fun checkImage() {
        if (arguments?.getString(INTRO_PARAM1) != null) {
            val imageResource = arguments?.getInt(INTRO_PARAM1)
        }
    }

    companion object {

        private const val INTRO_PARAM1 = "intro1"
        private const val INTRO_PARAM2 = "intro2"
        private const val INTRO_PARAM3 = "intro3"

        fun newInstance(
            imageResource: Int?,
            audioResource: Int?,
            videoLink: String?
        ) =
            IntroFragment().apply {
                val fragment = IntroFragment()
                val args = Bundle()
                imageResource?.let { args.putInt(INTRO_PARAM1, it) }
                audioResource?.let { args.putInt(INTRO_PARAM2, it) }
                videoLink?.let { args.putString(INTRO_PARAM3, it) }
                fragment.arguments = args
                return fragment
            }
    }
}