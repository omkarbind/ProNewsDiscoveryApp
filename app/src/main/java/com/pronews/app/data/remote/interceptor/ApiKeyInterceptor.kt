package com.pronews.app.data.remote.interceptor

import okhttp3.Interceptor
import okhttp3.Response
import timber.log.Timber

/**
 * OkHttp [Interceptor] that appends the News API key as a query parameter
 * to every outgoing request.
 *
 * The key is injected from [BuildConfig.NEWS_API_KEY] (stored in local.properties),
 * so it is NEVER hardcoded in source code.
 *
 * @param apiKey The API key read from BuildConfig at construction time.
 */
class ApiKeyInterceptor(private val apiKey: String) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        val originalUrl = originalRequest.url

        // Append apiKey query parameter
        val urlWithKey = originalUrl.newBuilder()
            .addQueryParameter(PARAM_API_KEY, apiKey)
            .build()

        val newRequest = originalRequest.newBuilder()
            .url(urlWithKey)
            .build()

        Timber.d("Request URL: $urlWithKey")
        return chain.proceed(newRequest)
    }

    companion object {
        private const val PARAM_API_KEY = "apiKey"
    }
}
