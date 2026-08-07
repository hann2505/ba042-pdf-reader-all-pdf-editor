package com.bkplus.android.ui.tools.mergePdf.fragment

import android.net.Uri
import android.util.Log
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.ItemTouchHelper
import com.admob.bkp.library.adnative.NativeAdType
import com.bkplus.android.SharedViewModel
import com.bkplus.android.ads.AdUnit
import com.bkplus.android.ads.AdsContainer
import com.bkplus.android.common.BasePrefers
import com.bkplus.android.common.fragment.BaseFragment
import com.bkplus.android.data.local.favorite_database.FileInfo
import com.bkplus.android.ui.tools.mergePdf.adapter.MergePdfAdapter
import com.bkplus.android.ui.tools.mergePdf.viewmodel.MergePdfViewModel
import com.bkplus.android.ui.widget.ProcessDialog
import com.bkplus.android.ui.widget.dialog.FileNameBottomSheetDialog
import com.bkplus.android.ultis.findNavControllerSafely
import com.bkplus.android.ultis.gone
import com.bkplus.android.ultis.helper.ItemGridTouchHelperCallback
import com.bkplus.android.ultis.mergePdfFiles
import com.bkplus.android.ultis.setOnSingleClickListener
import com.bkplus.android.ultis.showFileNameDialog
import com.bkplus.android.ultis.showSuccessDialog
import com.bkplus.android.ultis.toastDebug
import com.pdf.reader.all.editor.BuildConfig
import com.pdf.reader.all.editor.R
import com.pdf.reader.all.editor.databinding.FragmentMergePdfBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.lang.annotation.Native
import javax.inject.Inject
@AndroidEntryPoint

class MergePdfFragment : BaseFragment<FragmentMergePdfBinding, MergePdfViewModel>() {

    override val viewModel: MergePdfViewModel by viewModels()

    private val sharedViewModel: SharedViewModel by activityViewModels()
    override val layoutId = R.layout.fragment_merge_pdf

    private val adapter by lazy { MergePdfAdapter() }

    private val processDialog: ProcessDialog by lazy { ProcessDialog() }
    @Inject
    lateinit var basePrefers: BasePrefers

    @Inject
    lateinit var adsContainer: AdsContainer


    override fun setupUI() {
        super.setupUI()
        setupAdapter()
        listenToAdapter()
        binding?.imgReward.gone()
    }

    override fun onStart() {
        super.onStart()
        showAdNative()
    }

    override fun setupListener() {
        super.setupListener()
        binding?.apply {
            tvAdd.setOnSingleClickListener {
                findNavControllerSafely()?.popBackStack()
            }
            imgBack.setOnSingleClickListener {
                findNavControllerSafely()?.popBackStack()
            }
            btnMerge.setOnSingleClickListener {
                showFileNameDialog(
                    title = getString(R.string.file_name),
                    currentName = "PDF reader_${System.currentTimeMillis()}.pdf",
                    childFragmentManager,
                    true,
                    isRename = false,
                    object : FileNameBottomSheetDialog.FileNameListener {
                        override fun onSaved(fileName: String) {
                            mergePdf(fileName)
                        }

                        override fun onCancel() {
                        }

                    }
                )
            }
        }
        setupAdapterListener()
    }

    private fun setupAdapter() {
        adapter.updateItems(sharedViewModel.listFileSelected)
        val callback = ItemGridTouchHelperCallback(adapter)
        val itemTouchHelper = ItemTouchHelper(callback)
        itemTouchHelper.attachToRecyclerView(binding?.rcvFile)
    }

    private fun setupAdapterListener() {
        binding?.rcvFile?.adapter = adapter
        adapter.setItemClickLister(object : MergePdfAdapter.ItemClickListener {
            override fun onRemove(item: FileInfo) {
                sharedViewModel.listFileSelected.remove(item)
                adapter.updateItems(sharedViewModel.listFileSelected)
                adapter.notifyDataSetChanged()
                listenToAdapter()
            }

            override fun onMove(items: ArrayList<FileInfo>) {
                sharedViewModel.listFileSelected = items
                listenToAdapter()
            }


        })
    }

    private fun listenToAdapter() {
        binding?.apply {
            this.isEmpty = sharedViewModel.listFileSelected.isEmpty()
            val canBeMerged = sharedViewModel.listFileSelected.size > 1
            this.btnMerge.apply {
                isSelected = canBeMerged
                isEnabled = canBeMerged
            }
            this.btnMerge.text = getString(R.string.merge_file, sharedViewModel.listFileSelected.size)
        }
    }

    private fun mergePdf(fileName: String) {
        val ctx = context ?: return
        val paths = sharedViewModel.listFileSelected.map {
            it.storagePath
        }
        if (paths.isEmpty()) return

        showProcessing()

        val cleanName = if (fileName.endsWith(".pdf", ignoreCase = true)) {
            fileName
        } else {
            "$fileName.pdf"
        }

        lifecycleScope.launch(Dispatchers.IO) {
//            val byteArray = mergePdfsToBytes(paths)
//            val resultUri = saveMergedPdf(ctx, cleanName, byteArray)
            val resultUri = mergePdfFiles(ctx, paths, cleanName)
            withContext(Dispatchers.Main) {
                if (resultUri != null) {
                    sharedViewModel.clearListUriSelected()
                    showSuccessDialog(childFragmentManager, resultUri, Uri.EMPTY)
                    if (processDialog.isAdded || processDialog.isVisible) {
                        processDialog.dismiss()
                    }
                    Log.d("---ConvertImageToPdfFragment", "convertImageToPdf: $resultUri")
                } else {
                    if (processDialog.isAdded || processDialog.isVisible) {
                        toastDebug("Something went wrong")
                        processDialog.dismiss()
                    }
                }
            }
        }
    }

    private fun showProcessing() {
        processDialog.apply {
            isCancelable = false
        }.show(childFragmentManager, ProcessDialog::class.java.simpleName)
    }

    private fun showAdNative(){
        binding?.apply {
            adsContainer.loadAndShowNative(
                this@MergePdfFragment,
                basePrefers.native_merge_pdf && basePrefers.native_inside,
                AdUnit.NATIVE_INSIDE,
                AdUnit.NATIVE_INSIDE_2F,
                frNativeAdsActivity,
                shimmerContainerNative1,
                flAdplaceholderActivity,
                R.layout.native_medium,
                NativeAdType.MEDIUM_2
            )
        }
    }
}