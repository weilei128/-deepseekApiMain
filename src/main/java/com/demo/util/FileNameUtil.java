package com.demo.util;

import java.util.regex.Pattern;

/**
 * 文件名工具类
 */
public class FileNameUtil {

    // Windows非法字符: \ / : * ? " < > |
    private static final Pattern ILLEGAL_CHAR_PATTERN = Pattern.compile("[\\\\/:*?\"<>|]");
    
    // 最大文件名长度
    private static final int MAX_FILENAME_LENGTH = 100;

    /**
     * 验证并清理文件名
     * @param userUnit 用户单位
     * @param username 用户名
     * @return 清理后的文件名
     * @throws IllegalArgumentException 如果参数不合法
     */
    public static String generateValidFileName(String userUnit, String username) {
        // 校验空值
        if (userUnit == null || userUnit.trim().isEmpty()) {
            throw new IllegalArgumentException("用户单位不能为空");
        }
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("用户名不能为空");
        }

        // 去除前后空格
        userUnit = userUnit.trim();
        username = username.trim();

        // 过滤非法字符
        userUnit = ILLEGAL_CHAR_PATTERN.matcher(userUnit).replaceAll("");
        username = ILLEGAL_CHAR_PATTERN.matcher(username).replaceAll("");

        // 校验过滤后是否为空
        if (userUnit.isEmpty()) {
            throw new IllegalArgumentException("用户单位不能仅包含非法字符");
        }
        if (username.isEmpty()) {
            throw new IllegalArgumentException("用户名不能仅包含非法字符");
        }

        // 生成文件名
        String fileName = userUnit + "-" + username + ".jpg";

        // 校验文件名长度
        if (fileName.length() > MAX_FILENAME_LENGTH) {
            throw new IllegalArgumentException("生成的文件名长度超过" + MAX_FILENAME_LENGTH + "字符限制");
        }

        return fileName;
    }

    /**
     * 生成带时间戳的唯一文件名（用于并发场景）
     * @param userUnit 用户单位
     * @param username 用户名
     * @param timestamp 时间戳
     * @return 唯一文件名
     */
    public static String generateUniqueFileName(String userUnit, String username, long timestamp) {
        // 校验空值
        if (userUnit == null || userUnit.trim().isEmpty()) {
            throw new IllegalArgumentException("用户单位不能为空");
        }
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("用户名不能为空");
        }

        userUnit = userUnit.trim();
        username = username.trim();

        // 过滤非法字符
        userUnit = ILLEGAL_CHAR_PATTERN.matcher(userUnit).replaceAll("");
        username = ILLEGAL_CHAR_PATTERN.matcher(username).replaceAll("");

        if (userUnit.isEmpty()) {
            throw new IllegalArgumentException("用户单位不能仅包含非法字符");
        }
        if (username.isEmpty()) {
            throw new IllegalArgumentException("用户名不能仅包含非法字符");
        }

        // 生成唯一文件名: 用户单位-用户名-时间戳.jpg
        String fileName = userUnit + "-" + username + "-" + timestamp + ".jpg";

        if (fileName.length() > MAX_FILENAME_LENGTH) {
            // 如果超长，使用简化格式
            int maxBaseLength = MAX_FILENAME_LENGTH - 20; // 预留时间戳和扩展名空间
            String base = userUnit + "-" + username;
            if (base.length() > maxBaseLength) {
                base = base.substring(0, maxBaseLength);
            }
            fileName = base + "-" + timestamp + ".jpg";
        }

        return fileName;
    }
}
