package com.bkplus.android.ui.widget.bottomdialog

import android.util.Log
import androidx.fragment.app.viewModels
import com.bkplus.android.common.dialog.BaseBottomSheetDialog
import com.bkplus.android.data.local.favorite_database.FileInfo
import com.bkplus.android.data.local.favorite_database.FileLog
import com.bkplus.android.ui.main.favorite.FavoriteViewModel
import com.bkplus.android.ui.main.home.ReaderViewModel
import com.bkplus.android.ui.widget.dialog.DeleteDialog
import com.bkplus.android.ui.widget.dialog.FavoriteDialog
import com.bkplus.android.ui.widget.dialog.FileNameBottomSheetDialog
import com.bkplus.android.ultis.deleteFileIfExist
import com.bkplus.android.ultis.renameFile
import com.bkplus.android.ultis.setOnSingleClickListener
import com.pdf.reader.all.editor.R
import com.pdf.reader.all.editor.databinding.LayoutBottomMoreBinding
import dagger.hilt.android.AndroidEntryPoint
import timber.log.Timber
import kotlin.getValue

@AndroidEntryPoint
class BottomMore : BaseBottomSheetDialog<LayoutBottomMoreBinding>() {
    override val layoutId: Int
        get() = R.layout.layout_bottom_more

    private val favouriteViewModel: FavoriteViewModel by viewModels()
    private val readerViewModel: ReaderViewModel by viewModels()

    private var fileInfo: FileInfo? = null
    private var isFavorites = false

    var clickBottomListener: ClickBottomListener? = null

    companion object {
        fun newInstance(fileInfo: FileInfo): BottomMore {
            val fragment = BottomMore()
            fragment.fileInfo = fileInfo
            return fragment
        }
    }

    override fun setupUI() {
        super.setupUI()
        isFavorites = fileInfo?.isFavorite ?: false
        binding.apply {
            isFavorite = isFavorites
            tvFileName.text = fileInfo?.name
            tvFilePath.text = fileInfo?.storagePath
        }
    }

    override fun setupListener() {
        super.setupListener()
        binding.apply {
            imgHeart.setOnClickListener {
                if (!isFavorites) {
                    favouriteViewModel.addFavourite(fileInfo?.toEntity())
                    isFavorites = true
                    isFavorite = isFavorites
                    fileInfo?.let {
                        clickBottomListener?.onFavoriteChanged(it, isFavorites)
                    }
                } else {
                    FavoriteDialog().apply {
                        listener = object : FavoriteDialog.OnClickListener {
                            override fun onClickYes() {
                                favouriteViewModel.removeFavourite(fileInfo?.toEntity())
                                isFavorites = false
                                isFavorite = isFavorites
                                fileInfo?.let {
                                    clickBottomListener?.onFavoriteChanged(it, isFavorites)
                                }
                            }
                        }
                    }.show(childFragmentManager)
                }
            }
            btnUnfavorite.setOnClickListener {
                FavoriteDialog().apply {
                    listener = object : FavoriteDialog.OnClickListener {
                        override fun onClickYes() {
                            favouriteViewModel.removeFavourite(fileInfo?.toEntity())
                            isFavorites = false
                            isFavorite = isFavorites
                            fileInfo?.let {
                                clickBottomListener?.onFavoriteChanged(it, isFavorites)
                            }
                            this@BottomMore.dismiss()
                        }
                    }
                }.show(childFragmentManager)
            }
            btnDelete.setOnClickListener {
                DeleteDialog.newInstance(fileInfo?.storagePath ?: "").apply {
                    setEvent(object : DeleteDialog.OnEventDeleteDialog {
                        override fun delete(path: String) {
                            favouriteViewModel.removeFavourite(fileInfo?.toEntity())
                            path.deleteFileIfExist()
                            fileInfo?.let {
                                clickBottomListener?.onClickDelete(it.id)
                            }
                            this@BottomMore.dismiss()
                        }
                    })
                }.show(childFragmentManager)
            }
            btnShare.setOnClickListener {
                clickBottomListener?.onShareFile(fileInfo?.storagePath ?: "")
            }
            btnRename.setOnSingleClickListener {
                FileNameBottomSheetDialog.newInstance(
                    getString(R.string.rename_file),
                    fileInfo?.name ?: "",
                    isRename = true
                ).apply {
                    setFileNameListener(listener = object :
                        FileNameBottomSheetDialog.FileNameListener {
                        override fun onSaved(fileName: String) {
                            fileInfo?.let { oldInfo ->
                                val newPath = oldInfo.storagePath.renameFile(fileName)
                                if (newPath != null) {
                                    val newFileInfo = oldInfo.copy(
                                        name = fileName,
                                        storagePath = newPath
                                    )
                                    readerViewModel.insertLog(newFileInfo, newFileInfo.lastOpen)
                                    if (oldInfo.isFavorite) {
                                        favouriteViewModel.addFavourite(newFileInfo.toEntity())
                                    }

                                    clickBottomListener?.onRename(newFileInfo, fileName)
                                    this@BottomMore.dismiss()
                                }
                            }
                        }

                        override fun onCancel() {

                        }
                    })
                }.show(parentFragmentManager, FileNameBottomSheetDialog::class.java.simpleName)
            }

        }
    }

    interface ClickBottomListener {
        fun onFavoriteChanged(fileInfo: FileInfo, isFavorite: Boolean)
        fun onClickDelete(id: Long)
        fun onShareFile(path: String)
        fun onRename(fileInfo: FileInfo, newName: String)
    }


}