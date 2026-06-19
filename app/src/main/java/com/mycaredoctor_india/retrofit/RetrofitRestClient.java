package com.mycaredoctor_india.retrofit;


import android.util.Log;

import androidx.annotation.NonNull;

import java.io.IOException;
import java.security.NoSuchAlgorithmException;
import java.util.concurrent.TimeUnit;

import javax.crypto.NoSuchPaddingException;

import okhttp3.Interceptor;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/**
 * author Keval on 9/2/16.
 */

public class RetrofitRestClient {

    private static final int TIME = 200;
    private static ApiService baseApiService = null;
    private static OkHttpClient httpClient;

    static Retrofit retrofit;

    private static OkHttpClient getHttpClient() {
        //Encryption Interceptor
        EncryptionInterceptor encryptionInterceptor = null;
        //Decryption Interceptor
        DecryptionInterceptor decryptionInterceptor = null;
        try {
            encryptionInterceptor = new EncryptionInterceptor();
            decryptionInterceptor = new DecryptionInterceptor();
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
        } catch (NoSuchPaddingException e) {
            e.printStackTrace();
        }



        httpClient = new OkHttpClient().newBuilder()
                .connectTimeout(TIME, TimeUnit.SECONDS)
                .readTimeout(TIME, TimeUnit.SECONDS)
                .writeTimeout(TIME, TimeUnit.SECONDS)

             //   .addInterceptor(encryptionInterceptor)
                // interceptor for decryption of request data
               // .addInterceptor(decryptionInterceptor)
                 .addNetworkInterceptor(new Interceptor() {
                     @Override
                     public Response intercept(@NonNull Interceptor.Chain chain) throws IOException {
                         Response response = chain.proceed(chain.request());
                         ResponseBody body = response.body();
                         String bodyString = body.string();
                         MediaType contentType = body.contentType();
                         Log.e("--->Response", bodyString);
                         return response.newBuilder().body(ResponseBody.create(contentType, bodyString)).build();
                     }
                 })
                .build();
        return httpClient;
    }


    public static ApiService getInstance() {
        if (baseApiService == null) {
            retrofit = new Retrofit.Builder()
                    .baseUrl(RestConstant.BASE_URL)
                    .addConverterFactory(new ToStringConverterFactory())
                    .addConverterFactory(GsonConverterFactory.create())
                    .client(getHttpClient())
                    .build();

            baseApiService = retrofit.create(ApiService.class);
        }
        return baseApiService;
    }
}