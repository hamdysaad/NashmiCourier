package base.shgardi.basestructure.presentation.notifications

sealed class NotificationsActivityEvents {

    object Back : NotificationsActivityEvents()

    //This time we will pass the error message as event, because the UI state will have only unread count of notifications and inbox
    data class Error(val errorMessage: String) : NotificationsActivityEvents()
}