package com.mycaredoctor_india.chat.interfaces;

import com.mycaredoctor_india.chat.MyResponse;
import com.mycaredoctor_india.chat.Sender;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Headers;
import retrofit2.http.POST;

public interface APIService {
    @Headers({
            "Content-Type:application/json",
            "Authorization:key=AAAA8OG4J6Q:APA91bEIugpO78Yqhe7eWENU51EH2LkFzfLF4QdvUYYSxPK9Ukjx24XaKo5Pai0awGSJcgbSaqGH3E2JMFoiRXzby82xR7EKRHMiFUYOZamA8vZJYC4jxdFHnzax8Q4YerMgmQgbnekn"
    })
    @POST("fcm/send")
    Call<MyResponse> sendNotification(@Body Sender body);

}
