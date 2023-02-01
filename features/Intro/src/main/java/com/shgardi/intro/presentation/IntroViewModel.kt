package com.shgardi.intro.presentation

import android.media.AudioAttributes
import android.media.MediaPlayer
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.shgardi.basecore.presentation.bases.BaseEvent
import com.shgardi.basecore.presentation.bases.BaseViewModel2
import com.shgardi.intro.domain.usecase.GetIntroUseCase
import com.shgardi.intro.domain.usecase.SetIsWatchedIntroUseCase
import com.shgardi.network.Status
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class IntroViewModel @Inject constructor(
    private val getIntroUseCase: GetIntroUseCase,
    private val isWatchedIntroUseCase: SetIsWatchedIntroUseCase,
) : BaseViewModel2<IntroUiState, BaseEvent>() {
    override fun state(): Flow<IntroUiState> {
        return state.filterIsInstance()
    }

    var introList: List<IntroUiState.IntroItemsUiState?>? = null
    var mediaPlayer: MediaPlayer? = null
    val mute = MutableLiveData(false)

    init {
        setUpMediaPlayer()
        setIsWatchedIntro()
        getIntroPages()
    }

    private fun getIntroPages() {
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
    fun setIsWatchedIntro(){
        viewModelScope.launch {
            isWatchedIntroUseCase.invoke().collect()
        }
    }

    private fun setUpMediaPlayer() {
        mediaPlayer = MediaPlayer()
        mediaPlayer!!.setAudioAttributes(
            AudioAttributes.Builder()
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .build()
        )
        mediaPlayer!!.isLooping = true
    }

    fun startAudio(audioSource: String) {
        viewModelScope.launch(Dispatchers.Default) {
            try {
                mediaPlayer?.setDataSource(audioSource.trim())
                mediaPlayer?.prepareAsync()
                mediaPlayer?.setOnPreparedListener {
                    mediaPlayer?.start()
                }
            } catch (ex: Exception) {
                ex.printStackTrace()
            }
        }
    }

    fun stopAudio() {
        viewModelScope.launch(Dispatchers.Default) {
            try {
                mediaPlayer?.stop()
                mediaPlayer?.reset()
            } catch (ex: Exception) {
                ex.printStackTrace()
            }
        }
    }

    fun muteAudio() {
        if (mediaPlayer!!.isPlaying && mute.value == false) {
            mediaPlayer!!.setVolume(0F, 0F)
            mute.value = true
        } else {
            mediaPlayer!!.setVolume(1F, 1F)
            mute.value = false
        }
    }

    fun getItem(position: Int): IntroUiState.IntroItemsUiState? {
        return introList?.get(position)
    }

}