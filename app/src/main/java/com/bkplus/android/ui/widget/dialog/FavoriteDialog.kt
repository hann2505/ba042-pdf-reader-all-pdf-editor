package com.bkplus.android.ui.widget.dialog

import com.bkplus.android.common.dialog.BaseDialogFragment
import com.pdf.reader.all.editor.R
import com.pdf.reader.all.editor.databinding.LayoutDialogFavoriteBinding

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