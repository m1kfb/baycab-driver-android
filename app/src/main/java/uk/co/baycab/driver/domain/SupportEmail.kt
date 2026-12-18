package uk.co.baycab.driver.domain

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.net.toUri
import uk.co.baycab.driver.R

fun supportEmailUri(context: Context): Uri =
    "mailto:${context.getString(R.string.support_email)}".toUri()

fun openSupportEmail(context: Context): Boolean {
    val intent = Intent(Intent.ACTION_SENDTO, supportEmailUri(context))
    return runCatching {
        context.startActivity(intent)
        true
    }.getOrDefault(false)
}