package shgardi.finance.wallet.data.dto

import androidx.annotation.Keep
import com.shgardi.network.AppBaseResponse

@Keep
data class AvailableClaimsResponse(
    val response: List<ClaimResponse>,
) : AppBaseResponse()