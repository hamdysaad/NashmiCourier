package com.mnasat.nashmi.courier.presentation.faq

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mnasat.nashmi.courier.data.repositories.repositries.FAQRepository
import com.mnasat.nashmi.courier.domain.models.responses.FaqResponse
import com.mnasat.nashmi.courier.domain.models.responses.Question
import com.mnasat.nashmi.courier.presentation.utiles.OBSERVALABL_INITIAL_VALUE
import com.mnasat.nashmi.courier.presentation.utiles.default
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FaqViewModel @Inject constructor(
    val repo: FAQRepository
) : ViewModel() {
    val state = MutableLiveData<String>().default(OBSERVALABL_INITIAL_VALUE)
    val message = MutableLiveData<String>()
    val faqListLivedata = MutableLiveData<List<FaqResponse>>()

    fun faqData() {
        viewModelScope.launch(Dispatchers.Default) {
            try {
                val response = repo.getFAQAsync().await()
                if (response.status.equals("success", true))
                    faqListLivedata.postValue(repairDataToView(response.response))
                else
                    message.postValue(response.message)
            } catch (ex: Exception) {
                ex.printStackTrace()
            }
        }
    }

    private fun repairDataToView(it: List<FaqResponse>?): List<FaqResponse>? {
        val prepareList = ArrayList<FaqResponse>()
        for (i in it!!.indices) {
            val question: Question? = it[i].question
            val questionList = ArrayList<Question?>()
            questionList.add(question)
            val response = FaqResponse(it[i].question?.title, questionList)
            prepareList.add(response)
        }

        return prepareList
    }


}