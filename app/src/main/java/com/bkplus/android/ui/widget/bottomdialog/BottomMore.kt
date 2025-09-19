package com.bkplus.android.ui.widget.bottomdialog

import androidx.fragment.app.viewModels
import com.bkplus.android.common.dialog.BaseBottomSheetDialog
import com.bkplus.android.data.local.favorite_database.FileInfo
import com.bkplus.android.ui.main.favorite.FavoriteViewModel
import com.bkplus.base.R
import com.bkplus.base.databinding.LayoutBottomMoreBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlin.getValue

@AndroidEntryPoint
class BottomMore: BaseBottomSheetDialog<LayoutBottomMoreBinding>() {
    override val layoutId: Int
        get() = R.layout.layout_bottom_more

    private val favouriteViewModel: FavoriteViewModel by viewModels()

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
        binding.apply {
            isFavorite = fileInfo?.isFavorite ?: false
            tvFileName.text = fileInfo?.name
            tvFilePath.text = fileInfo?.storagePath
        }
    }

    override fun setupListener() {
        super.setupListener()
        binding.apply {
            imgHeart.setOnClickListener {
                isFavorites = !isFavorites
                isFavorite = isFavorites
                if (isFavorites) {
                    favouriteViewModel.addFavourite(fileInfo?.toEntity())
                } else {
                    favouriteViewModel.removeFavourite(fileInfo?.toEntity())
                }
                fileInfo?.let {
                    clickBottomListener?.onFavoriteChanged(it, isFavorites)
                }
            }
        }
    }
    interface ClickBottomListener {
        fun onFavoriteChanged(fileInfo: FileInfo, isFavorite: Boolean)
    }


}