package com.bkplus.android.ui.tools

import android.app.Activity
import android.content.ContentValues
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.net.toFile
import androidx.core.net.toUri
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.withStarted
import com.bkplus.android.SharedViewModel
import com.bkplus.android.ads.AdUnit
import com.bkplus.android.ads.AdsContainer
import com.bkplus.android.common.BasePrefers
import com.bkplus.android.common.fragment.BaseFragmentNotRequireVM
import com.bkplus.android.ui.widget.dialog.FileNameBottomSheetDialog
import com.bkplus.android.ultis.findNavControllerSafely
import com.bkplus.android.ultis.getUniqueFile
import com.bkplus.android.ultis.setOnSingleClickListener
import com.bkplus.android.ultis.showFileNameDialog
import com.bkplus.android.ultis.showSuccessDialog
import com.bkplus.android.ultis.toastDebug
import com.pdf.reader.all.editor.BuildConfig
import com.pdf.reader.all.editor.R
import com.pdf.reader.all.editor.databinding.FragmentToolsBinding
import com.google.mlkit.vision.documentscanner.GmsDocumentScannerOptions
import com.google.mlkit.vision.documentscanner.GmsDocumentScanning
import com.google.mlkit.vision.documentscanner.GmsDocumentScanningResult
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject
import kotlin.getValue

@AndroidEntryPoint
class ToolsNavFragment : BaseFragmentNotRequireVM<FragmentToolsBinding>() {
    override val layoutId = R.layout.fragment_tools
    @Inject
    lateinit var basePrefers: BasePrefers

    @Inject
    lateinit var adsContainer: AdsContainer

    private val sharedViewModel: SharedViewModel by activityViewModels()

private val scannerLauncher =
        registerForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                val data = result.data
                val scanningResult = GmsDocumentScanningResult.fromActivityResultIntent(data)
                scanningResult?.pdf?.let { pdf ->
                    Log.d("---MLKit", "PDF saved at: ${pdf.uri}")
                    showFileNameDialog(
                        title = getString(R.string.file_name),
                        currentName = "PDF reader_${System.currentTimeMillis()}.pdf",
                        childFragmentManager,
                        false,
                        isRename = false,
                        object : FileNameBottomSheetDialog.FileNameListener {
                            override fun onSaved(fileName: String) {
                                saveMlKitFileToDownloads(cacheUri = pdf.uri, fileName)
                            }

                            override fun onCancel() {}

                        }
                    )
                }
            }
        }


    override fun setupUI() {
        super.setupUI()
        binding?.apply {
            btnScanPDF.setOnSingleClickListener {
                adsContainer.loadAndShowInterWithIntent(
                    requireActivity(),
                    basePrefers.inter_inside,
                    AdUnit.INTER_INSIDE,
                    AdUnit.INTER_INSIDE_2F
                ){
                    openScanner()
                }
            }
            btnImagePdf.setOnSingleClickListener {
                sharedViewModel.clearListUriSelected()
                findNavControllerSafely()?.navigate(R.id.imageToPdfFragment)
            }
            btnSplitPdf.setOnSingleClickListener {
                sharedViewModel.listItemPageSelect.clear()
                sharedViewModel.listSplitFile.clear()
                findNavControllerSafely()?.navigate(R.id.selectSplitPdfFragment)
            }
            btnMergePdf.setOnSingleClickListener {
                sharedViewModel.listFileSelected.clear()
                findNavControllerSafely()?.navigate(R.id.selectPdfFragment)
            }
        }
    }

    fun openScanner() {
        val options = GmsDocumentScannerOptions.Builder()
            .setResultFormats(GmsDocumentScannerOptions.RESULT_FORMAT_PDF)
            .setGalleryImportAllowed(true)
            .setScannerMode(GmsDocumentScannerOptions.SCANNER_MODE_FULL)
            .build()
        val scanner = GmsDocumentScanning.getClient(options)
        scanner.getStartScanIntent(requireActivity())
            .addOnSuccessListener { intentSender ->
                val request = IntentSenderRequest.Builder(intentSender).build()
                viewLifecycleOwner.lifecycleScope.launch {
                    lifecycle.withStarted {
                        scannerLauncher.launch(request)
                    }
                }
            }
            .addOnFailureListener { e ->
                Log.e("MLKit", "Failed to open scanner", e)
            }
    }

    private fun saveMlKitFileToDownloads(cacheUri: Uri, fileName: String) {
        try {
            context?.let { ctx ->
                val inputStream = ctx.contentResolver.openInputStream(cacheUri)
                val cleanName = if (fileName.endsWith(".pdf", ignoreCase = true)) {
                    fileName
                } else {
                    "$fileName.pdf"
                }
                val uri = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    val values = ContentValues().apply {
                        put(MediaStore.Files.FileColumns.DISPLAY_NAME, cleanName)
                        put(MediaStore.Files.FileColumns.MIME_TYPE, "application/pdf")
                        put(MediaStore.Files.FileColumns.RELATIVE_PATH, Environment.DIRECTORY_DOCUMENTS)
                    }

                    val resolver = ctx.contentResolver
                    resolver.insert(MediaStore.Files.getContentUri("external"), values)?.also { targetUri ->
                        resolver.openOutputStream(targetUri)?.use { outputStream ->
                            inputStream?.copyTo(outputStream)
                        }
                        Log.d("---MLKit", "Saved to: $targetUri")
                        toastDebug("Saved to: $targetUri")
                    }
                } else {
                    val documentsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS)
                    val baseName = cleanName.removeSuffix(".pdf")
                    val file = getUniqueFile(documentsDir, baseName, "pdf")
                    FileOutputStream(file).use { outputStream ->
                        inputStream?.copyTo(outputStream)
                    }
                    Log.d("---MLKit", "Saved to legacy path: ${file.absolutePath}")
                    toastDebug("Saved to ${file.absolutePath}")
                    Uri.fromFile(file)
                }
                showSuccessDialog(fragmentManager = childFragmentManager, uri.toString().toUri(), cacheUri)
            }

        } catch (e: Exception) {
            Log.e("---MLKit", "Error saving file", e)
        }
    }
}