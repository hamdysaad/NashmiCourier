package com.mnasat.nashmi.courier.utilis

import android.app.Activity
import android.view.WindowManager
import android.view.inputmethod.EditorInfo

fun keyboardAdjustResize(activity: Activity) {
    activity.window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
}

fun keyboardAdjustNothing(activity: Activity) {
    activity.window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_NOTHING)
}

fun keyboardActionDone() : Int{
    return EditorInfo.IME_ACTION_DONE
}