package com.example.authsession.dto;

public class ApiResponse<T> {
    private boolean ok;
    private String message;
    private T data;

    public ApiResponse() {}

    public ApiResponse(boolean ok, String message, T data) {
        this.ok = ok;
        this.message = message;
        this.data = data;
    }

    public boolean isOk() { return ok; }
    public String getMessage() { return message; }
    public T getData() { return data; }

    public void setOk(boolean ok) { this.ok = ok; }
    public void setMessage(String message) { this.message = message; }
    public void setData(T data) { this.data = data; }
}
