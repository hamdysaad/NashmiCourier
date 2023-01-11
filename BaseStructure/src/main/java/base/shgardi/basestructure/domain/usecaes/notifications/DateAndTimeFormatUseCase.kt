package base.shgardi.basestructure.domain.usecaes.notifications

import base.shgardi.basestructure.R
import base.shgardi.basestructure.base.utiles.DateUtils
import base.shgardi.basestructure.data_layer.wrappers.resourceswrapper.ResourcesWrapper
import javax.inject.Inject

class DateAndTimeFormatUseCase @Inject constructor(private val resourcesWrapper: ResourcesWrapper) {

    fun formatNotificationDate(date: String?): String {
        return if (!date.isNullOrEmpty()) {
            val extractedDate = DateUtils.extractDateToNewFormat(date)
            if (DateUtils.getTodayDate() == extractedDate) {
                "${resourcesWrapper.getString(R.string.title_today)} $extractedDate"
            } else {
                extractedDate
            }
        } else ""
    }


    fun formatNotificationTime(date: String?): String {
        return if (!date.isNullOrEmpty()) {
            DateUtils.extractTimeToNewFormat(date)
        } else ""
    }


    fun formatInboxDateTime(date: String): String {
        return DateUtils.extractDateAndTimeWithTargetFormat(date, "yyyy/M/d  hh:mm aa")
    }

    fun formatInboxDate(date: String): String {
        return DateUtils.extractDateAndTimeWithTargetFormat(date, "yyyy/M/d")
    }

}