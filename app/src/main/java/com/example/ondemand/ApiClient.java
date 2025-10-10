package com.example.ondemand;

import okhttp3.*;

public class ApiClient {
    private static final String BASE_URL = "https://test.dcloakroom.com/"; // change this to your server path
    private static final OkHttpClient client = new OkHttpClient();

    public static void post(String endpoint, String json, Callback callback) {
        RequestBody body = RequestBody.create(json, MediaType.parse("application/json; charset=utf-8"));
        Request request = new Request.Builder()
                .url(BASE_URL + endpoint)
                .post(body)
                .build();
        client.newCall(request).enqueue(callback);
    }

    public static void get(String endpoint, Callback callback) {
        Request request = new Request.Builder()
                .url(BASE_URL + endpoint)
                .build();
        client.newCall(request).enqueue(callback);
    }
}
