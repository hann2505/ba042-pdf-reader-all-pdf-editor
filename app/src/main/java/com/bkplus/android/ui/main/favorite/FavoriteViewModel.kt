package com.bkplus.android.ui.main.favorite

import android.content.Context
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.bkplus.android.common.BaseViewModel
import com.bkplus.android.data.local.dao.DbDao
import com.bkplus.android.data.local.favorite_database.FavoriteFile
import com.bkplus.android.ultis.deleteFileFromExternalStorage
import com.bkplus.android.ultis.getOfficeFileUriFromDocuments
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

@HiltViewModel
class FavoriteViewModel @Inject constructor(
    private val dbDao: DbDao
) : BaseViewModel() {

    private val _favoriteFiles = MutableLiveData<List<FavoriteFile>>()
    val favoriteFiles: LiveData<List<FavoriteFile>> = _favoriteFiles
    private val listSelectedFilePaths = arrayListOf<String>()
    private val listSelectedFileName = arrayListOf<String>()

    fun addSelectedFilePath(path: String) {
        if (!listSelectedFilePaths.contains(path)) {
            listSelectedFilePaths.add(path)
            Timber.tag("---TAG").d("addSelectedFilePath: $path")
        }
    }

    fun removeSelectedFilePath(path: String) {
        if (listSelectedFilePaths.contains(path)) {
            listSelectedFilePaths.remove(path)
            Timber.tag("---TAG").d("removeSelectedFilePath: $path")
        }
    }

    fun clearSelectedLists() {
        listSelectedFilePaths.clear()
        listSelectedFileName.clear()
    }

    fun addSelectedFileName(name: String) {
        if (!listSelectedFileName.contains(name)) {
            listSelectedFileName.add(name)
            Timber.tag("---TAG").d("addSelectedFileName: $name")
        }
    }

    fun removeSelectedFileName(name: String) {
        if (listSelectedFileName.contains(name)) {
            listSelectedFileName.remove(name)
            Timber.tag("---TAG").d("removeSelectedFileName: $name")
        }
    }

    fun getAllFavoriteFiles() {
        viewModelScope.launch(Dispatchers.IO) {
            dbDao.getAllFavourite().collectLatest {
                _favoriteFiles.postValue(it)
                Timber.tag("---TAG").d("getAllFavoriteFiles: $it")
            }
        }
    }

    fun isFavourite(path: String?): Boolean {
        if (path == null) return false
        return dbDao.getFavourite(path) != null
    }

    fun addFavourite(FavoriteFile: FavoriteFile?) {
        if (FavoriteFile == null) return
        viewModelScope.launch(Dispatchers.IO) {
            dbDao.insertFavourite(FavoriteFile)
            Timber.tag("---TAG").d("addFavourite: $FavoriteFile")
        }
    }

    fun removeFavourites() {
        viewModelScope.launch(Dispatchers.IO) {
            dbDao.deleteByPath(listSelectedFilePaths)
            Timber.tag("---TAG").d("deleteFavourite: paths - $listSelectedFilePaths")
        }.invokeOnCompletion {
            clearSelectedLists()
        }
    }

    fun removeFavourite(FavoriteFile: FavoriteFile?) {
        if (FavoriteFile == null) return
        viewModelScope.launch(Dispatchers.IO) {
            dbDao.deleteFavourite(FavoriteFile.filePath)
            Timber.tag("---TAG").d("deleteFavourite: $FavoriteFile")
        }
    }

    fun deleteFile(context: Context?) {
        val ctx = context ?: return
        viewModelScope.launch(Dispatchers.IO) {
            listSelectedFileName.forEach { filename ->
                val uri = getOfficeFileUriFromDocuments(ctx, filename)
                uri?.let { deleteFileFromExternalStorage(ctx, it) }
            }
        }
    }
}