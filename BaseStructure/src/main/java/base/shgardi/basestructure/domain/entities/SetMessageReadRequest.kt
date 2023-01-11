package base.shgardi.basestructure.domain.entities

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize

@Parcelize
data class SetMessageReadRequest(val id: String) : Parcelable