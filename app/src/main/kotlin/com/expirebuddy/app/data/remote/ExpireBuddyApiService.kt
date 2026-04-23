package com.expirebuddy.app.data.remote

import okhttp3.ResponseBody
import retrofit2.http.GET

/**
 * Placeholder for future REST integrations (drug info, sync, etc.).
 * Retrofit requires at least one endpoint; this is not called by the app yet.
 */
interface ExpireBuddyApiService {
    @GET("/")
    suspend fun ping(): ResponseBody
}
