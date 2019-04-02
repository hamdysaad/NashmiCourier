package com.mnasat.nashmi.courier.utilis

import android.content.Context
import android.content.Intent
import android.net.Uri
import java.util.*


fun openGoogleMap(context: Context, latitude: Double, longitude: Double) {
    val uri = String.format(Locale.ENGLISH, "geo:%f,%f", latitude, longitude)
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(uri))
    context.startActivity(intent)
}