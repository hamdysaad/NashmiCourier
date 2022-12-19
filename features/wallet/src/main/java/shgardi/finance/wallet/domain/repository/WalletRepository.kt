package shgardi.finance.wallet.domain.repository

import com.shgardi.network.NetworkResource
import shgardi.finance.wallet.data.dto.AvailableClaimsResponse

interface WalletRepository {
    suspend fun getAvailableClaims(): NetworkResource<AvailableClaimsResponse?>

}