package com.bkplus.android.ui.tools

import android.net.Uri
import android.util.Log
import androidx.core.content.FileProvider
import androidx.navigation.fragment.findNavController
import com.admob.bkp.library.adnative.NativeAdType
import com.bkplus.android.ads.AdUnit
import com.bkplus.android.ads.AdsContainer
import com.bkplus.android.common.BasePrefers
import com.bkplus.android.common.dialog.BaseFullScreenDialogFragment
import com.bkplus.android.ui.tools.splitPdf.adapter.SuccessSplitFile
import com.bkplus.android.ui.tools.splitPdf.adapter.SuccessSpitAdapter
import com.bkplus.android.ultis.deleteMlKitCacheFile
import com.bkplus.android.ultis.getFileName
import com.bkplus.android.ultis.getFilePathFromUri
import com.bkplus.android.ultis.gone
import com.bkplus.android.ultis.openSavedFile
import com.bkplus.android.ultis.setOnSingleClickListener
import com.bkplus.android.ultis.shareFile
import com.pdf.reader.all.editor.BuildConfig
import com.pdf.reader.all.editor.R
import com.pdf.reader.all.editor.databinding.FragmentSuccessBinding
import dagger.hilt.android.AndroidEntryPoint
import java.io.File
import javax.inject.Inject

@AndroidEntryPoint
class SuccessFragment : BaseFullScreenDialogFragment<FragmentSuccessBinding>() {
    override val layoutId = R.layout.fragment_success
    @Inject
    lateinit var sharedPrefers: BasePrefers
    @Inject
    lateinit var adsContainer: AdsContainer
    lateinit var fileUri: Uri
    lateinit var cacheUri: Uri

    lateinit var listFile: List<SuccessSplitFile>

    private val adapter by lazy { SuccessSpitAdapter() }

    private var listener: EventClickListener? = null


    override fun setupData() {
        super.setupData()
        if (::cacheUri.isInitialized) {
            deleteMlKitCacheFile(cacheUri)
        }
    }

    override fun setupUI() {
        super.setupUI()
        binding.apply {
            itemPdf.imgDragHandle.gone()
            context?.let { ctx ->
                if (::listFile.isInitialized) {
                    binding.isSplit = true
                    setupAdapter()
                } else {
                    binding.isSplit = false
                    itemPdf.tvFileName.text = getFileName(ctx, fileUri)
                    itemPdf.tvTimeAndSize.text = getFilePathFromUri(ctx, fileUri)
                    itemPdf.imgCheck.gone()
                }
            }
        }
    }

    override fun setupListener() {
        super.setupListener()
        binding.apply {
            btnBack.setOnSingleClickListener {
                listener?.onBackClick()
                dismiss()
            }
            btnHome.setOnSingleClickListener {
                listener?.onHomeClick()
                findNavController().navigate(R.id.homeFragment)
                dismiss()
            }
            btnShare.setOnSingleClickListener {
                if (::fileUri.isInitialized && ::cacheUri.isInitialized) {
                    context?.let { ctx ->
                        shareFile(ctx, fileUri)
                        Log.d("---SuccessFragment", "file uri: $fileUri")
                    }
                } else if (::listFile.isInitialized) {
                    context?.let { ctx ->
                        val sharedItem = listFile.find { it.isSelected }
                        Log.d("---SuccessFragment", "setupAdapterListener: $sharedItem")
                        sharedItem?.uri?.let { uri ->
                            shareFile(ctx, uri)
                        }
                    }
                }
            }
            btnOpenFile.setOnSingleClickListener {
                if (::fileUri.isInitialized && ::cacheUri.isInitialized) {
                    context?.let { ctx ->
                        val filePath = File(fileUri.path ?: "").absolutePath
                        Log.d("---SuccessFragment", "filepath: $filePath")
                        openSavedFile(ctx, fileUri)
                    }
                } else if (::listFile.isInitialized) {
                    context?.let { ctx ->
                        val openedItem = listFile.find { it.isSelected }
                        Log.d("---SuccessFragment", "setupAdapterListener: $openedItem")
                        openedItem?.uri?.let { uri ->
                            openSavedFile(ctx, uri)
                        }
                    }
                }
            }
            setupAdapterListener()
        }
    }

    override fun onStart() {
        super.onStart()
        showNativeAd()
    }

    private fun setupAdapter() {
        binding.apply {
            rcvSplitFiles.adapter = adapter
        }
        adapter.updateItems(listFile)
    }

    private fun setupAdapterListener() {
        if (!(::listFile.isInitialized)) return
        adapter.setOnItemClickListener { clickedItem ->
            if (listFile.find {
                it.isSelected
            } == clickedItem) return@setOnItemClickListener

            val newList = listFile.map { item ->
                item.copy(isSelected = item == clickedItem)
            }
            adapter.updateItems(newList)
            listFile = newList
            adapter.notifyDataSetChanged()

            val selectedItem = newList.find { it.isSelected }
            Log.d("---SuccessFragment", "setupAdapterListener: $newList")
            Log.d("---SuccessFragment", "Selected: $selectedItem")
        }

    }
    private fun showNativeAd(){
        binding.apply {
            adsContainer.loadAndShowNative(
                this@SuccessFragment,
                sharedPrefers.native_successfully && sharedPrefers.native_inside,
                AdUnit.NATIVE_INSIDE,
                AdUnit.NATIVE_INSIDE_2F,
                frNativeAds,
                shimmerContainerNative1,
                flAdplaceholderActivity,
                R.layout.native_large_2,
                NativeAdType.LARGE_2
            )
        }
    }

    fun setEventClickListener(listener: EventClickListener?) {
        this.listener = listener
    }

    interface EventClickListener {
        fun onBackClick()
        fun onHomeClick()
    }


}