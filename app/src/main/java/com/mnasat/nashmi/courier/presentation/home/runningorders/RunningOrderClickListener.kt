package com.mnasat.nashmi.courier.presentation.home.runningorders

interface RunningOrderClickListener {

        fun onClick(pos: Int)
        fun onClickCall(pos: Int)
        fun onClickChat(pos: Int)
        fun onClickWhatsApp(pos: Int)

}