package com.demo.util;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageConfig;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

/**
 * 二维码生成器
 */
public class QrCodeGenerator {

    // 默认二维码尺寸
    private static final int DEFAULT_WIDTH = 300;
    private static final int DEFAULT_HEIGHT = 300;
    
    // 默认保存路径
    private static final String DEFAULT_SAVE_PATH = "D:\\picture";
    
    // 日期格式化
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /**
     * 生成二维码内容
     * @param userUnit 用户单位
     * @param username 用户名
     * @param snowflakeId 雪花算法ID
     * @return 二维码内容字符串
     */
    public static String generateQrContent(String userUnit, String username, long snowflakeId) {
        String currentTime = LocalDateTime.now().format(DATE_FORMATTER);
        return String.format("用户单位:%s|用户名:%s|当前时间:%s|唯一ID:%d", 
                userUnit, username, currentTime, snowflakeId);
    }

    /**
     * 生成二维码图片
     * @param userUnit 用户单位
     * @param username 用户名
     * @return 生成的文件路径
     * @throws IOException IO异常
     * @throws WriterException 二维码生成异常
     */
    public static String generateQrCode(String userUnit, String username) throws IOException, WriterException {
        return generateQrCode(userUnit, username, DEFAULT_WIDTH, DEFAULT_HEIGHT, DEFAULT_SAVE_PATH);
    }

    /**
     * 生成二维码图片
     * @param userUnit 用户单位
     * @param username 用户名
     * @param width 宽度
     * @param height 高度
     * @param savePath 保存路径
     * @return 生成的文件路径
     * @throws IOException IO异常
     * @throws WriterException 二维码生成异常
     */
    public static String generateQrCode(String userUnit, String username, int width, int height, String savePath) 
            throws IOException, WriterException {
        
        // 生成雪花算法ID
        long snowflakeId = SnowflakeIdGenerator.getInstance().nextId();
        
        // 生成二维码内容
        String qrContent = generateQrContent(userUnit, username, snowflakeId);
        
        // 生成文件名（使用雪花ID确保并发时文件名唯一）
        String fileName = FileNameUtil.generateUniqueFileName(userUnit, username, snowflakeId);
        
        // 确保保存目录存在
        File saveDir = new File(savePath);
        if (!saveDir.exists()) {
            saveDir.mkdirs();
        }
        
        // 生成二维码
        QRCodeWriter qrCodeWriter = new QRCodeWriter();
        Map<EncodeHintType, Object> hints = new HashMap<>();
        hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");
        hints.put(EncodeHintType.MARGIN, 1); // 边距
        
        BitMatrix bitMatrix = qrCodeWriter.encode(qrContent, BarcodeFormat.QR_CODE, width, height, hints);
        
        // 转换为BufferedImage（无背景色，黑白）
        MatrixToImageConfig config = new MatrixToImageConfig(
                MatrixToImageConfig.BLACK, // 前景色（黑色）
                MatrixToImageConfig.WHITE  // 背景色（白色）
        );
        BufferedImage qrImage = MatrixToImageWriter.toBufferedImage(bitMatrix, config);
        
        // 保存图片
        Path outputPath = Paths.get(savePath, fileName);
        File outputFile = outputPath.toFile();
        ImageIO.write(qrImage, "jpg", outputFile);
        
        return outputPath.toString();
    }

    /**
     * 生成二维码图片（指定文件名）
     * @param userUnit 用户单位
     * @param username 用户名
     * @param snowflakeId 雪花算法ID
     * @param fileName 文件名
     * @param width 宽度
     * @param height 高度
     * @param savePath 保存路径
     * @return 生成的文件路径
     * @throws IOException IO异常
     * @throws WriterException 二维码生成异常
     */
    public static String generateQrCodeWithFileName(String userUnit, String username, long snowflakeId, 
            String fileName, int width, int height, String savePath) 
            throws IOException, WriterException {
        
        // 生成二维码内容
        String qrContent = generateQrContent(userUnit, username, snowflakeId);
        
        // 确保保存目录存在
        File saveDir = new File(savePath);
        if (!saveDir.exists()) {
            saveDir.mkdirs();
        }
        
        // 生成二维码
        QRCodeWriter qrCodeWriter = new QRCodeWriter();
        Map<EncodeHintType, Object> hints = new HashMap<>();
        hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");
        hints.put(EncodeHintType.MARGIN, 1);
        
        BitMatrix bitMatrix = qrCodeWriter.encode(qrContent, BarcodeFormat.QR_CODE, width, height, hints);
        
        // 转换为BufferedImage
        MatrixToImageConfig config = new MatrixToImageConfig(
                MatrixToImageConfig.BLACK,
                MatrixToImageConfig.WHITE
        );
        BufferedImage qrImage = MatrixToImageWriter.toBufferedImage(bitMatrix, config);
        
        // 保存图片
        Path outputPath = Paths.get(savePath, fileName);
        File outputFile = outputPath.toFile();
        ImageIO.write(qrImage, "jpg", outputFile);
        
        return outputPath.toString();
    }
}
