package com.mnasat.nashmi.courier.domain.models.responses

import android.os.Parcelable
import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import com.thoughtbot.expandablerecyclerview.models.ExpandableGroup
import kotlinx.android.parcel.Parcelize

class FaqResponse( title: String?, items: List<Question?>?) : ExpandableGroup<Question?>(title, items),
    Parcelable {
    @SerializedName("question")
    @Expose
    var question: Question? = null

}