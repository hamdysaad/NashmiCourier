package com.mnasat.nashmi.courier.data.repositories.repositries

import com.mnasat.nashmi.courier.data.remote.ApiManager
import com.mnasat.nashmi.courier.data.remote.BaseRepository
import com.mnasat.nashmi.courier.domain.models.responses.BaseResponse
import com.mnasat.nashmi.courier.domain.models.responses.FaqResponse
import kotlinx.coroutines.Deferred

class FAQRepository : BaseRepository() {


     fun getFAQAsync(): Deferred<BaseResponse<List<FaqResponse>>> {
        return  ApiManager().networkInterface.faqAsync()
    }

}