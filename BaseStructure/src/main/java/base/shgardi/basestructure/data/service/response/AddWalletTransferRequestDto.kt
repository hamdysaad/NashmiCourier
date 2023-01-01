package base.shgardi.basestructure.data.service.response

import android.os.Parcelable
import base.shgardi.basestructure.app_base.data.AppBaseResponse
import base.shgardi.basestructure.data.identity.UserType
import base.shgardi.basestructure.data_layer.Status
import kotlinx.android.parcel.Parcelize

class AddWalletTransferRequestDto(val response: WalletTransferRequestDto) : AppBaseResponse()
data class WalletTransferRequestDto(val id: String)

@Parcelize
data class WalletTransferRequest(val phoneNumber: String = "",
                                 val toUserType: Int = UserType.USER.typeId,
                                 val amount: Float = 0F,
                                 var userId: String = "",
                                 @Transient
                                 var status: Status = Status.EMPTY
) : Parcelable