package base.shgardi.basestructure.data.service.response

import android.os.Parcelable
import base.shgardi.basestructure.app_base.data.AppBaseResponse
import kotlinx.parcelize.Parcelize

@Parcelize
class WalletFirstStateDto (val response : WalletFirstStat):AppBaseResponse(),Parcelable

@Parcelize
class WalletFirstStat(val enableWalletFirst :  Boolean) :Parcelable