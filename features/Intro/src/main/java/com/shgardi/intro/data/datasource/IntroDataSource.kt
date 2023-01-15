package com.shgardi.intro.data.datasource

import com.shgardi.intro.data.models.IntroResponse
import com.shgardi.network.NetworkResource

interface IntroDataSource {
    suspend fun getIntroPages(): NetworkResource<IntroResponse?>
}