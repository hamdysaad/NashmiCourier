package base.shgardi.basestructure.presentation.notifications.inbox

sealed class InboxEvents {

    //This time we will pass the error message as event, because the UI state will have only unread count of notifications and inbox
    data class Error(val errorMessage: String) : InboxEvents()
    data class Refresh(val scrollToTop: Boolean = false) : InboxEvents()
    object ResetCount: InboxEvents()

}