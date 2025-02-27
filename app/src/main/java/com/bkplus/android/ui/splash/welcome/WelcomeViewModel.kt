package com.bkplus.android.ui.splash.welcome

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bkplus.android.common.BaseViewModel
import com.harrison.myapplication.R
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class WelcomeViewModel @Inject constructor() : BaseViewModel() {
    private val _categoriesLiveData = MutableLiveData<List<Category>>(listOf())
    val categoriesLiveData = _categoriesLiveData
    fun fetchCategories() {
        viewModelScope.launch {
            val categories = listOf(
                Category("Animal", R.drawable.galaxy),
                Category("Anime", R.drawable.galaxy),
                Category("Galaxy", R.drawable.galaxy),
                Category("Illustrator Art", R.drawable.galaxy),
                Category("Cartoon", R.drawable.galaxy),
                Category("Food", R.drawable.galaxy),
                Category("Festival", R.drawable.galaxy),
                Category("Movie", R.drawable.galaxy),
                Category("Car", R.drawable.galaxy),
                Category("Halloween", R.drawable.galaxy),
                Category("Love", R.drawable.galaxy),
                Category("Christmas", R.drawable.galaxy),
                Category("Neon", R.drawable.galaxy),
                Category("Hero", R.drawable.galaxy),
            )
            _categoriesLiveData.postValue(categories)
        }
    }
}
