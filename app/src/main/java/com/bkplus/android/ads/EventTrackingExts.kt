package com.bkplus.android.ads

import android.os.Bundle
import com.google.firebase.analytics.ktx.analytics
import com.google.firebase.ktx.Firebase

fun tracking(event: EventTracking, bundle: Bundle? = null) {
    Firebase.analytics.logEvent(event.name, bundle)
//        event.adjustToken?.let { AdjustTracking.trackingRevenue(it) }
}

fun trackingString(event: EventTracking, trackingParam: String, value: String) {
    val bundle = Bundle()
    bundle.putString(trackingParam, value)
    Firebase.analytics.logEvent(event.name, bundle)
//        event.adjustToken?.let { AdjustTracking.trackingRevenue(it) }
}

fun trackingString(event: EventTracking, param: String) {
    Firebase.analytics.logEvent(event.name + param, null)
//        event.adjustToken?.let { AdjustTracking.trackingRevenue(it) }
}