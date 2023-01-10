/* Copyright 2022 Google LLC
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.mnasat.nashmi.courier.presentation.odrd.provider.response

import base.shgardi.basestructure.data_layer.BaseResponseModel
import com.google.gson.annotations.SerializedName
import org.joda.time.Instant



class TokenResponse(
    @SerializedName("jwt") val token: String? = null,
    @SerializedName("creationTimestamp") val creationTimestampMs: Long = 0,
    @SerializedName("expirationTimestamp") val expirationTimestampMs: Long = 0
) : BaseResponseModel(

) {
    override fun getError(): String? {
        return null
    }

    override fun getMessageError(): String? {
        return null
    }

    override fun getSuccess(): TokenResponse {
        return this
    }

    override fun isEmpty(): Boolean? {
        return null
    }

    override fun isError(): Boolean {
        return false
    }
}
