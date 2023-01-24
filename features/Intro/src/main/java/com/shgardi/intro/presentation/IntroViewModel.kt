package com.shgardi.intro.presentation

import android.media.AudioAttributes
import android.media.MediaPlayer
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.shgardi.basecore.presentation.bases.BaseEvent
import com.shgardi.basecore.presentation.bases.BaseViewModel2
import com.shgardi.intro.domain.usecase.GetIntroUseCase
import com.shgardi.network.Status
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class IntroViewModel @Inject constructor(
    private val getIntroUseCase: GetIntroUseCase
) : BaseViewModel2<IntroUiState, BaseEvent>() {
    override fun state(): Flow<IntroUiState> {
        return state.filterIsInstance()
    }

    var introList: List<IntroUiState.IntroItemsUiState?>? = null
    var mediaPlayer: MediaPlayer? = null

    init {
        setUpMediaPlayer()
    }

    fun getIntroPages() {
        viewModelScope.launch {
            getIntroUseCase.invoke().collectLatest { response ->
                when (response.status) {
                    Status.LOADING -> triggerLoadingState()
                    Status.SUCCESS -> {
                        triggerUiState(IntroUiState(response.data!!.map {
                            it!!
                            IntroUiState.IntroItemsUiState(
                                audioSrc = it.audioSrc,
                                description = it.description,
                                imageSrc = it.imageSrc,
                                isImage = it.isImage,
                                isVideo = it.isVideo,
                                videoSrc = it.videoSrc
                            )
                        }))
                    }
                    else -> triggerErrorState(response.message)
                }
            }
        }
    }

    private fun setUpMediaPlayer() {
        viewModelScope.launch(Dispatchers.Default) {
            mediaPlayer = MediaPlayer()
            mediaPlayer!!.setAudioAttributes(
                AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .build()
            )
            mediaPlayer!!.isLooping = true
        }
    }

    fun startAudio(audioSource: String) {
        mediaPlayer?.reset()
        viewModelScope.launch(Dispatchers.Default) {
            mediaPlayer?.setDataSource(audioSource.trim())
            mediaPlayer?.prepare()
            mediaPlayer?.start()
        }
    }

    fun stopAudio() {
            try {
                mediaPlayer?.stop()
            } catch (ex: Exception) {
                ex.printStackTrace()
            }
        }

    fun muteAudio(mute: MutableLiveData<Boolean>) {
        if (mediaPlayer!!.isPlaying && mute.value == false) {
            mediaPlayer!!.setVolume(0F, 0F)
        } else {
            mediaPlayer!!.setVolume(1F, 1F)
        }
    }

    fun getItem(position: Int): IntroUiState.IntroItemsUiState? {
        return introList?.get(position)
    }

}