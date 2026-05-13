package com.example.task61d.data.remote;

import com.example.task61d.data.model.HistoryItem;
import com.example.task61d.data.model.HistoryListResponse;
import com.example.task61d.data.model.ProfileResponse;
import com.example.task61d.data.model.PublicProfileResponse;
import com.example.task61d.data.model.PublicProfileShareResponse;
import com.example.task61d.data.model.PurchaseRequest;
import com.example.task61d.data.model.PurchaseResponse;
import com.example.task61d.data.model.SaveHistoryResponse;
import com.example.task61d.data.model.ShareProfileRequest;

import retrofit2.Call;
import retrofit2.http.Headers;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Path;

public interface LearningAssistantApi {

    @POST("api/history")
    Call<SaveHistoryResponse> saveHistory(@Body HistoryItem historyItem);

    @GET("api/history/{userId}")
    Call<HistoryListResponse> getHistory(@Path("userId") String userId);

    @GET("api/profile/{userId}")
    Call<ProfileResponse> getProfile(@Path("userId") String userId);

    @POST("api/share-profile")
    Call<PublicProfileShareResponse> createOrGetShareProfile(@Body ShareProfileRequest request);

    @GET("api/public-profile/{shareToken}")
    @Headers("Accept: application/json")
    Call<PublicProfileResponse> getPublicProfile(@Path("shareToken") String shareToken);

    @POST("api/purchase")
    Call<PurchaseResponse> purchasePlan(@Body PurchaseRequest request);
}
