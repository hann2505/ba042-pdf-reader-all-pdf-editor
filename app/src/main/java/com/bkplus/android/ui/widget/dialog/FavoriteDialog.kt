package com.bkplus.android.ui.widget.dialog

import com.bkplus.android.common.dialog.BaseDialogFragment
import com.bkplus.base.R
import com.bkplus.base.databinding.LayoutDialogFavoriteBinding

class FavoriteDialog : BaseDialogFragment<LayoutDialogFavoriteBinding>() {
    override val layoutId: Int
        get() = R.layout.layout_dialog_favorite
    var listener: OnClickListener? = null
    override fun setupUI() {
        super.setupUI()
        isCancelable = false
    }

    override fun setupListener() {
        super.setupListener()
        binding.apply {
            btnOK.setOnClickListener {
                listener?.onClickYes()
                dismiss()
            }
            btnCancel.setOnClickListener {
                dismiss()
            }
        }
    }

    interface OnClickListener {
        fun onClickYes()
    }
}