package base.shgardi.basestructure.utils

import android.app.Dialog
import com.google.android.material.bottomsheet.BottomSheetDialog

var isTab = false

fun BottomSheetDialog.handleWindowSize() {
    if (isTab) this.behavior.peekHeight = 1000
}
