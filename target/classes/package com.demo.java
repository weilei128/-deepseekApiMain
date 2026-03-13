package com.demo.controller;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Semaphore;
import java.util.concurrent.locks.ReentrantLock;

@Service
public class QRCodeService {
    private static final Logger logger = LoggerFactory.getLogger(QRCodeService.class);
    
    private static final String SAVE_PATH = "D:\\picture";
    private static final int QR_WIDTH = 300;
    private static final int QR_HEIGHT = 300;
    private static final int MAX_FILENAME_LENGTH = 100;
    private static final int MAX_CONCURRENT_REQUESTS = 30;
    
    private final Semaphore semaphore = new Semaphore(MAX_CONCURRENT_REQUESTS);
    private final ConcurrentHashMap<String, ReentrantLock> fileLocks = new ConcurrentHashMap<>();
    private final SnowflakeIdGenerator idGenerator = new SnowflakeIdGenerator(1, 1);
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    @PostConstruct
    public void init() {
        try {
            Path path = Paths.get(SAVE_PATH);
            if (!Files.exists(path)) {
                Files.createDirectories(path);
                logger.info("创建图片保存目录: {}", SAVE_PATH);
            }
        } catch (Exception e) {
            logger.error("创建图片保存目录失败: {}", e.getMessage());
        }
    }

    public QRCodeResponse generateQRCode(QRCodeRequest request) {
        if (!semaphore.tryAcquire()) {
            return new QRCodeResponse(false, "系统繁忙，请稍后重试（并发数超过限制）");
        }

        try {
            String userUnit = request.getUserUnit();
            String userName = request.getUserName();

            if (userUnit == null || userUnit.trim().isEmpty()) {
                return new QRCodeResponse(false, "用户单位不能为空");
            }
            if (userName == null || userName.trim().isEmpty()) {
                return new QRCodeResponse(false, "用户名不能为空");
            }

            String sanitizedUnit = sanitizeFileName(userUnit.trim());
            String sanitizedName = sanitizeFileName(userName.trim());

            if (sanitizedUnit.isEmpty() || sanitizedName.isEmpty()) {
                return new QRCodeResponse(false, "用户单位或用户名包含非法字符");
            }

            String baseFileName = sanitizedUnit + "-" + sanitizedName;
            if (baseFileName.length() > MAX_FILENAME_LENGTH) {
                baseFileName = baseFileName.substring(0, MAX_FILENAME_LENGTH);
            }

            String lockKey = sanitizedUnit + "_" + sanitizedName;
            ReentrantLock fileLock = fileLocks.computeIfAbsent(lockKey, k -> new ReentrantLock());
            
            fileLock.lock();
            try {
                String currentTime = dateFormat.format(new Date());
                long snowflakeId = idGenerator.nextId();
                
                String qrContent = String.format("%s-%s-%s-%d", 
                    userUnit.trim(), 
                    userName.trim(), 
                    currentTime, 
                    snowflakeId);

                String fileName = baseFileName + ".jpg";
                String filePath = SAVE_PATH + File.separator + fileName;

                File existingFile = new File(filePath);
                if (existingFile.exists()) {
                    String timestamp = new SimpleDateFormat("yyyyMMddHHmmssSSS").format(new Date());
                    fileName = baseFileName + "_" + timestamp + ".jpg";
                    filePath = SAVE_PATH + File.separator + fileName;
                }

                boolean success = generateQRCodeImage(qrContent, filePath);
                
                if (success) {
                    QRCodeResponse response = new QRCodeResponse(true, "二维码生成成功");
                    response.setFilePath(filePath);
                    response.setQrContent(qrContent);
                    response.setSnowflakeId(String.valueOf(snowflakeId));
                    logger.info("二维码生成成功: {}", filePath);
                    return response;
                } else {
                    return new QRCodeResponse(false, "二维码生成失败");
                }
            } finally {
                fileLock.unlock();
            }
        } catch (Exception e) {
            logger.error("生成二维码异常: {}", e.getMessage(), e);
            return new QRCodeResponse(false, "系统错误: " + e.getMessage());
        } finally {
            semaphore.release();
        }
    }

    private boolean generateQRCodeImage(String content, String filePath) {
        try {
            Map<EncodeHintType, Object> hints = new HashMap<>();
            hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");
            hints.put(EncodeHintType.MARGIN, 1);

            QRCodeWriter qrCodeWriter = new QRCodeWriter();
            BitMatrix bitMatrix = qrCodeWriter.encode(content, BarcodeFormat.QR_CODE, QR_WIDTH, QR_HEIGHT, hints);
            
            Path path = Paths.get(filePath);
            MatrixToImageWriter.writeToPath(bitMatrix, "JPG", path);
            
            return true;
        } catch (Exception e) {
            logger.error("生成二维码图片失败: {}", e.getMessage());
            return false;
        }
    }

    private String sanitizeFileName(String fileName) {
        if (fileName == null) {
            return "";
        }
        String sanitized = fileName.replaceAll("[\\\\/:*?\"<>|]", "");
        sanitized = sanitized.replaceAll("\\s+", "_");
        return sanitized;
    }
}