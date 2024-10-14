package com.bkplus.android.ui.permission

import com.bkplus.android.common.fragment.BaseFragmentNotRequireVM
import com.harison.core.app.ui.main.ui.permission.Permission
import com.harison.core.app.ui.main.ui.permission.PermissionAdapter
import com.harrison.myapplication.R
import com.harrison.myapplication.databinding.FragmentPermissionsBinding

class PermissionFragment : BaseFragmentNotRequireVM<FragmentPermissionsBinding>() {
    override val layoutId: Int
        get() = R.layout.fragment_permissions

    private val listPermissions = arrayListOf<Permission>()
    private lateinit var adapter: PermissionAdapter
}