package com.simats.lungsapp.api;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

public interface ApiService {
    @POST("api/sessions/")
    Call<Void> postSession(@Body SessionRequest request);

    @POST("api/register/")
    Call<Void> postRegister(@Body RegisterRequest request);

    @POST("api/users/")
    Call<Void> postProfile(@Body com.google.gson.JsonObject profile);
}
