package com.bkplus.android.ui.main.home.readpdf


import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.provider.MediaStore
import android.util.Log
import androidx.core.content.FileProvider
import androidx.core.net.toUri
import androidx.core.view.isVisible
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.bkplus.android.common.fragment.BaseFragment
import com.bkplus.android.data.local.favorite_database.FileInfo
import com.bkplus.android.ui.main.home.ReaderViewModel
import com.bkplus.android.ui.widget.bottomdialog.BottomMoreViewPDF
import com.bkplus.android.ultis.getRealPathFromUri
import com.bkplus.android.ultis.shareFile

import com.pdf.reader.all.editor.R
import com.pdf.reader.all.editor.databinding.FragmentReaderViewPdfBinding
import com.example.pdf_lib.viewModel.MagicalPECViewModel
import com.view.pdf_view.PDFView
import com.view.pdf_view.scroll.CustomScrollHandle
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import java.io.File
import kotlin.getValue

@AndroidEntryPoint
class ReaderViewPdf : BaseFragment<FragmentReaderViewPdfBinding, ReaderViewModel>() {
    override val viewModel: ReaderViewModel by viewModels()
    override val layoutId: Int
        get() = R.layout.fragment_reader_view_pdf

    private var configurator: PDFView.Configurator? = null
    private val args by navArgs<ReaderViewPdfArgs>()
    private val magicalPECViewModel: MagicalPECViewModel by viewModels()
    private lateinit var previewAdapter: ViewPdfAdapter
    private var filePath: String? = ""


    override fun setupListener() {
        super.setupListener()
        binding?.apply {
            backBtn.setOnClickListener {
                findNavController().popBackStack()
            }
            imgShare.setOnClickListener {
                context?.let { ctx ->
                    val path = args.fileInfo.storagePath
                    val uri: Uri = if (path.startsWith("content://")) {
                        Uri.parse(path)
                    } else {
                        val file = File(path)
                        FileProvider.getUriForFile(ctx, "${ctx.packageName}.fileprovider", file)
                    }

                    shareFile(ctx, uri)
                }
            }

            imgMore.setOnClickListener {
                BottomMoreViewPDF.newInstance(args.fileInfo).apply {
                    clickBottomListener = object : BottomMoreViewPDF.ClickBottomViewPDFListener {
                        override fun onClickFullScreen(isFullScreen: Boolean) {
                            binding?.isFullScreen = isFullScreen
                        }

                        override fun onClickEyeProtect(isEyeProtect: Boolean) {
                            protectEyeColorView.isVisible = isEyeProtect
                        }
                    }
                    updateSwitchEyeProtected = { protectEyeColorView.isVisible }
                    updateSwitchFullScreen = { isFullScreen == true }
                }.show(childFragmentManager)
            }
            imgCloseFullScreen.setOnClickListener {
                isFullScreen = false
            }
        }
    }

    override fun setupUI() {
        super.setupUI()
        binding?.apply {
            isFullScreen = false
        }
    }

    override fun setupData() {
        super.setupData()
         filePath = if (args.fileInfo.storagePath.startsWith("content://") || args.fileInfo.storagePath.startsWith("file://")){
            getRealPathFromUri(requireContext(), args.fileInfo.storagePath.toUri())
        } else {
            args.fileInfo.storagePath
        }
        binding?.apply {
            configurator = pdfView.fromFile(File(filePath))
                .password(args.password)
                .defaultPage(0)
                .enableAnnotationRendering(true)
                .swipeHorizontal(false)
                .enableSwipe(true)
                .spacing(10)
                .enableAntialiasing(true)
                .scrollHandle(CustomScrollHandle(requireContext()))
                .onPageChange { page, pageCount ->
                    tvPage.text = "${page + 1}/${pageCount}"
                    rclPage.scrollToPosition(page)
                    previewAdapter.updatePositionSelect(page)
                }
            configurator?.load()
            initAdapter()
            handleObserver()
        }
        viewModel.insertLog(args.fileInfo, System.currentTimeMillis())
    }

    private fun initAdapter() {
        filePath?.let {
            previewAdapter = ViewPdfAdapter(
                requireContext(),
                it,
                binding?.rclPage ?: return,
                args.password,
                {
                    toast("PDF password invalide")
                }
            )
        }

        binding?.rclPage?.adapter = previewAdapter
        previewAdapter.setOnClickItemReaderView(object : ViewPdfAdapter.EventClickItemReaderView {
            override fun onClickItem(item: Bitmap, position: Int) {
                configurator?.defaultPage(position)
                configurator?.load()
            }
        })
    }

    private fun handleObserver() {
        binding?.apply {
            magicalPECViewModel.pecCoreStatus.observe(viewLifecycleOwner) {
                when (it) {
                    MagicalPECViewModel.PECCoreStatusEnum.IDLE -> {

                    }

                    MagicalPECViewModel.PECCoreStatusEnum.PROCESSING -> {
                        showHideLoading(true)
                    }

                    MagicalPECViewModel.PECCoreStatusEnum.SUCCESS -> {
                        // configurator?.refresh(pdfView.currentPage)

                        showHideLoading(false)
                    }

                    MagicalPECViewModel.PECCoreStatusEnum.FAILED -> {
                        showHideLoading(false)
                    }

                    else -> {

                    }
                }
            }
        }
    }


}