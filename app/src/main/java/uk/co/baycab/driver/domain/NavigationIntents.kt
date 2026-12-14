package uk.co.baycab.driver.domain

import android.content.Context
import android.content.Intent
import android.net.Uri

fun openExternalNavigation(context: Context, lat: Double, lng: Double, label: String?) {
    val mapsUri = Uri.parse("google.navigation:q=$lat,$lng&mode=d")
    val mapsIntent = Intent(Intent.ACTION_VIEW, mapsUri).apply {
        setPackage("com.google.android.apps.maps")
    }
    if (mapsIntent.resolveActivity(context.packageManager) != null) {
        context.startActivity(mapsIntent)
        return
    }
    val encoded = Uri.encode(label ?: "Destination")
    val geoUri = Uri.parse("geo:$lat,$lng?q=$lat,$lng($encoded)")
    context.startActivity(Intent(Intent.ACTION_VIEW, geoUri))
}