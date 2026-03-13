package com.demo.dto;

/**
 * 二维码生成请求DTO
 */
public class QrCodeRequestDTO {

    /**
     * 用户单位
     */
    private String userUnit;

    /**
     * 用户名
     */
    private String username;

    public QrCodeRequestDTO() {
    }

    public QrCodeRequestDTO(String userUnit, String username) {
        this.userUnit = userUnit;
        this.username = username;
    }

    public String getUserUnit() {
        return userUnit;
    }

    public void setUserUnit(String userUnit) {
        this.userUnit = userUnit;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    @Override
    public String toString() {
        return "QrCodeRequestDTO{" +
                "userUnit='" + userUnit + '\'' +
                ", username='" + username + '\'' +
                '}';
    }
}
