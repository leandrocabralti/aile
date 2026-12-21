package com.aile.data.remote

import com.aile.BuildConfig
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.logging.HttpLoggingInterceptor
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

class RetrofitClientTest {

    private lateinit var mockWebServer: MockWebServer

    @Before
    fun setUp() {
        mockWebServer = MockWebServer()
        mockWebServer.start()
    }

    @After
    fun tearDown() {
        mockWebServer.shutdown()
    }

    @Test
    fun networkConfig_usesExpectedDefaults() {
        val config = NetworkConfig()

        assertEquals(BuildConfig.API_BASE_URL, config.baseUrl)
        assertEquals(NetworkConfig.DEFAULT_TIMEOUT_SECONDS, config.connectTimeoutSeconds)
        assertEquals(NetworkConfig.DEFAULT_TIMEOUT_SECONDS, config.readTimeoutSeconds)
        assertEquals(NetworkConfig.DEFAULT_TIMEOUT_SECONDS, config.writeTimeoutSeconds)
        assertEquals(BuildConfig.DEBUG, config.enableLogging)
    }

    @Test(expected = IllegalArgumentException::class)
    fun networkConfig_rejectsBlankBaseUrl() {
        NetworkConfig(baseUrl = "   ")
    }

    @Test(expected = IllegalArgumentException::class)
    fun networkConfig_rejectsNonPositiveConnectTimeout() {
        NetworkConfig(connectTimeoutSeconds = 0L)
    }

    @Test(expected = IllegalArgumentException::class)
    fun networkConfig_rejectsNonPositiveReadTimeout() {
        NetworkConfig(readTimeoutSeconds = -1L)
    }

    @Test(expected = IllegalArgumentException::class)
    fun networkConfig_rejectsNonPositiveWriteTimeout() {
        NetworkConfig(writeTimeoutSeconds = 0L)
    }

    @Test
    fun createLoggingInterceptor_enablesBodyLevelWhenLoggingIsEnabled() {
        val interceptor = RetrofitClient.createLoggingInterceptor(enableLogging = true)

        assertEquals(HttpLoggingInterceptor.Level.BODY, interceptor.level)
    }

    @Test
    fun createLoggingInterceptor_disablesLoggingWhenLoggingIsDisabled() {
        val interceptor = RetrofitClient.createLoggingInterceptor(enableLogging = false)

        assertEquals(HttpLoggingInterceptor.Level.NONE, interceptor.level)
    }

    @Test
    fun createOkHttpClient_appliesConfiguredTimeoutsAndInterceptorsOrder() {
        val customInterceptor = Interceptor { chain -> chain.proceed(chain.request()) }
        val config = NetworkConfig(
            baseUrl = mockWebServer.url("/").toString(),
            connectTimeoutSeconds = 10L,
            readTimeoutSeconds = 15L,
            writeTimeoutSeconds = 20L,
            enableLogging = true,
        )

        val client = RetrofitClient.createOkHttpClient(
            config = config,
            interceptors = listOf(customInterceptor),
        )

        assertEquals(10_000, client.connectTimeoutMillis)
        assertEquals(15_000, client.readTimeoutMillis)
        assertEquals(20_000, client.writeTimeoutMillis)
        assertEquals(2, client.interceptors.size)
        assertSame(customInterceptor, client.interceptors[0])
        assertTrue(client.interceptors[1] is HttpLoggingInterceptor)
        assertEquals(
            HttpLoggingInterceptor.Level.BODY,
            (client.interceptors[1] as HttpLoggingInterceptor).level,
        )
    }

    @Test
    fun createRetrofit_configuresBaseUrlAndGsonConverter() {
        val baseUrl = mockWebServer.url("/api/").toString()
        val retrofit = RetrofitClient.createRetrofit(
            config = NetworkConfig(baseUrl = baseUrl, enableLogging = false),
        )

        assertEquals(baseUrl, retrofit.baseUrl().toString())
        assertTrue(retrofit.converterFactories().any { it is GsonConverterFactory })
    }

    @Test(expected = IllegalArgumentException::class)
    fun createRetrofit_rejectsBaseUrlWithoutTrailingSlash() {
        RetrofitClient.createRetrofit(
            config = NetworkConfig(baseUrl = "https://api.aile.com/v1"),
        )
    }

    @Test
    fun createService_executesGetRequestWithHeadersAndDeserializesJson() = runBlocking {
        mockWebServer.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setBody("""{"id":42,"name":"Aile"}"""),
        )
        val headerInterceptor = Interceptor { chain ->
            val request = chain.request().newBuilder()
                .addHeader("X-Client", "aile-android")
                .build()
            chain.proceed(request)
        }
        val config = NetworkConfig(
            baseUrl = mockWebServer.url("/").toString(),
            enableLogging = false,
        )
        val client = RetrofitClient.createOkHttpClient(
            config = config,
            interceptors = listOf(headerInterceptor),
        )
        val retrofit = RetrofitClient.createRetrofit(config = config, okHttpClient = client)
        val service = RetrofitClient.createService<FakeApiService>(retrofit)

        val response = service.getItem()
        val recordedRequest = mockWebServer.takeRequest()

        assertEquals("GET", recordedRequest.method)
        assertEquals("/items/42", recordedRequest.path)
        assertEquals("aile-android", recordedRequest.getHeader("X-Client"))
        assertEquals(FakeItemDto(id = 42, name = "Aile"), response)
    }

    @Test
    fun createService_executesPostRequestAndSerializesJsonBody() = runBlocking {
        mockWebServer.enqueue(
            MockResponse()
                .setResponseCode(201)
                .setBody("""{"id":7,"name":"Created"}"""),
        )
        val retrofit = RetrofitClient.createRetrofit(
            config = NetworkConfig(
                baseUrl = mockWebServer.url("/").toString(),
                enableLogging = false,
            ),
        )
        val service = RetrofitClient.createService<FakeApiService>(retrofit)

        val response = service.createItem(FakeItemDto(id = 7, name = "Created"))
        val recordedRequest = mockWebServer.takeRequest()

        assertEquals("POST", recordedRequest.method)
        assertEquals("/items", recordedRequest.path)
        assertEquals("""{"id":7,"name":"Created"}""", recordedRequest.body.readUtf8())
        assertEquals(FakeItemDto(id = 7, name = "Created"), response)
    }

    private data class FakeItemDto(
        val id: Int,
        val name: String,
    )

    private interface FakeApiService {
        @GET("items/42")
        suspend fun getItem(): FakeItemDto

        @POST("items")
        suspend fun createItem(@Body item: FakeItemDto): FakeItemDto
    }
}
