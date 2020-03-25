package com.mnasat.nashmi.courier.ui.supportChat.ui.chatFragment

import java.io.File

interface VoiceRecorderDelegate {
    fun onFileConverted(convertedFile: File)
}