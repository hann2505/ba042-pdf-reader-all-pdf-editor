package com.bkplus.android.ui.widget.dialog

import android.content.DialogInterface
import android.text.Editable
import android.text.TextWatcher
import android.view.inputmethod.InputMethodManager
import com.bkplus.android.common.dialog.BaseBottomSheetDialog
import com.bkplus.android.ultis.gone
import com.bkplus.android.ultis.invisible
import com.bkplus.android.ultis.setOnSingleClickListener
import com.bkplus.android.ultis.visible
import com.bkplus.base.R
import com.bkplus.base.databinding.DialogFileNameBinding

class FileNameBottomSheetDialog : BaseBottomSheetDialog<DialogFileNameBinding>(), TextWatcher {
    override val layoutId: Int
        get() = R.layout.dialog_file_name
    private var title: String = ""
    private var currentName: String = ""
    companion object {
        fun newInstance(title: String, currentName: String): FileNameBottomSheetDialog {
            val fragment = FileNameBottomSheetDialog()
            fragment.title = title
            fragment.currentName = currentName
            return fragment
        }
    }

    private var listener: FileNameListener? = null

    override fun setupUI() {
        super.setupUI()
        binding.edtName.addTextChangedListener(this)
        binding.tvTitle.text = title
        binding.edtName.setText(currentName)
    }

    override fun setupListener() {
        super.setupListener()
        binding.apply {
            btnSave.setOnClickListener {
                listener?.onSaved(edtName.text.toString())
                dismiss()
            }
            btnCancel.setOnClickListener {
                listener?.onCancel()
                dismiss()
            }
            btnClearText.setOnClickListener {
                edtName.text.clear()
            }
        }
    }

    override fun beforeTextChanged(
        s: CharSequence?,
        start: Int,
        count: Int,
        after: Int
    ) = Unit

    override fun onTextChanged(
        s: CharSequence?,
        start: Int,
        before: Int,
        count: Int
    ) {
        binding.apply {
            if (s.toString().isNotEmpty()) {
                btnSave.apply {
                    isEnabled = true
                    alpha = 1f
                }
                btnClearText.visible()

            } else {
                btnSave.apply {
                    isEnabled = false
                    alpha = 0.5f
                }
                btnClearText.invisible()
            }
        }    }

    override fun afterTextChanged(s: Editable?) = Unit

    fun setFileNameListener(listener: FileNameListener) {
        this.listener = listener
    }

    interface FileNameListener {
        fun onSaved(fileName: String)
        fun onCancel()

    }

    override fun onDismiss(dialog: DialogInterface) {
        super.onDismiss(dialog)
    }

}