package base.shgardi.basestructure.presentation.rate.rateuser

import android.text.Editable
import android.widget.RatingBar
import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import base.shgardi.basestructure.R
import base.shgardi.basestructure.data_layer.models.request.RatedUser
import base.shgardi.basestructure.domain.usecaes.rate.GetRateTagsUseCase
import base.shgardi.basestructure.presentation.rate.RatingTypeEnum
import dagger.hilt.android.lifecycle.HiltViewModel
import io.intercom.android.sdk.utilities.SimpleTextWatcher
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import timber.log.Timber
import java.util.*
import javax.inject.Inject
import kotlin.math.ceil

@HiltViewModel
class RateUserViewModel @Inject constructor(
    private val tagsUseCase: GetRateTagsUseCase,
) : ViewModel() {

    private val _tagsState = MutableStateFlow(RateUserUiState())
    val tagUiState: StateFlow<RateUserUiState> = _tagsState.asStateFlow()

    private val exceptionHandler = CoroutineExceptionHandler { _, throwable ->
        updateUiState(RateUserUiState(isError = true, errorMessage = throwable.localizedMessage))
    }

    val ratingObserver = RatingBar.OnRatingBarChangeListener { _, value, _ ->
        selectedRate = value
        loadTags(value)
    }

    val noteObserver = object : SimpleTextWatcher() {
        override fun afterTextChanged(s: Editable?) {
            super.afterTextChanged(s)
            s?.let { writtenNote = it.toString() }
        }
    }

    var writtenNote: String = ""
    val selectedTags = mutableListOf<String>()
    var selectedRate = 5F
    private lateinit var ratingType: RatingTypeEnum

    fun init(ratingType: RatingTypeEnum) {
        this.ratingType = ratingType
        loadTags(5F)
    }

    fun loadTags(
        ratingValue: Float
    ) {
        updateUiState(RateUserUiState(isLoading = true))
        viewModelScope.launch(exceptionHandler) {
            updateUiState(
                RateUserUiState(
                    rateName = getRateBaseOnStart(ratingValue),
                    tags = tagsUseCase.invoke(ratingType, ceil(ratingValue).toInt()).map {
                        RatingTagUiState(
                            id = it.id,
                            text = if (Locale.getDefault().language == "ar") it.text.ar else it.text.en,
                            onClick = { isChecked ->
                                if (isChecked) selectedTags.add(it.id) else selectedTags.remove(it.id)
                                Timber.i("Clicked tag ${it.text.ar} , ${it.id}")
                            }
                        )
                    })
            )
        }
    }

    @StringRes
    private fun getRateBaseOnStart(star: Float): Int {
        return when (star) {
            in 0.0..2.0 -> R.string.fair_rate
            in 0.2..3.0 -> R.string.good_rate
            in 3.0..4.0 -> R.string.very_good_rate
            else -> R.string.excellent_rate
        }
    }


    @Synchronized
    private fun updateUiState(uiState: RateUserUiState) {
        viewModelScope.launch {
            _tagsState.value = uiState
        }
    }

    fun clearSelectedTags() {
        selectedTags.clear()
    }


    fun canGoNext(): Boolean {
        if (selectedRate < 3F && selectedTags.isEmpty() && writtenNote.isEmpty()) {
 //           updateUiState(
//                RateUserUiState(
//                    isError = true,
//                    errorResId = R.string.label_tell_what_you_dislike
//                )
            triggerErrorState(errorResId = R.string.label_tell_what_you_dislike)
//            )
            return false
        }
        return true
    }

    fun errorState(errorResId: Int): RateUserUiState{
        return RateUserUiState(
            isError = true,
            errorResId = errorResId
        )
    }

    fun triggerErrorState(
        @StringRes errorResId: Int = R.string.anErrorOccured
    ){
        viewModelScope.launch {
            val oldState = _tagsState.value
            updateUiState(errorState(errorResId))
            delay(100)
            updateUiState(oldState)
        }
    }

    fun getRateResult(): RatedUser {
        return RatedUser(
            value = selectedRate,
            comment = writtenNote,
            proprtiesId = selectedTags
        )
    }

}
