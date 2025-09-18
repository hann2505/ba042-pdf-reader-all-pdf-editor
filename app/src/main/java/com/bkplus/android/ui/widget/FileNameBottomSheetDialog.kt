package com.bkplus.android.ui.widget

import android.text.Editable
import android.text.TextWatcher
import com.bkplus.android.common.dialog.BaseBottomSheetDialog
import com.bkplus.android.ultis.gone
import com.bkplus.android.ultis.visible
import com.bkplus.base.R
import com.bkplus.base.databinding.DialogFileNameBinding

class FileNameBottomSheetDialog : BaseBottomSheetDialog<DialogFileNameBinding>(), TextWatcher {
    override val layoutId: Int
        get() = R.layout.dialog_file_name

    override fun setupUI() {
        super.setupUI()
        binding.edtName.addTextChangedListener(this)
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
                btnCancel.visible()

            } else {
                btnSave.apply {
                    isEnabled = false
                    alpha = 0.5f
                }
                btnCancel.gone()
            }
        }    }

    override fun afterTextChanged(s: Editable?) = Unit


}