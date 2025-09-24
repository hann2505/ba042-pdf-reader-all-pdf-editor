package com.bkplus.android.ui.tools.mergeToPdf

import android.net.Uri
import android.util.Log
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.flowWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.bkplus.android.SharedViewModel
import com.bkplus.android.common.dialog.BaseFullScreenDialogFragment
import com.bkplus.android.common.fragment.BaseFragment
import com.bkplus.android.data.local.favorite_database.FileInfo
import com.bkplus.android.ui.tools.mergeToPdf.adapter.MergePdfAdapter
import com.bkplus.android.ui.tools.mergeToPdf.viewmodel.MergePdfViewModel
import com.bkplus.android.ui.widget.FileNameBottomSheetDialog
import com.bkplus.android.ui.widget.ProcessDialog
import com.bkplus.android.ultis.createPdfFromImages
import com.bkplus.android.ultis.findNavControllerSafely
import com.bkplus.android.ultis.mergePdfsToBytes
import com.bkplus.android.ultis.saveMergedPdf
import com.bkplus.android.ultis.setOnSingleClickListener
import com.bkplus.android.ultis.showFileNameDialog
import com.bkplus.android.ultis.showSuccessDialog
import com.bkplus.android.ultis.toastDebug
import com.bkplus.base.R
import com.bkplus.base.databinding.FragmentMergePdfBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class MergePdfFragment : BaseFragment<FragmentMergePdfBinding, MergePdfViewModel>() {

    override val viewModel: MergePdfViewModel by viewModels()

    private val sharedViewModel: SharedViewModel by activityViewModels()
    override val layoutId = R.layout.fragment_merge_pdf

    private val adapter by lazy { MergePdfAdapter() }

    private val processDialog: ProcessDialog by lazy { ProcessDialog() }

    override fun setupUI() {
        super.setupUI()
//        observeData()
        adapter.updateItems(sharedViewModel.listFileSelected)
        listenToAdapter()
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
                    childFragmentManager,
                    object : FileNameBottomSheetDialog.FileNameListener {
                        override fun onSaved(fileName: String) {
                            mergePdf(fileName)
                        }

                        override fun onCancel() {
                            TODO("Not yet implemented")
                        }

                    }
                )
            }
        }
        setupAdapterListener()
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

            override fun onMove(fromPosition: Int, toPosition: Int) {

            }

        })
    }

    private fun listenToAdapter() {
        binding?.apply {
            this.isEmpty = sharedViewModel.listFileSelected.isEmpty
            this.btnMerge.text = getString(R.string.convert_page, sharedViewModel.listFileSelected.size)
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
            val byteArray = mergePdfsToBytes(paths)
            val resultUri = saveMergedPdf(ctx, cleanName, byteArray)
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

}