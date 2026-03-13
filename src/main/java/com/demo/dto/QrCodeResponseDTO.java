package com.demo.dto;

/**
 * 二维码生成响应DTO
 */
public class QrCodeResponseDTO {

    /**
     * 是否成功
     */
    private boolean success;

    /**
     * 消息
     */
    private String message;

    /**
     * 生成的文件路径
     */
    private String filePath;

    /**
     * 雪花算法唯一ID
     */
    private Long snowflakeId;

    public QrCodeResponseDTO() {
    }

    public static QrCodeResponseDTO success(String filePath, Long snowflakeId) {
        QrCodeResponseDTO response = new QrCodeResponseDTO();
        response.success = true;
        response.message = "二维码生成成功";
        response.filePath = filePath;
        response.snowflakeId = snowflakeId;
        return response;
    }

    public static QrCodeResponseDTO fail(String message) {
        QrCodeResponseDTO response = new QrCodeResponseDTO();
        response.success = false;
        response.message = message;
        return response;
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

    public Long getSnowflakeId() {
        return snowflakeId;
    }

    public void setSnowflakeId(Long snowflakeId) {
        this.snowflakeId = snowflakeId;
    }

    @Override
    public String toString() {
        return "QrCodeResponseDTO{" +
                "success=" + success +
                ", message='" + message + '\'' +
                ", filePath='" + filePath + '\'' +
                ", snowflakeId=" + snowflakeId +
                '}';
    }
}
