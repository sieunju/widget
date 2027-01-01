package com.hmju.visual.ui.select.repository

import android.content.Context
import com.hmju.visual.R
import com.hmju.visual.ui.select.apis.GithubApiService
import com.hmju.visual.ui.select.dto.CardDTO
import com.hmju.visual.ui.select.dto.GithubContentsDTO
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import hmju.http.tracking_interceptor.TrackingHttpInterceptor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import okhttp3.Cache
import okhttp3.HttpUrl
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Converter
import retrofit2.Retrofit
import retrofit2.create
import timber.log.Timber
import java.io.File
import java.io.IOException
import java.net.HttpURLConnection
import java.net.SocketTimeoutException
import java.security.cert.X509Certificate
import javax.net.ssl.SSLContext
import javax.net.ssl.TrustManager
import javax.net.ssl.X509TrustManager

/**
 * Description : Github REST API
 *
 * Created by juhongmin on 2025. 10. 4.
 */
internal class GithubRepository(
    private val context: Context
) {
    // 카드마다 목록을 다시 조회하므로, 없는 브랜치는 한 번만 확인한다 (비인증 API 호출 제한)
    @Volatile
    private var branch = context.getString(R.string.git_branch)

    private val baseUrl = HttpUrl.Builder()
        .host("api.github.com")
        .scheme("https")
        .addPathSegments("repos/sieunju/widget/contents/")
        .build()
    private val cache = Cache(
        directory = File(context.cacheDir, "example_cache"),
        maxSize = 50L * 1024 * 1024 // 50MB
    )
    private val httpClient = OkHttpClient.Builder()
        .addInterceptor(HttpLoggingInterceptor {
            Timber.tag("HTTP_LOG").d(it)
        }.setLevel(HttpLoggingInterceptor.Level.BODY))
        .addInterceptor(TrackingHttpInterceptor())
        .cache(cache)
        .applyDebugSsl()
        .build()

    // 구형 기기(API 24↓)에서 CA 스토어가 오래돼 GitHub 인증서 체인 검증 실패하는 경우를 대비
    // Debug 빌드에서만 적용, Release 빌드는 기본 TrustManager 유지
    private fun OkHttpClient.Builder.applyDebugSsl(): OkHttpClient.Builder {
        if (!com.hmju.visual.BuildConfig.DEBUG) return this
        val trustAll = object : X509TrustManager {
            override fun checkClientTrusted(chain: Array<X509Certificate>, authType: String) = Unit
            override fun checkServerTrusted(chain: Array<X509Certificate>, authType: String) = Unit
            override fun getAcceptedIssuers(): Array<X509Certificate> = emptyArray()
        }
        val sslContext = SSLContext.getInstance("TLS").apply {
            init(null, arrayOf<TrustManager>(trustAll), java.security.SecureRandom())
        }
        return sslSocketFactory(sslContext.socketFactory, trustAll)
            .hostnameVerifier { _, _ -> true }
    }

    private val json: Json = Json {
        isLenient = true // Json 큰따옴표 느슨하게 체크.
        ignoreUnknownKeys = true // Field 값이 없는 경우 무시
        coerceInputValues = true // "null" 이 들어간경우 default Argument 값으로 대체
    }

    @ExperimentalSerializationApi
    private val jsonConverter: Converter.Factory by lazy {
        json.asConverterFactory("application/json".toMediaType())
    }

    @OptIn(ExperimentalSerializationApi::class)
    private val apiService: GithubApiService by lazy {
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .addConverterFactory(jsonConverter)
            .client(httpClient)
            .build()
            .create()
    }

    private suspend fun <T> customTimeout(
        timeoutMillis: Long = 10 * 1000,
        block: suspend () -> T
    ): T {
        return withTimeoutOrNull(timeoutMillis) {
            withContext(Dispatchers.IO) { block() }
        } ?: throw SocketTimeoutException("Request timeout after ${timeoutMillis}ms")
    }

    suspend fun fetchAssets(): List<GithubContentsDTO> {
        return customTimeout {
            var res = apiService.fetchAssets(branch)
            // 아직 푸시하지 않은 브랜치에서 빌드하면 원격에 없어 404 가 온다
            if (res.code() == HttpURLConnection.HTTP_NOT_FOUND) {
                branch = DEFAULT_BRANCH
                res = apiService.fetchAssets(branch)
            }
            return@customTimeout res.body()
                ?: throw IOException("GitHub 목록 조회 실패: HTTP ${res.code()}")
        }
    }

    @OptIn(ExperimentalSerializationApi::class)
    suspend fun downloadSelectionJson(url: String): List<CardDTO> {
        return customTimeout {
            val jsonString = apiService.downloadFile(url).body()!!.string()
            val data = json.decodeFromString<List<CardDTO>>(jsonString)
            return@customTimeout data
        }
    }

    suspend fun downloadFile(url: String): ByteArray {
        return customTimeout {
            return@customTimeout apiService.downloadFile(url).body()!!.bytes()
        }
    }

    private companion object {
        const val DEFAULT_BRANCH = "develop"
    }
}