package com.undip.siapschedule.data.remote

import com.undip.siapschedule.data.local.TokenManager
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(
    private val tokenManager: TokenManager
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()

        // Skip auth for login/register endpoints
        val skipAuth = originalRequest.url.encodedPath.let { path ->
            path.contains("/auth/login") ||
            path.contains("/auth/register") ||
            path.contains("/health")
        }

        if (skipAuth) {
            return chain.proceed(originalRequest)
        }

        // Add token as Cookie (auth_token) to match Next.js API expectation
        val token = tokenManager.getToken()
        val newRequest = if (token != null) {
            originalRequest.newBuilder()
                .header("Cookie", "auth_token=$token")
                // Also keep Authorization header as backup
                .header("Authorization", "Bearer $token")
                .build()
        } else {
            originalRequest
        }

        return chain.proceed(newRequest)
    }
}
