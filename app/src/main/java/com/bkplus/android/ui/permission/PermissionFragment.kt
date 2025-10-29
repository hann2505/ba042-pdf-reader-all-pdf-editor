package com.bkplus.android.ui.permission

import com.bkplus.android.common.fragment.BaseFragmentNotRequireVM
import com.bkplus.base.R
import com.bkplus.base.databinding.FragmentPermissionsBinding

class PermissionFragment : BaseFragmentNotRequireVM<FragmentPermissionsBinding>() {
    override val layoutId: Int
        get() = R.layout.fragment_permissions

    private val listPermissions = arrayListOf<Permission>()
    private lateinit var adapter: PermissionAdapter
}