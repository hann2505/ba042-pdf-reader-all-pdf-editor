package com.bkplus.android.ultis

import android.content.Context

class GlobalData {
    private var mContext: Context? = null

    companion object {
        private var mInstance: GlobalData? = null
        fun getInstance(): GlobalData? {
            if (mInstance == null) {
                mInstance = GlobalData()
            }
            return mInstance
        }
    }

    fun init(context: Context) {
        mInstance?.mContext = context
    }

    fun getContext(): Context? {
        return mContext
    }
}
