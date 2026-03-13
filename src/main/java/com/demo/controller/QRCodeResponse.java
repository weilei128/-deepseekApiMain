package com.demo.controller;

public class QRCodeResponse {
    private boolean success;
    private String message;
    private String filePath;
    private String qrContent;
    private String snowflakeId;

    public QRCodeResponse() {}

    public QRCodeResponse(boolean success, String message) {
        this.success = success;
        this.message = message;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

    public String getQrContent() {
        return qrContent;
    }

    public void setQrContent(String qrContent) {
        this.qrContent = qrContent;
    }

    public String getSnowflakeId() {
        return snowflakeId;
    }

    public void setSnowflakeId(String snowflakeId) {
        this.snowflakeId = snowflakeId;
    }
}