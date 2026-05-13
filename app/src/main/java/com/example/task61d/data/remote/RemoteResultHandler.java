package com.example.task61d.data.remote;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.example.task61d.util.ResultCallback;

import java.io.IOException;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public final class RemoteResultHandler {

    private RemoteResultHandler() {
    }

    public static <T> void enqueue(Call<T> call, ResultCallback<T> callback) {
        call.enqueue(new Callback<T>() {
            @Override
            public void onResponse(Call<T> call, Response<T> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                    return;
                }

                callback.onError(buildHttpErrorMessage(response));
            }

            @Override
            public void onFailure(Call<T> call, Throwable throwable) {
                if (throwable instanceof IOException) {
                    callback.onError("Cannot reach the backend. Check that the server is running and the base URL is correct.");
                    return;
                }

                callback.onError("Unexpected backend error: " + throwable.getMessage());
            }
        });
    }

    private static <T> String buildHttpErrorMessage(Response<T> response) {
        String fallback = "Backend request failed with status " + response.code() + ".";
        try {
            if (response.errorBody() != null) {
                String errorBody = response.errorBody().string();
                if (!errorBody.trim().isEmpty()) {
                    return parseBackendError(errorBody);
                }
            }
        } catch (IOException ignored) {
            return fallback;
        }
        return fallback;
    }

    private static String parseBackendError(String errorBody) {
        try {
            JsonElement element = JsonParser.parseString(errorBody);
            if (element.isJsonObject()) {
                JsonObject errorObject = element.getAsJsonObject();
                if (errorObject.has("error") && !errorObject.get("error").isJsonNull()) {
                    return errorObject.get("error").getAsString();
                }
            }
        } catch (RuntimeException ignored) {
            return errorBody;
        }
        return errorBody;
    }
}
