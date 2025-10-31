package com.bkplus.android.ui.widget

import com.bkplus.android.common.dialog.BaseDialogFragment
import com.pdf.reader.all.editor.R
import com.pdf.reader.all.editor.databinding.DialogPermissionBinding

class PermissionDialog : BaseDialogFragment<DialogPermissionBinding>() {
    override val layoutId: Int
        get() = R.layout.dialog_permission
    private var event: EventDialogConfirm? = null

    fun setEvent(event: EventDialogConfirm) {
        this.event = event
    }

    override fun setupListener() {
        super.setupListener()
        dialog?.setCanceledOnTouchOutside(true)

        binding.apply {

            btnGoToSet.setOnClickListener {
                event?.goToSet()
                dismiss()
            }
            btnClose.setOnClickListener {
                dismiss()
            }
        }
    }

    interface EventDialogConfirm {
        fun goToSet()
    }

}