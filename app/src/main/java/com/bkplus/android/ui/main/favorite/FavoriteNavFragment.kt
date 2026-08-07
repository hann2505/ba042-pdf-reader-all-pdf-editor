package com.bkplus.android.ui.main.favorite


import android.util.Log
import android.view.View
import androidx.core.content.FileProvider
import androidx.core.os.bundleOf
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.admob.bkp.library.adresume.AdmobAdResumeManager
import com.bkplus.android.common.fragment.BaseFragment
import com.bkplus.android.data.local.favorite_database.FileInfo
import com.bkplus.android.ui.main.home.HomeFragment
import com.bkplus.android.ui.main.home.ReaderAdapter
import com.bkplus.android.ui.main.home.ReaderViewModel
import com.bkplus.android.ui.widget.bottomdialog.BottomMore
import com.bkplus.android.ui.widget.dialog.FavoriteDialog
import com.bkplus.android.ultis.Constants
import com.bkplus.android.ultis.checkPermission
import com.bkplus.android.ultis.gone
import com.bkplus.android.ultis.shareFile
import com.bkplus.android.ultis.visible
import com.pdf.reader.all.editor.R
import com.pdf.reader.all.editor.databinding.FragmentFavoriteNavBinding
import dagger.hilt.android.AndroidEntryPoint
import java.io.File

@AndroidEntryPoint
class FavoriteNavFragment : BaseFragment<FragmentFavoriteNavBinding, FavoriteViewModel>() {
    override val layoutId: Int
        get() = R.layout.fragment_favorite_nav

    override val viewModel: FavoriteViewModel by viewModels()
    private val readerViewModel: ReaderViewModel by viewModels()
    private val adapter by lazy { ReaderAdapter() }
    override fun onResume() {
        super.onResume()
        (binding?.rcvItem?.layoutManager as? LinearLayoutManager)?.scrollToPositionWithOffset(0, 0)
//        fetchData()
    }

    override fun setupUI() {
        super.setupUI()
    }


    override fun setupData() {
        super.setupData()
        binding?.apply {
            adapter.setonClickListener(object : ReaderAdapter.EventClickReader {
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

                            override fun onClickDelete(id : Long) {
                                adapter.deleteItem(id)
                                readerViewModel.removeLog(item)
                                viewModel.removeFavourite(item.toEntity())
                            }

                            override fun onShareFile(path: String) {
                                context?.let { ctx ->
                                    val file = File(path)
                                    val uri = FileProvider.getUriForFile(ctx, "${ctx.packageName}.fileprovider", file)
                                    shareFile(ctx, uri)
                                }
                            }

                            override fun onRename(fileInfo: FileInfo, newName: String) {
                                fetchData()
                            }
                        }
                    }.show(childFragmentManager)
                }

                override fun onClickFavorite(fileInfo: FileInfo, isFavorite: Boolean) {
                    if (isFavorite) {
                        viewModel.addFavourite(fileInfo.toEntity())
                    } else {
                        FavoriteDialog().apply {
                            listener = object : FavoriteDialog.OnClickListener{
                                override fun onClickYes() {
                                    viewModel.removeFavourite(fileInfo.toEntity())
                                    adapter.updateFavorite(fileInfo, false)
                                }
                            }
                        }.show(childFragmentManager)
                    }
                }
            })
            rcvItem.adapter = adapter
        }
        fetchData()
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

    private fun fetchData() {
        if (!checkPermission(requireContext())) {
            binding?.layoutNoFilePermission?.root?.visible()
            binding?.layoutNoFiles?.root?.gone()
            return
        }
        viewModel.getAllFavoriteFiles()
        viewModel.favoriteFiles.observe(viewLifecycleOwner) { list ->
            if (list.isNullOrEmpty()) {
                binding?.layoutNoFiles?.root?.visible()
                binding?.layoutNoFiles?.tvDescrip?.text = getString(R.string.no_file_yet)
                binding?.layoutNoFiles?.imgNoFile?.setImageResource(R.drawable.ic_emty_favorite)
                binding?.layoutNoFilePermission?.root?.gone()
                binding?.rcvItem?.gone()
            } else {
                binding?.layoutNoFiles?.root?.gone()
                binding?.layoutNoFilePermission?.root?.gone()
                binding?.rcvItem?.visible()
                Log.d("-----Fav", "fetchData: favorite list size=${list.size}")
                val favoriteList = list.map { it.toModel() }.toMutableList()
                adapter.submitList(favoriteList)
            }
        }
    }

}