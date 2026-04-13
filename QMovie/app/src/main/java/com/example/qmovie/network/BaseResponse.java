package com.example.qmovie.network;

import com.google.gson.annotations.SerializedName;

public class BaseResponse<T> {
    @SerializedName("status_code")
    private int statusCode;

    @SerializedName("status_message")
    private String statusMessage;

    @SerializedName("success")
    private boolean success;

    private T data;

    public int getStatusCode() { return statusCode; }
    public String getStatusMessage() { return statusMessage; }
    public boolean isSuccess() { return success; }
    public T getData() { return data; }
}
