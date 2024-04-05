package com.bkplus.android.ultis

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.net.wifi.WifiManager
import android.provider.Settings
import com.harrison.myapplication.R

fun Activity?.openPickWifiSetting() {
    if (this == null) return
    safeStartActivity(Intent(WifiManager.ACTION_PICK_WIFI_NETWORK))
}

fun Activity?.goToFeedback(email: String? = null) {
    if (this != null) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "plain/text"
            putExtra(Intent.EXTRA_EMAIL, email ?: arrayOf("Trustedapp.help@gmail.com"))
            putExtra(Intent.EXTRA_SUBJECT, buildString {
                append("Feedback")
                append(getString(R.string.app_name))
            })
            putExtra(Intent.EXTRA_TEXT, "Feedback")
        }
        val intentCreateChooser = Intent.createChooser(intent, "Feedback")
        safeStartActivity(intentCreateChooser)
    }
}

fun Activity?.openAppInPlayStore() {
    if (this != null) {
        val uri = Uri.parse(Constants.store_uri)
        val goToMarketIntent = Intent(Intent.ACTION_VIEW, uri)

        var flags = Intent.FLAG_ACTIVITY_NO_HISTORY or Intent.FLAG_ACTIVITY_MULTIPLE_TASK
        flags = flags or Intent.FLAG_ACTIVITY_NEW_DOCUMENT
        goToMarketIntent.addFlags(flags)
        try {
            startActivity(goToMarketIntent)
        } catch (e: ActivityNotFoundException) {
            val intent = Intent(
                Intent.ACTION_VIEW, Uri.parse(Constants.LINK_STORE)
            )
            startActivity(intent)
        }
    }
}

fun Activity?.openShare() {
    if (this != null) {
        val text = buildString {
            append(getString(R.string.your_friend))
            append(getString(R.string.app_name))
            append(getString(R.string.visit_app))
            append(Constants.LINK_STORE)
        }
        val intent = Intent(Intent.ACTION_SEND)
        intent.putExtra(Intent.EXTRA_TEXT, text)
        intent.type = "plain/text"
        safeStartActivity(intent)
    }
}

fun Activity?.safeStartActivity(intent: Intent) {
    this?.let {
        try {
            if (intent.resolveActivity(it.packageManager) != null) {
                it.startActivity(intent)
            } else {
                openSettings()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            openSettings()
        }
    }
}

fun Activity?.openSettings() {
    try {
        this?.startActivity(Intent(Settings.ACTION_SETTINGS))
    } catch (e: Exception) {
        e.printStackTrace()
    }
}