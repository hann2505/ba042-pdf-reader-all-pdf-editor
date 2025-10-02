package com.bkplus.android.ui.permission

import com.bkplus.android.common.fragment.BaseFragmentNotRequireVM
import com.harison.core.app.ui.main.ui.permission.Permission
import com.pdf.reader.all.editor.R
import com.pdf.reader.all.editor.databinding.FragmentPermissionsBinding

class PermissionFragment : BaseFragmentNotRequireVM<FragmentPermissionsBinding>() {
    override val layoutId: Int
        get() = R.layout.fragment_permissions

    private val listPermissions = arrayListOf<Permission>()
    private lateinit var adapter: PermissionAdapter
}