package uk.co.baycab.driver.ui.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import uk.co.baycab.driver.data.model.PlaceDto

fun openExternalNavigation(context: Context, place: PlaceDto?, fallbackLabel: String) {
    val lat = place?.lat
    val lng = place?.lng
    if (lat == null || lng == null) return
    val label = place.address ?: place.postcode ?: fallbackLabel
    val geoUri = Uri.parse("geo:$lat,$lng?q=$lat,$lng(${Uri.encode(label)})")
    val intent = Intent(Intent.ACTION_VIEW, geoUri)
    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    if (intent.resolveActivity(context.packageManager) != null) {
        context.startActivity(intent)
    }
}