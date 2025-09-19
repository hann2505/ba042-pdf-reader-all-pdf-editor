package com.bkplus.android.ui.main.home

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.Settings
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.viewModels
import com.bkplus.android.common.fragment.BaseFragment
import com.bkplus.android.ui.widget.PermissionDialog
import com.bkplus.base.BuildConfig
import com.bkplus.base.R
import com.bkplus.base.databinding.FragmentHomeNavBinding
import dagger.hilt.android.AndroidEntryPoint
import timber.log.Timber
import androidx.core.net.toUri
import androidx.core.view.isVisible
import com.ads.bkplus_ads.core.callforward.BkPlusAppOpenAdManager
import com.bkplus.android.common.BasePrefers

@AndroidEntryPoint
class HomeNavFragment : BaseFragment<FragmentHomeNavBinding, ReaderViewModel>() {

    override val layoutId: Int
        get() = R.layout.fragment_home_nav

    override val viewModel: ReaderViewModel by viewModels()
    private val permissionDialog by lazy { PermissionDialog() }
    private val action = {}

    private val storagePermissionResultLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (Environment.isExternalStorageManager()) {
                action.invoke()
            }
        } else {
            context?.let {
                if (ContextCompat.checkSelfPermission(it, Manifest.permission.READ_EXTERNAL_STORAGE)
                    == PackageManager.PERMISSION_GRANTED &&
                    ContextCompat.checkSelfPermission(
                        it,
                        Manifest.permission.WRITE_EXTERNAL_STORAGE
                    )
                    == PackageManager.PERMISSION_GRANTED
                ) {
                    action.invoke()
                }
            }
        }
    }

    private fun requestStoragePermission(actionAllow: () -> Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            if (Environment.isExternalStorageManager()) {
                actionAllow.invoke()
            } else {
                permissionDialog.setEvent(object : PermissionDialog.EventDialogConfirm {
                    override fun goToSet() {
                        try {
                            val intent =
                                Intent().setAction(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION)
                                    .setData(("package:" + BuildConfig.APPLICATION_ID).toUri())
                            storagePermissionResultLauncher.launch(intent)
                        } catch (ex: Exception) {
                            val intent =
                                Intent().setAction(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION)
                            storagePermissionResultLauncher.launch(intent)
                        }
                    }
                })
                permissionDialog.show(childFragmentManager)
            }
        } else {
            activity?.let {
                if (ContextCompat.checkSelfPermission(it, Manifest.permission.READ_EXTERNAL_STORAGE)
                    == PackageManager.PERMISSION_GRANTED &&
                    ContextCompat.checkSelfPermission(
                        it,
                        Manifest.permission.WRITE_EXTERNAL_STORAGE
                    )
                    == PackageManager.PERMISSION_GRANTED
                ) {
                    action.invoke()
                } else {

                    if (!shouldShowRequestPermissionRationale(Manifest.permission.READ_EXTERNAL_STORAGE)
                        && !BasePrefers.getPrefsInstance().isFirstRequestPermission
                        && ContextCompat.checkSelfPermission(
                            it,
                            Manifest.permission.READ_EXTERNAL_STORAGE
                        ) != PackageManager.PERMISSION_GRANTED
                    ) {
                        permissionDialog.setEvent(object : PermissionDialog.EventDialogConfirm {
                            override fun goToSet() {
                                try {
                                    val intent =
                                        Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION).apply {
                                            data = Uri.parse("package:${context?.packageName}")
                                        }
                                    context?.startActivity(intent)
                                } catch (ex: Exception) {
                                    val intent =
                                        Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION)
                                    context?.startActivity(intent)
                                }
                            }
                        })
                        permissionDialog.show(childFragmentManager)
                        return@let
                    }
                    BasePrefers.getPrefsInstance().isFirstRequestPermission = false
                    ActivityCompat.requestPermissions(
                        it,
                        arrayOf(
                            Manifest.permission.READ_EXTERNAL_STORAGE,
                            Manifest.permission.WRITE_EXTERNAL_STORAGE
                        ),
                        10
                    )
                }
            }
        }
    }

    override fun setupUI() {
        super.setupUI()
    }

    override fun setupData() {
        super.setupData()
        fetchData()
    }

    override fun setupListener() {
        super.setupListener()
        binding?.layoutNoFilePermission?.btnGoToSet?.setOnClickListener {
            BkPlusAppOpenAdManager.disableAdResume()
            requestStoragePermission {
                Timber.tag("HomeNavFragment").d("Permission granted")
            }
        }


    }
    private fun fetchData() {
        viewModel.fetchPDFFiles().observe(viewLifecycleOwner) {
//            binding?.imgEmpty?.isVisible = it.isEmpty()
//            binding?.rclItem?.isVisible = it.isNotEmpty()
//            adapter.setListDeFault(it)
//            adapter.updateItems(it)
            Timber.tag("HomeNavFragment").d("fetchData: ${it.size}" )
        }
    }
}