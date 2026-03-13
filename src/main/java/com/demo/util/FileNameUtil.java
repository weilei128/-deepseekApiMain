package com.demo.util;

import java.util.regex.Pattern;

/**
 * 文件名处理工具类
 * 负责非法字符过滤和长度校验
 */
public class FileNameUtil {

    // Windows文件名非法字符正则表达式
    private static final Pattern ILLEGAL_CHAR_PATTERN = Pattern.compile("[\\\\/:*?\"<>|]");

    // 文件名最大长度
    private static final int MAX_FILENAME_LENGTH = 100;

    // 文件扩展名
    private static final String FILE_EXTENSION = ".jpg";

    private FileNameUtil() {
        // 私有构造函数，防止实例化
    }

    /**
     * 过滤文件名中的非法字符
     * @param fileName 原始文件名
     * @return 过滤后的文件名
     */
    public static String filterIllegalChars(String fileName) {
        if (fileName == null || fileName.isEmpty()) {
            return "";
        }
        // 将非法字符替换为空字符串
        return ILLEGAL_CHAR_PATTERN.matcher(fileName).replaceAll("");
    }

    /**
     * 校验文件名是否合法（长度不超过100字符）
     * @param fileName 文件名（不含扩展名）
     * @return 合法返回true，否则返回false
     */
    public static boolean isValidFileName(String fileName) {
        if (fileName == null || fileName.isEmpty()) {
            return false;
        }
        // 计算总长度：文件名 + 扩展名
        int totalLength = fileName.length() + FILE_EXTENSION.length();
        return totalLength <= MAX_FILENAME_LENGTH;
    }

    /**
     * 生成并校验文件名
     * @param company 用户单位
     * @param username 用户名
     * @return 处理后的文件名（含扩展名），如果不合法返回null
     */
    public static String generateFileName(String company, String username) {
        // 1. 过滤非法字符
        String filteredCompany = filterIllegalChars(company);
        String filteredUsername = filterIllegalChars(username);

        // 2. 拼接文件名
        String fileNameWithoutExt = filteredCompany + "-" + filteredUsername;

        // 3. 校验长度
        if (!isValidFileName(fileNameWithoutExt)) {
            return null;
        }

        // 4. 返回完整文件名
        return fileNameWithoutExt + FILE_EXTENSION;
    }
}
