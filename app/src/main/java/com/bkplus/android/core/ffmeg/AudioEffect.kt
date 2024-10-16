package com.bkplus.android.core.ffmeg

import com.arthenica.mobileffmpeg.Config
import com.arthenica.mobileffmpeg.FFmpeg
import timber.log.Timber
import java.io.File

class AudioEffect {
    companion object {
        private const val TAG = "AudioEffect"
        private lateinit var instance: AudioEffect
        fun getInstance(): AudioEffect {
            if (!::instance.isInitialized) {
                instance = AudioEffect()
            }
            return instance
        }
    }

    fun applyEffect(
        inputFile: File,
        outputFile: File,
        effect: String,
        onSuccess: (File) -> Unit = {},
        onError: (String) -> Unit = {},
        onShowLoading: (Boolean) -> Unit = {},
    ) {
        onShowLoading.invoke(true)
        Timber.tag(TAG).d("applyEffect: %s", effect)
        Timber.tag(TAG).d("inputPath: %s", inputFile.absolutePath)
        Timber.tag(TAG).d("outputPath: %s", outputFile.absolutePath)
        Timber.tag(TAG).d("showLoading.........")
        val cmd =
            arrayOf("-y", "-i", inputFile.absolutePath, "-af", effect, outputFile.absolutePath)
        FFmpeg.execute(cmd)
        val rc = Config.getLastReturnCode()
        val output = Config.getLastCommandOutput()
        when (rc) {
            Config.RETURN_CODE_SUCCESS -> {
                Timber.tag(TAG).i("Command execution completed successfully.")
                onShowLoading.invoke(false)
                onSuccess.invoke(outputFile)
            }

            Config.RETURN_CODE_CANCEL -> {
                Timber.tag(TAG).i("Command execution cancelled by user.")
                onShowLoading.invoke(false)
                onError.invoke("Command execution cancelled by user.")
            }

            else -> {
                Timber.tag(TAG)
                    .i("Command execution failed with rc=%d and output=%s.", rc, output)
                onShowLoading.invoke(false)
                onError.invoke("Execution failed rc=$rc :$output")
            }
        }
    }
}