package com.shgardi.courier.talqa.domain

import javax.inject.Inject

class CheckIsTalqaUseCase @Inject constructor(

) {

    suspend fun invoke(): Boolean{
        //TODO Talqa
        return true
    }
}