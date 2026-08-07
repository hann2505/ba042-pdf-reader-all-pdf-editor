package com.bkplus.android.ui.tools.imageToPdf.fragment

import android.net.Uri
import android.util.Log
import androidx.core.view.isVisible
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
import com.bkplus.android.ui.tools.SuccessFragment
import com.bkplus.android.ui.tools.imageToPdf.adapter.ConvertAdapter
import com.bkplus.android.ui.tools.imageToPdf.viewmodel.ConvertViewModel
import com.bkplus.android.ui.widget.ProcessDialog
import com.bkplus.android.ui.widget.dialog.FileNameBottomSheetDialog
import com.bkplus.android.ultis.convertBitmapsToCacheFiles
import com.bkplus.android.ultis.createPdfFromImages
import com.bkplus.android.ultis.deleteCacheFiles
import com.bkplus.android.ultis.findNavControllerSafely
import com.bkplus.android.ultis.gone
import com.bkplus.android.ultis.helper.ItemGridTouchHelperCallback
import com.bkplus.android.ultis.setOnSingleClickListener
import com.bkplus.android.ultis.showFileNameDialog
import com.bkplus.android.ultis.showSuccessDialog
import com.bkplus.android.ultis.toastDebug
import com.bkplus.android.ultis.uriToBitmap
import com.pdf.reader.all.editor.BuildConfig
import com.pdf.reader.all.editor.R
import com.pdf.reader.all.editor.databinding.FragmentConvertBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject
import kotlin.collections.plus

@AndroidEntryPoint
class ConvertImageToPdfFragment : BaseFragment<FragmentConvertBinding, ConvertViewModel>() {
    override val viewModel: ConvertViewModel by viewModels()
    override val layoutId = R.layout.fragment_convert
    @Inject
    lateinit var basePrefers: BasePrefers
    @Inject
    lateinit var adsContainer: AdsContainer

    private val sharedViewModel: SharedViewModel by activityViewModels()

    private val adapter by lazy { ConvertAdapter() }
    private val processDialog by lazy { ProcessDialog() }

    override fun setupData() {
        super.setupData()
        observeData()
    }

    override fun setupUI() {
        super.setupUI()
        setupAdapter()
//        setupButtonConvert()
    }

    override fun onStart() {
        super.onStart()
        showNativeAd()
    }

    private fun setupAdapter() {
        binding?.rcvImage?.adapter = adapter
        val callback = ItemGridTouchHelperCallback(adapter)
        val itemTouchHelper = ItemTouchHelper(callback)
        itemTouchHelper.attachToRecyclerView(binding?.rcvImage)
    }

    override fun setupListener() {
        super.setupListener()
        binding?.apply {
            imgBack.setOnSingleClickListener {
                findNavControllerSafely()?.popBackStack()
            }
            imgClose.setOnSingleClickListener {
                layoutLongPress.gone()
            }
            btnCovert.setOnSingleClickListener {
                showFileNameDialog(
                    title = getString(R.string.file_name),
                    currentName = "PDF reader_${System.currentTimeMillis()}.pdf",
                    childFragmentManager,
                    true,
                    isRename = false,
                    object : FileNameBottomSheetDialog.FileNameListener {
                        override fun onSaved(fileName: String) {
                            convertImageToPdf(fileName)
                        }

                        override fun onCancel() {}
                    })
            }
        }
        adapterClickListener()
    }

    private fun convertImageToPdf(fileName: String) {
        val ctx = context ?: return
        val uris = sharedViewModel.listUriSelectedLiveData.value ?: emptyList()
        if (uris.isEmpty()) return

        showProcessing()

        val cleanName = if (fileName.endsWith(".pdf", ignoreCase = true)) {
            fileName
        } else {
            "$fileName.pdf"
        }

        lifecycleScope.launch(Dispatchers.IO) {
            val listBitmap = uris.map { uri ->
                uriToBitmap(ctx, uri)
            }

            val listPaths = convertBitmapsToCacheFiles(ctx, listBitmap)
            val resultUri = createPdfFromImages(ctx, listPaths, cleanName)
            withContext(Dispatchers.Main) {
                if (resultUri != null) {
                    deleteCacheFiles(listPaths)
                    showSuccessDialog(
                        childFragmentManager,
                        resultUri,
                        Uri.EMPTY,
                        object : SuccessFragment.EventClickListener {
                            override fun onBackClick() {}

                            override fun onHomeClick() {
                                sharedViewModel.clearListUriSelected()
                            }

                        }
                    )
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

    private fun observeData() {
        lifecycleScope.launch {
            sharedViewModel.listUriSelectedLiveData.observe(viewLifecycleOwner) {
                val fullItems = it + Uri.EMPTY
                adapter.submitList(ArrayList(fullItems))
                setupButtonConvert(it)
                fullItems.forEachIndexed { index, uri ->
                    Log.e("---ConvertImageToPdfFragment", "observeData: $index - $uri")
                }
            }
        }
    }

    private fun adapterClickListener() {
        adapter.clickItemConvertListener = object : ConvertAdapter.ClickItemConvertListener {
            override fun closeItem(item: Uri) {
                sharedViewModel.removeUri(item)
                adapter.notifyDataSetChanged()
            }

            override fun addNewItem() {
                findNavControllerSafely()?.popBackStack()
            }

            override fun moveItem(fromPosition: Int, toPosition: Int) {
                sharedViewModel.reorderItems(fromPosition, toPosition)
            }
        }
    }


    private fun setupButtonConvert(uriList: ArrayList<Uri>) {
        binding?.apply {
            covertContainer.isVisible = uriList.isNotEmpty()
            val count = uriList.size
            btnCovert.text = getString(R.string.convert_page, count)
        }
    }
    private fun showNativeAd(){
        binding?.apply {
            adsContainer.loadAndShowNative(
                this@ConvertImageToPdfFragment,
                basePrefers.native_image_to_pdf && basePrefers.native_inside,
                AdUnit.NATIVE_INSIDE,
                AdUnit.NATIVE_INSIDE_2F,
                frNativeAdsActivity,
                shimmerContainerNative1,
                flAdplaceholderActivity,
                R.layout.native_medium,
                NativeAdType.MEDIUM_1
            )
        }
    }

}