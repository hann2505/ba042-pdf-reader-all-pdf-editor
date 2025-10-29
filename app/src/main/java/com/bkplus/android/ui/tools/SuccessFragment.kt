package com.bkplus.android.ui.tools

import android.net.Uri
import android.util.Log
import androidx.navigation.fragment.findNavController
import com.bkplus.android.common.dialog.BaseFullScreenDialogFragment
import com.bkplus.android.ui.tools.splitPdf.adapter.SuccessSpitAdapter
import com.bkplus.android.ui.tools.splitPdf.adapter.SuccessSplitFile
import com.bkplus.android.ultis.deleteMlKitCacheFile
import com.bkplus.android.ultis.getFileName
import com.bkplus.android.ultis.getFilePathFromUri
import com.bkplus.android.ultis.gone
import com.bkplus.android.ultis.openSavedFile
import com.bkplus.android.ultis.setOnSingleClickListener
import com.bkplus.android.ultis.shareFile
import com.bkplus.android.ultis.toArrayList
import com.bkplus.base.R
import com.bkplus.base.databinding.FragmentSuccessBinding
import java.io.File

class SuccessFragment : BaseFullScreenDialogFragment<FragmentSuccessBinding>() {
    override val layoutId = R.layout.fragment_success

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

    private fun setupAdapter() {
        binding.apply {
            rcvSplitFiles.adapter = adapter
        }
        adapter.updateItems(listFile.toArrayList())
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
            adapter.updateItems(newList.toArrayList())
            listFile = newList
            adapter.notifyDataSetChanged()

            val selectedItem = newList.find { it.isSelected }
            Log.d("---SuccessFragment", "setupAdapterListener: $newList")
            Log.d("---SuccessFragment", "Selected: $selectedItem")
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