package com.bkplus.android.ultis

import android.Manifest
import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.net.wifi.WifiManager
import android.os.Build
import android.os.Environment
import android.provider.Settings
import android.util.Log
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.fragment.app.FragmentManager
import com.bkplus.android.MainActivity
import com.bkplus.android.common.BasePrefers
import com.bkplus.android.ui.widget.PermissionDialog
import com.pdf.reader.all.editor.BuildConfig
import com.google.android.play.core.review.ReviewException
import com.google.android.play.core.review.ReviewManagerFactory
import com.google.android.play.core.review.model.ReviewErrorCode
import com.pdf.reader.all.editor.R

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

fun Activity?.showInAppReview(
    onCompleteListener: () -> Unit = {},
    onError: (Exception?) -> Unit = {}
) {
    this?.let { activity ->
        val manager = ReviewManagerFactory.create(activity)
        val request = manager.requestReviewFlow()
        request.addOnCompleteListener { task ->
            if (task.isSuccessful) {
                // We got the ReviewInfo object
                val reviewInfo = task.result
                val flow = activity.let { manager.launchReviewFlow(it, reviewInfo) }
                flow.addOnCompleteListener {
                    onCompleteListener.invoke()
                }
            } else {
                // There was some problem, log or handle the error code.
                try {
                    val exception = task.exception
                    onError.invoke(exception)
                    if (exception is ReviewException) {
                        @ReviewErrorCode val reviewErrorCode = exception.errorCode
                        Log.d("---ReviewInApp", "Error $reviewErrorCode show in-app rating!")
                    } else {
                        Log.d("---ReviewInApp", "Error ${exception?.message} show in-app rating!")
                    }
                } catch (ex: Exception) {
                    Log.e("---ReviewInApp", "Error ${ex.message} show in-app rating!")
                    onError.invoke(ex)
                }

            }
        }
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

fun Activity?.requestStoragePermission(
    fragmentManager: FragmentManager,
    context: Context?,
    storagePermissionResultLauncher: ActivityResultLauncher<Intent>?,
    actionAllow: () -> Unit
) {
    if (this is MainActivity) {
        this.action = actionAllow
    }
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        if (Environment.isExternalStorageManager()) {
            actionAllow.invoke()
        } else {
            showPermissionDialog(fragmentManager, object : PermissionDialog.EventDialogConfirm {
                @RequiresApi(Build.VERSION_CODES.R)
                override fun goToSet() {
                    try {
                        val intent =
                            Intent().setAction(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION)
                                .setData(("package:" + BuildConfig.APPLICATION_ID).toUri())
                        storagePermissionResultLauncher?.launch(intent)
                    } catch (e: Exception) {
                        val intent =
                            Intent().setAction(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION)
                        storagePermissionResultLauncher?.launch(intent)
                    }
                }
            })
        }
    } else {
        this?.let {
            if (ContextCompat.checkSelfPermission(it, Manifest.permission.READ_EXTERNAL_STORAGE)
                == PackageManager.PERMISSION_GRANTED &&
                ContextCompat.checkSelfPermission(
                    it,
                    Manifest.permission.WRITE_EXTERNAL_STORAGE
                )
                == PackageManager.PERMISSION_GRANTED
            ) {
                actionAllow.invoke()
            } else {
                if (!shouldShowRequestPermissionRationale(Manifest.permission.READ_EXTERNAL_STORAGE)
                    && !BasePrefers.getPrefsInstance().isFirstRequestPermission
                    && ContextCompat.checkSelfPermission(
                        it,
                        Manifest.permission.READ_EXTERNAL_STORAGE
                    ) != PackageManager.PERMISSION_GRANTED
                ) {
                    showPermissionDialog(fragmentManager, object : PermissionDialog.EventDialogConfirm {
                        @RequiresApi(Build.VERSION_CODES.R)
                        override fun goToSet() {
                            try {
                                val intent =
                                    Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION).apply {
                                        data = "package:${context?.packageName}".toUri()
                                    }
                                context?.startActivity(intent)
                            } catch (ex: Exception) {
                                val intent =
                                    Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION)
                                context?.startActivity(intent)
                            }
                        }
                    })
                    return@let
                }
                BasePrefers.getPrefsInstance().isFirstRequestPermission = false
                ActivityCompat.requestPermissions(
                    it,
                    arrayOf(
                        Manifest.permission.READ_EXTERNAL_STORAGE,
                        Manifest.permission.WRITE_EXTERNAL_STORAGE
                    ),
                    10
                )
            }
        }
    }
}