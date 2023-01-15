package com.shgardi.intro.presentation

import android.media.MediaPlayer
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.annotation.RequiresApi
import com.shgardi.basecore.presentation.bases.BaseFragment
import com.shgardi.intro.R
import com.shgardi.intro.databinding.FragmentIntroBinding
import dagger.hilt.android.AndroidEntryPoint


@AndroidEntryPoint
class IntroFragment : BaseFragment<FragmentIntroBinding>() {
    override val layoutRes: Int
        get() = R.layout.fragment_intro

    private var mediaPlayer: MediaPlayer? = null

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    override fun initUI(savedInstanceState: Bundle?) {

        val item = arguments?.getSerializable(INTRO_PARAM_RESPONSE) as IntroUiState.IntroItemsUiState?
        binding.tvText.text = item?.audioSrc.toString()
        if (arguments != null) {
            checkAudio()
            checkVideo()
            checkImage()
            muteClick()
        }
    }

    private fun checkAudio() {
//        if (requireArguments().get(INTRO_PARAM2) == 0) {
//            binding.btnMute.visibility = View.GONE
//        } else {
//            binding.btnMute.visibility = View.VISIBLE
//            val audioResource = arguments?.getInt(INTRO_PARAM2)
//            mediaPlayer = MediaPlayer.create(this.requireContext(), audioResource!!)
//            mediaPlayer?.isLooping = true
//            mediaPlayer?.start()
//        }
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
//        if (arguments?.getString(INTRO_PARAM3) != null) {
//            val videoUrl = arguments?.getString(INTRO_PARAM3)
//            val uri: Uri = Uri.parse(videoUrl)
//            binding.videoView.visibility = View.VISIBLE
//            binding.videoView.setVideoURI(uri)
//            val mediaController = MediaController(this.requireContext())
//            mediaController.setAnchorView(binding.videoView)
//            mediaController.setMediaPlayer(binding.videoView)
//            binding.videoView.setMediaController(mediaController)
//            binding.videoView.start()
//
//            binding.videoView.setOnCompletionListener {
//                binding.videoView.start()
//            }
//        } else {
//            binding.videoView.visibility = View.GONE
//        }
    }

    private fun checkImage() {
//        if (arguments?.getString(INTRO_PARAM1) != null) {
//            val imageResource = arguments?.getInt(INTRO_PARAM1)
//        }
    }

    companion object {

        private const val INTRO_PARAM_RESPONSE = "intro1"

        fun newInstance(
            response: IntroUiState.IntroItemsUiState
        ) =
            IntroFragment().apply {
                val fragment = IntroFragment()
                val args = Bundle()
//                args.putParcelable(INTRO_PARAM_RESPONSE , response)
                args.putSerializable(INTRO_PARAM_RESPONSE , response as java.io.Serializable)
                fragment.arguments = args
                return fragment

            }
    }
}