package com.bkplus.android.ultis

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.os.Build
import android.os.Handler
import android.os.Looper
import androidx.lifecycle.LiveData
import timber.log.Timber
import javax.inject.Singleton

@Singleton
class NetworkState(applicationContext: Context) : LiveData<Boolean>() {

    companion object {
        const val TIME_DELAY_CHECK_NETWORK = 1000L
    }

    private var conManager = applicationContext.getSystemService(Context.CONNECTIVITY_SERVICE)
            as ConnectivityManager
    private var callbackRunnable: Runnable? = null
    private val handler = Handler(Looper.getMainLooper())

    init {
        postNetworkCallback()
    }

    override fun onActive() {
        super.onActive()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            conManager.registerDefaultNetworkCallback(networkCallback)
        } else {
            val builder = NetworkRequest.Builder()
            conManager.registerNetworkCallback(builder.build(), networkCallback)
        }
    }

    override fun onInactive() {
        super.onInactive()
        callbackRunnable?.let { handler.removeCallbacks(it) }
        conManager.unregisterNetworkCallback(networkCallback)
    }

    private val networkCallback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            postNetworkCallback()
        }

        override fun onLost(network: Network) {
            postNetworkCallback()
        }

        override fun onCapabilitiesChanged(
            network: Network,
            networkCapabilities: NetworkCapabilities
        ) {
            postNetworkCallback()
        }
    }

    fun postNetworkCallback() {
        callbackRunnable?.let { handler.removeCallbacks(it) }
        callbackRunnable = Runnable {
            val capabilities = conManager.getNetworkCapabilities(conManager.activeNetwork)
            val isNetworkAvailable = (capabilities != null) && isInternetAvailable()
            if (isNetworkAvailable) {
                postValue(true)
                Timber.d("----NetworkManager: true")
            } else {
                postValue(false)
                Timber.d("----NetworkManager: false")
            }
        }
        callbackRunnable?.let { handler.postDelayed(it, TIME_DELAY_CHECK_NETWORK) }
    }

    private fun isInternetAvailable(): Boolean {
        return try {
            //Ping google dns
            val process = Runtime.getRuntime().exec("ping -c 1 8.8.8.8")
            val exitValue = process.waitFor()
            exitValue == 0
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}
