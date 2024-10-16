package com.bkplus.android.ui.main.home

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.bkplus.android.api.ApiService
import com.bkplus.android.common.BaseViewModel
import com.bkplus.android.ultis.getDownloadDir
import dagger.hilt.android.lifecycle.HiltViewModel
import java.io.File
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val apiService: ApiService,
) : BaseViewModel() {

}
