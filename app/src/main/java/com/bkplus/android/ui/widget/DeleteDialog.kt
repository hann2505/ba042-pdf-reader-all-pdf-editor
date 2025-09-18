package com.bkplus.android.ui.widget

import com.bkplus.android.common.dialog.BaseDialogFragment
import com.bkplus.base.R
import com.bkplus.base.databinding.DialogDeleteBinding

class DeleteDialog : BaseDialogFragment<DialogDeleteBinding>() {
    override val layoutId: Int
        get() = R.layout.dialog_delete
    private var event: OnEventDeleteDialog? = null

    fun setEvent(event: OnEventDeleteDialog) {
        this.event = event
    }

    override fun setupUI() {
        super.setupUI()
    }

    override fun setupListener() {
        super.setupListener()
        dialog?.setCanceledOnTouchOutside(true)

        binding.apply {
            btnCancel.setOnClickListener {
                dismiss()
            }
            btnDelete.setOnClickListener {
                event?.delete()
                dismiss()
            }
        }
    }

    interface OnEventDeleteDialog {
        fun delete()
    }
}