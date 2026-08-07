package com.bkplus.android.ui.main.recent

import android.util.Log
import android.view.View
import androidx.core.content.FileProvider
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.flowWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.admob.bkp.library.adresume.AdmobAdResumeManager
import com.bkplus.android.common.fragment.BaseFragment
import com.bkplus.android.data.local.favorite_database.FileInfo
import com.bkplus.android.ui.main.favorite.FavoriteViewModel
import com.bkplus.android.ui.main.home.HomeFragment
import com.bkplus.android.ui.main.home.ReaderAdapter

import com.bkplus.android.ui.main.home.ReaderViewModel
import com.bkplus.android.ui.widget.bottomdialog.BottomMore
import com.bkplus.android.ui.widget.dialog.FavoriteDialog
import com.bkplus.android.ultis.Constants
import com.bkplus.android.ultis.checkPermission
import com.bkplus.android.ultis.getSamplePdfFile
import com.bkplus.android.ultis.gone
import com.bkplus.android.ultis.shareFile
import com.bkplus.android.ultis.toSampleFileInfo
import com.bkplus.android.ultis.visible
import com.pdf.reader.all.editor.R
import com.pdf.reader.all.editor.databinding.FragmentRecentNavBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import java.io.File

@AndroidEntryPoint
class RecentNavFragment : BaseFragment<FragmentRecentNavBinding, ReaderViewModel>() {
    override val layoutId: Int
        get() = R.layout.fragment_recent_nav

    override val viewModel: ReaderViewModel by viewModels()
    private val adapter by lazy { RecentAdapter() }
    private val favouriteViewModel: FavoriteViewModel by viewModels()
    private var isFirstFetch: Boolean = true
    private var observersRegistered = false
    private var fileList: List<FileInfo> = emptyList()
    private var favoriteIdSet: Set<Long> = emptySet()

    override fun setupUI() {
        super.setupUI()
    }

    override fun setupListener() {
        super.setupListener()
        binding?.layoutNoFilePermission?.btnGoToSet?.setOnClickListener {
            AdmobAdResumeManager.getInstance().disableForNextResume()
            (parentFragment as? HomeFragment)?.requestStoragePermission {
                fetchData()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        (binding?.rcvItem?.layoutManager as? LinearLayoutManager)?.scrollToPositionWithOffset(0, 0)
        fetchData()
    }

    override fun setupData() {
        super.setupData()
        binding?.apply {
            adapter.setOnClickListener(object : RecentAdapter.EventClickFileItem {
                override fun onClickItem(fileInfo: FileInfo) {
                    if (!fileInfo.isEncrypted) {
                        findNavController().navigate(
                            R.id.readerViewPdfFragment,
                            bundleOf(
                                Constants.PASSWORD to "",
                                Constants.FILE_INFO to fileInfo
                            )
                        )
                    } else {
                        showBottomSheetPassword(fileInfo)
                    }
                }

                override fun onClickMore(view: View, item: FileInfo) {
                    BottomMore.newInstance(item).apply {
                        clickBottomListener = object : BottomMore.ClickBottomListener {
                            override fun onFavoriteChanged(
                                fileInfo: FileInfo,
                                isFavorite: Boolean
                            ) {
                                adapter.updateFavorite(fileInfo, isFavorite)
                            }

                            override fun onClickDelete(id: Long) {
                                adapter.deleteItem(id)
                                viewModel.removeLog(item)
                                favouriteViewModel.removeFavourite(item.toEntity())
                            }

                            override fun onShareFile(path: String) {
                                context?.let { ctx ->
                                    val file = File(path)
                                    val uri = FileProvider.getUriForFile(
                                        ctx,
                                        "${ctx.packageName}.fileprovider",
                                        file
                                    )
                                    shareFile(ctx, uri)
                                }
                            }

                            override fun onRename(fileInfo: FileInfo, newName: String) {
//                                adapter.updateName(fileInfo, newName)
                                fetchData()
                            }
                        }
                    }.show(childFragmentManager)
                }

                override fun onClickFavorite(fileInfo: FileInfo, isFavorite: Boolean) {
                    if (isFavorite) {
                        favouriteViewModel.addFavourite(fileInfo.toEntity())
                    } else {
                        FavoriteDialog().apply {
                            listener = object : FavoriteDialog.OnClickListener {
                                override fun onClickYes() {
                                    favouriteViewModel.removeFavourite(fileInfo.toEntity())
                                    adapter.updateFavorite(fileInfo, false)
                                }
                            }
                        }.show(childFragmentManager)
                    }
                }
            })
            rcvItem.adapter = adapter
        }
    }

    private fun observeData() {
        viewModel.listFileInfo
            .flowWithLifecycle(lifecycle, Lifecycle.State.STARTED)
            .onEach { list ->
                Log.d("---SamplePDF", "$list")
                val groupedList = viewModel.groupFilesByDate(requireContext(), list)

                if (groupedList.isEmpty()) {
                    binding?.layoutNoFiles?.root?.visible()
                    binding?.layoutNoFiles?.tvDescrip?.text = getString(R.string.no_recent_files)
                    binding?.layoutNoFilePermission?.root?.gone()
                    binding?.rcvItem?.gone()
                    Log.d("---SamplePDF", "RecentView Gone")
                } else {
                    binding?.layoutNoFiles?.root?.gone()
                    binding?.layoutNoFilePermission?.root?.gone()
                    binding?.rcvItem?.visible()
                    Log.d("---SamplePDF", "$list")
                    adapter.submitList(groupedList)
                    Log.d("---SamplePDF", "Recent Nav has any encrypted: ${list.any { it.isEncrypted }}")
                    Log.d("---SamplePDF", "RecentView Visible ${adapter.itemCount} and groupList: ${groupedList}")
                }
            }
            .launchIn(lifecycleScope)
    }


    private fun fetchData() {
        if (!checkPermission(requireContext())) {
            binding?.layoutNoFilePermission?.root?.visible()
            binding?.layoutNoFiles?.root?.gone()
            return
        }
        viewModel.fetchPDFFiles(
            context,
            favouriteViewModel.isFavourite(Constants.SAMPLE_PDF_ID),
            isFirstFetch
        )
        observeData()
        isFirstFetch = false
    }
}