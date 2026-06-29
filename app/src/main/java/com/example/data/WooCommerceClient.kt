package com.example.data

import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.Credentials
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Response
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query
import retrofit2.http.Body
import java.util.concurrent.TimeUnit

// WooCommerce v3 REST API Client Interface
interface WooCommerceService {
    @GET("wp-json/wc/v3/products")
    suspend fun getProducts(
        @Query("page") page: Int = 1,
        @Query("per_page") perPage: Int = 20,
        @Query("search") search: String? = null,
        @Query("category") categoryId: String? = null
    ): List<WooProduct>

    @GET("wp-json/wc/v3/products/categories")
    suspend fun getCategories(
        @Query("page") page: Int = 1,
        @Query("per_page") perPage: Int = 100
    ): List<WooCategory>

    @GET("wp-json/wc/v3/customers")
    suspend fun getCustomers(
        @Query("email") email: String
    ): List<WooCustomer>

    @POST("wp-json/wc/v3/customers")
    suspend fun createCustomer(
        @Body customer: WooCustomerRequest
    ): WooCustomer

    @POST("wp-json/wc/v3/orders")
    suspend fun createOrder(
        @Body order: WooOrderRequest
    ): WooOrderResponse
}

// Interceptor to inject Basic Auth credentials required by WordPress WooCommerce REST API
class WooCommerceAuthInterceptor(
    private val consumerKey: String,
    private val consumerSecret: String
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val credentials = Credentials.basic(consumerKey, consumerSecret)
        val request = chain.request().newBuilder()
            .header("Authorization", credentials)
            .header("Accept", "application/json")
            .build()
        return chain.proceed(request)
    }
}

object WooCommerceClient {
    private var cachedService: WooCommerceService? = null
    private var activeConfig: SyncConfig? = null

    /**
     * Builds and returns a WooCommerce REST API Retrofit service dynamically.
     * If credentials are changed or dynamic configurations are modified, it invalidates the cache.
     */
    fun getService(config: SyncConfig): WooCommerceService {
        // Return existing cached service if the configuration matches
        if (cachedService != null && activeConfig == config) {
            return cachedService!!
        }

        // Clean up and format the base URL (ensuring HTTPS and trailing slash)
        var formattedUrl = config.siteUrl.trim()
        if (!formattedUrl.startsWith("http://") && !formattedUrl.startsWith("https://")) {
            formattedUrl = "https://$formattedUrl"
        }
        if (!formattedUrl.endsWith("/")) {
            formattedUrl = "$formattedUrl/"
        }

        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        val okHttpClient = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .addInterceptor(WooCommerceAuthInterceptor(config.consumerKey, config.consumerSecret))
            .addInterceptor(loggingInterceptor)
            .build()

        val moshi = Moshi.Builder()
            .addLast(KotlinJsonAdapterFactory())
            .build()

        val retrofit = Retrofit.Builder()
            .baseUrl(formattedUrl)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()

        val service = retrofit.create(WooCommerceService::class.java)
        cachedService = service
        activeConfig = config
        return service
    }
}
