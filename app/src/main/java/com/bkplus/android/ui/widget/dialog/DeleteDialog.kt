package com.bkplus.android.ui.widget.dialog

import com.bkplus.android.common.dialog.BaseDialogFragment
import com.pdf.reader.all.editor.R
import com.pdf.reader.all.editor.databinding.DialogDeleteBinding

class DeleteDialog : BaseDialogFragment<DialogDeleteBinding>() {
    override val layoutId: Int
        get() = R.layout.dialog_delete
    private var event: OnEventDeleteDialog? = null

    fun setEvent(event: OnEventDeleteDialog) {
        this.event = event
    }
    private var path: String = ""
    companion object{
        fun newInstance(path: String): DeleteDialog {
            val fragment = DeleteDialog()
            fragment.path = path
            return fragment
        }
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
            btnOK.setOnClickListener {
                event?.delete(path)
                dismiss()
            }
        }
    }

    interface OnEventDeleteDialog {
        fun delete(path: String)
    }
}