package com.bkplus.android.common.fragment

import androidx.core.os.bundleOf
import androidx.databinding.ViewDataBinding
import androidx.navigation.fragment.findNavController
import com.bkplus.android.common.BaseViewModel
import com.bkplus.android.data.local.favorite_database.FileInfo
import com.bkplus.android.ui.widget.bottomdialog.BottomEnterPassword
import com.bkplus.android.ultis.Constants
import com.bkplus.android.ultis.isPdfPasswordValid
import com.pdf.reader.all.editor.R
import java.io.File

abstract class BaseFragment<DB : ViewDataBinding, VM : BaseViewModel> :
    BaseFragmentNotRequireVM<DB>() {

    protected abstract val viewModel: VM

    override fun setupData() {
        super.setupData()
        viewModel.isLoading.observe(viewLifecycleOwner){
            showHideLoading(it)
        }
    }
    fun showBottomSheetPassword(file : FileInfo) {
        val popupBottomSheet = BottomEnterPassword()
        popupBottomSheet.clickBottomListener = object : BottomEnterPassword.ClickBottomListener{
            override fun onClickOk(password: String) {
                popupBottomSheet.dismiss()
                val isCheckPassword = isPdfPasswordValid(requireContext(),
                    File(file.storagePath), password)
                if(isCheckPassword){
                    toast(getString(R.string.password_is_correct))
                    findNavController().navigate(
                        R.id.readerViewPdfFragment,
                        bundleOf(
                            Constants.PASSWORD to password,
                            Constants.FILE_INFO to file
                        )
                    )
                }else{
                    toast(getString(R.string.password_incorrect))
//                    hideKeyboard()
//                    popupBottomSheet.dismiss()
                }
            }
        }
        popupBottomSheet.show(parentFragmentManager)
    }


}