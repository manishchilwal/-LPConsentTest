package com.example.lpconsenttest;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import org.json.JSONObject;

import java.io.IOException;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class LeanplumApi {

    private static final String TAG = "LeanplumApi";
    private static final String BASE_URL = "https://api.leanplum.com/api";

    private static final String APP_ID = BuildConfig.LEANPLUM_APP_ID;
    private static final String PROD_KEY = BuildConfig.LEANPLUM_PROD_KEY;
    private static final String API_VERSION = "1.0.6";

    private static final OkHttpClient client = new OkHttpClient();
    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");

    public interface ApiCallback {
        void onResult(boolean success, String message);
    }

    public static void blockUser(String userId, ApiCallback callback) {
        try {
            JSONObject json = new JSONObject();
            json.put("appId", APP_ID);
            json.put("clientKey", PROD_KEY);
            json.put("apiVersion", API_VERSION);
            json.put("userId", userId);

            Request request = new Request.Builder()
                    .url(BASE_URL + "?action=block")
                    .post(RequestBody.create(json.toString(), JSON))
                    .build();

            client.newCall(request).enqueue(new Callback() {
                @Override
                public void onFailure(Call call, IOException e) {
                    Log.e(TAG, "Failed to block user", e);
                    postCallback(callback, false, "Failed to block user: " + e.getMessage());
                }

                @Override
                public void onResponse(Call call, Response response) throws IOException {
                    String body = response.body() != null ? response.body().string() : "";
                    Log.d(TAG, "Block user response for " + userId + ": " + response.code() + " - " + body);
                    response.close();
                    postCallback(callback, response.isSuccessful(), body);
                }
            });
        } catch (Exception e) {
            Log.e(TAG, "Failed to build block request", e);
            if (callback != null) callback.onResult(false, e.getMessage());
        }
    }

    public static void setUserAttributes(String userId, String email, String age, ApiCallback callback) {
        try {
            JSONObject attributes = new JSONObject();
            attributes.put("email", email);
            if (age != null && !age.trim().isEmpty()) {
                attributes.put("age", age);
            }

            JSONObject json = new JSONObject();
            json.put("appId", APP_ID);
            json.put("clientKey", PROD_KEY);
            json.put("apiVersion", API_VERSION);
            json.put("userId", userId);
            json.put("userAttributes", attributes);

            Request request = new Request.Builder()
                    .url(BASE_URL + "?action=setUserAttributes")
                    .post(RequestBody.create(json.toString(), JSON))
                    .build();

            client.newCall(request).enqueue(new Callback() {
                @Override
                public void onFailure(Call call, IOException e) {
                    Log.e(TAG, "Failed to set user attributes", e);
                    postCallback(callback, false, "Failed: " + e.getMessage());
                }

                @Override
                public void onResponse(Call call, Response response) throws IOException {
                    String body = response.body() != null ? response.body().string() : "";
                    Log.d(TAG, "setUserAttributes response: " + response.code() + " - " + body);
                    response.close();
                    postCallback(callback, response.isSuccessful(), body);
                }
            });
        } catch (Exception e) {
            Log.e(TAG, "Failed to build setUserAttributes request", e);
            if (callback != null) callback.onResult(false, e.getMessage());
        }
    }

    private static void postCallback(ApiCallback callback, boolean success, String message) {
        if (callback != null) {
            new Handler(Looper.getMainLooper()).post(() -> callback.onResult(success, message));
        }
    }
}
