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
import com.bkplus.android.common.fragment.BaseFragmentNotRequireVM
import com.bkplus.android.ui.widget.dialog.FileNameBottomSheetDialog
import com.bkplus.android.ultis.setOnSingleClickListener
import com.bkplus.android.ultis.showFileNameDialog
import com.bkplus.android.ultis.showSuccessDialog
import com.bkplus.base.R
import com.bkplus.base.databinding.FragmentToolsBinding
import com.google.mlkit.vision.documentscanner.GmsDocumentScannerOptions
import com.google.mlkit.vision.documentscanner.GmsDocumentScanning
import com.google.mlkit.vision.documentscanner.GmsDocumentScanningResult
import java.io.File
import java.io.FileOutputStream

class ToolsNavFragment : BaseFragmentNotRequireVM<FragmentToolsBinding>() {
    override val layoutId = R.layout.fragment_tools

    private val scannerLauncher =
        registerForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                val data = result.data
                val scanningResult = GmsDocumentScanningResult.fromActivityResultIntent(data)
                scanningResult?.pdf?.let { pdf ->
                    Log.d("---MLKit", "PDF saved at: ${pdf.uri}")
                    showFileNameDialog(
                        childFragmentManager,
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
                openScanner()
            }
            btnImagePdf.setOnSingleClickListener {

            }
            btnSplitPdf.setOnSingleClickListener {

            }
            btnMergePdf.setOnSingleClickListener {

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
                scannerLauncher.launch(request)
            }
            .addOnFailureListener { e ->
                Log.e("MLKit", "Failed to open scanner", e)
            }
    }

    private fun saveMlKitFileToDownloads(cacheUri: Uri, fileName: String) {
        try {
            context?.let { ctx ->
                val inputStream = ctx.contentResolver.openInputStream(cacheUri)

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    val values = ContentValues().apply {
                        put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                        put(MediaStore.Downloads.MIME_TYPE, "application/pdf")
                        put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/Scans")
                    }

                    val resolver = ctx.contentResolver
                    val targetUri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)

                    targetUri?.let { uri ->
                        resolver.openOutputStream(uri)?.use { outputStream ->
                            inputStream?.copyTo(outputStream)
                        }
                        Log.d("---MLKit", "Saved to: $uri")
                        toast("Saved to: $uri")
                    }
                } else {
                    val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
                    val scansDir = File(downloadsDir, "Scans")
                    if (!scansDir.exists()) scansDir.mkdirs()

                    val file = File(scansDir, fileName)
                    FileOutputStream(file).use { outputStream ->
                        inputStream?.copyTo(outputStream)
                    }

                    Log.d("---MLKit", "Saved to legacy path: ${file.absolutePath}")
                    toast("Saved to ${file.absolutePath}")
                }
                showSuccessDialog(fragmentManager = childFragmentManager, fileName, cacheUri)
            }

        } catch (e: Exception) {
            Log.e("---MLKit", "Error saving file", e)
        }
    }
}