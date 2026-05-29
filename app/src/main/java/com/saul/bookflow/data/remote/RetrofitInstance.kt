package com.saul.bookflow.data.remote

import okhttp3.HttpUrl
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitInstance {


    private const val BASE_URL =
        "https://www.googleapis.com/books/v1/"

    private const val API_KEY =
        "AIzaSyD3cLRqcxLJt_o_6bSwmLesACjO4-fWAKc"

    private val client = OkHttpClient.Builder()
        .addInterceptor(
            Interceptor { chain ->

                val original = chain.request()

                val originalUrl: HttpUrl =
                    original.url

                val newUrl = originalUrl.newBuilder()
                    .addQueryParameter(
                        "key",
                        API_KEY
                    )
                    .build()

                val newRequest =
                    original.newBuilder()
                        .url(newUrl)
                        .build()

                chain.proceed(newRequest)
            }
        )
        .build()

    val api: GoogleBooksApi by lazy {

        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(
                GsonConverterFactory.create()
            )
            .build()
            .create(GoogleBooksApi::class.java)
    }
}