package com.arpit.wallpaperstudio.ui

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.platform.LocalContext
import com.arpit.wallpaperstudio.core.PexelsHosts

/** Opens a web page in the browser. Does nothing when no browser is installed. */
fun openLink(context: Context, url: String) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
    try {
        context.startActivity(intent)
    } catch (e: ActivityNotFoundException) {
        // No browser on this phone; nothing else to do.
    }
}

/** "Photos provided by Pexels", with Pexels as a link. */
@Composable
fun PexelsCredit(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    Text(
        buildAnnotatedString {
            append("Photos provided by ")
            withStyle(SpanStyle(color = MaterialTheme.colorScheme.primary, textDecoration = TextDecoration.Underline)) {
                append("Pexels")
            }
        },
        style = MaterialTheme.typography.bodySmall,
        modifier = modifier.clickable { openLink(context, PexelsHosts.SITE_PREFIX) },
    )
}
