
package com.example.quizmaster.data.remote

import android.content.Context

object ApiHelper {

    fun getApiService(context: Context): ApiService {
        return RetrofitClient
            .create(context)
            .create(ApiService::class.java)
    }
}
