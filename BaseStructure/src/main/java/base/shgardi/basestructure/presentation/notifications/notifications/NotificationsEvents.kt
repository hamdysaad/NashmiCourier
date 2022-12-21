package base.shgardi.basestructure.presentation.notifications.notifications

sealed class NotificationsEvents {

    //This time we will pass the error message as event, because the UI state will have only unread count of notifications and inbox
    data class Error(val errorMessage: String) : NotificationsEvents()
    data class Refresh(val scrollToTop: Boolean = false) : NotificationsEvents()
    object ResetCount: NotificationsEvents()
}