package com.example.task61d.util;

public interface ResultCallback<T> {
    void onSuccess(T data);

    void onError(String message);
}
