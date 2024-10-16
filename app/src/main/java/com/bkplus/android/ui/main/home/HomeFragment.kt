package com.bkplus.android.ui.main.home

import android.os.Bundle
import android.os.Environment
import android.util.Log
import androidx.fragment.app.viewModels
import com.bkplus.android.ads.AdsContainer
import com.bkplus.android.common.fragment.BaseFragment
import com.bkplus.android.core.ffmeg.AudioEffect
import com.bkplus.android.core.ffmeg.Effect
import com.bkplus.android.core.ffmeg.EffectBuilder
import com.bkplus.android.core.mediaplayer.MediaPlayerHelper
import com.bkplus.android.ui.widget.ForceUpdateDialog
import com.bkplus.android.ultis.setOnSingleClickListener
import com.bkplus.android.ultis.setupShowForceUpdate
import com.harrison.myapplication.R
import com.harrison.myapplication.databinding.FragmentHomeBinding
import com.qrcode.ai.app.ui.main.widget.OptionUpdateDialog
import dagger.hilt.android.AndroidEntryPoint
import java.io.File
import javax.inject.Inject
import kotlin.random.Random

@AndroidEntryPoint
class HomeFragment : BaseFragment<FragmentHomeBinding, HomeViewModel>() {

    @Inject
    lateinit var mediaPlayerHelper: MediaPlayerHelper
    @Inject
    lateinit var adsContainer: AdsContainer
    override val layoutId: Int
        get() = R.layout.fragment_home
    override val viewModel: HomeViewModel by viewModels()

    companion object {
        fun newInstance(): HomeFragment {
            val args = Bundle()
            val fragment = HomeFragment()
            fragment.arguments = args
            return fragment
        }

        var isShowDialogForceUpdate: Boolean? = true
    }

    override fun setupUI() {
        super.setupUI()
        setupShowForceUpdate(
            onShowForceUpdate = {
                val dialog = ForceUpdateDialog()
                dialog.isCancelable = false
                dialog.show(childFragmentManager, null)
            },
            onShowOptionUpdate = {
                if (isShowDialogForceUpdate == true) {
                    OptionUpdateDialog().show(childFragmentManager, null)
                    isShowDialogForceUpdate = false
                }
            }
        )
    }

    override fun setupData() {
        super.setupData()
/*        val downloadDir =
            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
        val outPutFile = File(downloadDir, "bkplus.mp3")
        AudioEffect.getInstance().applyEffect(
            inputFile = ,
            outputFile = outPutFile,
            effect = EffectBuilder.getEffect(Effect.ROBOT),
            onSuccess = {
                Log.d("----hungnv onSuccess", it.absolutePath)
                mediaPlayerHelper.bindLifecycle(lifecycle)
                mediaPlayerHelper.playAudio(it)
            },
            onError = {
                Log.d("----hungnv onError", it)
            },
            onShowLoading = {
                Log.d("----hungnv onShowLoading", it.toString())
            }
        )*/
    }

    override fun setupListener() {
        super.setupListener()
        binding?.apply {
            btnUploadFile.setOnSingleClickListener {
            }
        }
    }
}
