package com.bkplus.android.ui.widget.bottomdialog

import android.annotation.SuppressLint
import android.text.Editable
import android.text.InputType
import android.text.TextWatcher
import android.view.MotionEvent

import com.bkplus.android.common.dialog.BaseBottomSheetDialog
import com.bkplus.android.ultis.setOnSingleClickListener
import com.pdf.reader.all.editor.R
import com.pdf.reader.all.editor.databinding.LayoutBottomEnterPasswordBinding


class BottomEnterPassword : BaseBottomSheetDialog<LayoutBottomEnterPasswordBinding>() {

    var clickBottomListener: ClickBottomListener? = null
    override val layoutId: Int
        get() = R.layout.layout_bottom_enter_password

    private var isPasswordVisible = false

    override fun setupUI() {
        super.setupUI()
        binding.apply {
            isValidValue = false
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun setupListener() {
        super.setupListener()
        binding.apply {
            tvCancel.setOnSingleClickListener {
                dismiss()
            }
            tvOk.setOnSingleClickListener {
                clickBottomListener?.onClickOk(edtSearch.text.toString())
            }
            edtSearch.apply {
                setOnTouchListener { v, event ->
                    if (event.action == MotionEvent.ACTION_UP) {
                        val drawableEnd = 2
                        val drawable = compoundDrawables[drawableEnd] ?: return@setOnTouchListener false
                        val touchX = event.x

                        val clickAreaStart = width - paddingEnd - drawable.bounds.width()
                        if (touchX >= clickAreaStart) {
                            isPasswordVisible = !isPasswordVisible

                            if (isPasswordVisible) {
                                inputType = InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                                setCompoundDrawablesWithIntrinsicBounds(
                                    0, 0,
                                    R.drawable.ic_eye, 0
                                )
                            } else {
                                inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
                                setCompoundDrawablesWithIntrinsicBounds(
                                    0, 0,
                                    R.drawable.ic_eye_not, 0
                                )
                            }

                            setSelection(text?.length ?: 0)
                            return@setOnTouchListener true
                        }
                    }
                    false
                }
                addTextChangedListener(object : TextWatcher {
                    override fun beforeTextChanged(
                        s: CharSequence?, start: Int, count: Int, after: Int
                    ) {
                    }

                    override fun onTextChanged(
                        s: CharSequence?, start: Int, before: Int, count: Int
                    ) {
                        binding.isValidValue = !s.isNullOrEmpty()
                    }

                    override fun afterTextChanged(s: Editable?) {
                    }
                })
            }
        }
    }

    interface ClickBottomListener {
        fun onClickOk(password: String)
    }
}