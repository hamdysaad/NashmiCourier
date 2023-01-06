package base.shgardi.basestructure.presentation.utiles

import android.media.RingtoneManager
import android.net.Uri
import base.shgardi.basestructure.App
import base.shgardi.basestructure.R

object SoundUtils {

    private val uriString = "android.resource://" + App.context.packageName + "/"

    fun playSendChatMessageSound() {
        val notificationSound = Uri.parse(uriString + R.raw.send_chat_message)

        val ringTone = RingtoneManager.getRingtone(App.context, notificationSound)
          ringTone.play()
    }

}