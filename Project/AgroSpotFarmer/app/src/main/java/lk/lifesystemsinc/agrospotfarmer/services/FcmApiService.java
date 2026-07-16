package lk.lifesystemsinc.agrospotfarmer.services;

import com.google.gson.JsonObject;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Header;
import retrofit2.http.POST;

public interface FcmApiService {

    @POST("v1/projects/agrospot-fdfa5/messages:send")

    Call<ResponseBody> sendNotofication(@Header("Authorization") String authHeader, @Body JsonObject notificationData);

}
