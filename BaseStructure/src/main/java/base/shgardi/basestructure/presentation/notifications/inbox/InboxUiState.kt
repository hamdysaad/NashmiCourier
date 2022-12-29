package base.shgardi.basestructure.presentation.notifications.inbox

import android.os.Parcelable
import androidx.paging.PagingData
import base.shgardi.basestructure.R
import kotlinx.android.parcel.Parcelize


data class InboxListUiState(
    val paddingList: PagingData<InboxUiState> = PagingData.empty()
)

@Parcelize
data class InboxUiState(
    val id: String,
    val title: String = "",
    val body: String = "",
    val dateTime: String = "",
    val date: String,
    val pushNotificationType: Int = 0,
) : Parcelable {

    val defaultTitleResId: Int?
        get() = if (title.isEmpty()) R.string.label_from_shgardi else null
}