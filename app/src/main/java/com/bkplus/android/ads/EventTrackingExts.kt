package com.bkplus.android.ads

import android.os.Bundle
import com.google.firebase.analytics.ktx.analytics
import com.google.firebase.ktx.Firebase
import timber.log.Timber

fun tracking(event: EventTracking, bundle: Bundle? = null) {
    if (event.name.length > 40) {
        Firebase.analytics.logEvent(event.name.substring(0, 40), bundle)
        return
    }
    Firebase.analytics.logEvent(event.name, bundle)
}
fun tracking(event: String) {
    if (event.length > 40) {
        Firebase.analytics.logEvent(event.substring(0, 40), null)
        return
    }
    Firebase.analytics.logEvent(event, null)
    Timber.tag("EventTracking").d(event)
}

fun trackingString(event: EventTracking, trackingParam: String, value: String) {
    val bundle = Bundle()
    bundle.putString(trackingParam, value)
    Firebase.analytics.logEvent(event.name, bundle)
}

fun trackingString(event: EventTracking, param: String) {
    Firebase.analytics.logEvent(event.name + param, null)
}