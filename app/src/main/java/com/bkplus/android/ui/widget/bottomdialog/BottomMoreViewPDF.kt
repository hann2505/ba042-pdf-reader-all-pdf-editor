package com.bkplus.android.ui.widget.bottomdialog

import androidx.core.net.toUri
import androidx.fragment.app.viewModels
import com.bkplus.android.common.dialog.BaseBottomSheetDialog
import com.bkplus.android.data.local.favorite_database.FileInfo
import com.bkplus.android.ui.main.favorite.FavoriteViewModel
import com.bkplus.android.ui.widget.dialog.FavoriteDialog
import com.bkplus.android.ultis.getRealPathFromUri
import com.bkplus.android.ultis.setOnSingleClickListener
import com.pdf.reader.all.editor.R
import com.pdf.reader.all.editor.databinding.BottomMoreViewPdfBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlin.getValue

@AndroidEntryPoint
class BottomMoreViewPDF : BaseBottomSheetDialog<BottomMoreViewPdfBinding>() {
    override val layoutId: Int
        get() = R.layout.bottom_more_view_pdf
    private val favouriteViewModel: FavoriteViewModel by viewModels()
    private var fileInfo: FileInfo? = null
    private var isFavorites = false
    var clickBottomListener: ClickBottomViewPDFListener? = null
    private val fileInfoDialog by lazy { FileInfoDialog() }


    companion object {
        fun newInstance(fileInfo: FileInfo): BottomMoreViewPDF {
            val fragment = BottomMoreViewPDF()
            fragment.fileInfo = fileInfo
            return fragment
        }
    }
    lateinit var updateSwitchEyeProtected: () -> Boolean
    lateinit var updateSwitchFullScreen: () -> Boolean

    override fun setupUI() {
        super.setupUI()
        binding.apply {
            isFavorites = favouriteViewModel.isFavourite(fileInfo?.id)
            imgHeart.setImageResource(if (isFavorites) R.drawable.ic_heart else R.drawable.ic_empty_heart)
            tvFileName.text = fileInfo?.name
            tvFilePath.text = when {
                fileInfo?.storagePath?.startsWith("content://") == true -> {
                    fileInfo?.storagePath?.toUri()?.let {
                        getRealPathFromUri(requireContext(), it) ?: fileInfo?.storagePath
                    }
                }
                else -> fileInfo?.storagePath
            }

            switchEyeProtect.isChecked = updateSwitchEyeProtected()
            switchFullScreen.isChecked = updateSwitchFullScreen()
        }
    }

    override fun setupListener() {
        super.setupListener()
        binding.apply {
            imgHeart.setOnClickListener {
                if (!isFavorites) {
                    favouriteViewModel.addFavourite(fileInfo?.toEntity())
                    isFavorites = !isFavorites
                    imgHeart.setImageResource(R.drawable.ic_heart)
                } else {
                    FavoriteDialog().apply {
                        listener = object : FavoriteDialog.OnClickListener {
                            override fun onClickYes() {
                                favouriteViewModel.removeFavourite(fileInfo?.toEntity())
                                isFavorites = !isFavorites
                                imgHeart.setImageResource(R.drawable.ic_empty_heart)
                            }
                        }
                    }.show(childFragmentManager)
                }
            }
            layoutFileInfo.setOnSingleClickListener {
                fileInfoDialog.setFileInfo(fileInfo)
                fileInfoDialog.show(childFragmentManager)
            }
            switchEyeProtect.setOnCheckedChangeListener { _, isChecked ->
                clickBottomListener?.onClickEyeProtect(isChecked)
            }
            switchFullScreen.setOnCheckedChangeListener { _, isChecked ->
                clickBottomListener?.onClickFullScreen(isChecked)
            }
        }


    }


    interface ClickBottomViewPDFListener {

        fun onClickFullScreen(isFullScreen: Boolean)
        fun onClickEyeProtect(isEyeProtect: Boolean)
    }
}