package com.demo.service;

import com.demo.util.FileNameUtil;
import com.demo.util.SnowFlakeUtil;
import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageConfig;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

/**
 * 二维码生成服务类
 * 线程安全，支持30并发，处理同一单位相同用户名的并发保存
 */
@Service
public class QrCodeService {

    // 二维码默认尺寸
    private static final int QR_CODE_WIDTH = 300;
    private static final int QR_CODE_HEIGHT = 300;

    // 图片保存目录
    private static final String SAVE_DIRECTORY = "D:\\picture\\";

    // 最大并发数：30
    private static final int MAX_CONCURRENT = 30;

    // 信号量，控制并发数
    private final Semaphore semaphore = new Semaphore(MAX_CONCURRENT, true);

    // 锁缓存：key为"单位-用户名"，value为对应的锁
    // 使用Guava Cache实现自动过期，避免内存泄漏
    private final Cache<String, Lock> lockCache = CacheBuilder.newBuilder()
            .expireAfterAccess(5, TimeUnit.MINUTES)
            .build();

    // 日期时间格式化器
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /**
     * 生成二维码
     * @param company 用户单位
     * @param username 用户名
     * @return 生成结果：成功返回文件路径，失败返回错误信息
     */
    public String generateQrCode(String company, String username) {
        // 1. 参数校验
        if (company == null || company.trim().isEmpty()) {
            return "错误：用户单位不能为空";
        }
        if (username == null || username.trim().isEmpty()) {
            return "错误：用户名不能为空";
        }

        // 2. 生成并校验文件名
        String fileName = FileNameUtil.generateFileName(company, username);
        if (fileName == null) {
            return "错误：文件名长度超过100字符限制，请缩短单位或用户名";
        }

        // 3. 生成二维码内容：用户单位-用户名-当前时间-雪花ID
        String currentTime = LocalDateTime.now().format(DATE_TIME_FORMATTER);
        String snowFlakeId = SnowFlakeUtil.getInstance().nextIdStr();
        String qrContent = String.format("%s-%s-%s-%s", company, username, currentTime, snowFlakeId);

        // 4. 创建保存目录
        File directory = new File(SAVE_DIRECTORY);
        if (!directory.exists()) {
            boolean created = directory.mkdirs();
            if (!created) {
                return "错误：无法创建保存目录";
            }
        }

        // 5. 完整文件路径
        String fullFilePath = SAVE_DIRECTORY + fileName;
        File outputFile = new File(fullFilePath);

        // 6. 同一单位相同用户名的并发控制：使用细粒度锁
        String lockKey = company + "-" + username;
        Lock lock = getLockForKey(lockKey);

        try {
            // 7. 获取并发许可
            semaphore.acquire();

            // 8. 获取文件锁，防止同一文件并发写入
            lock.lock();

            try {
                // 9. 生成二维码
                generateQrCodeImage(qrContent, outputFile);
                return "成功：二维码已保存到 " + fullFilePath;
            } finally {
                lock.unlock();
            }

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return "错误：请求被中断";
        } catch (WriterException | IOException e) {
            return "错误：生成二维码失败 - " + e.getMessage();
        } finally {
            semaphore.release();
        }
    }

    /**
     * 获取指定key对应的锁，如果不存在则创建
     * 使用双重检查锁定保证线程安全
     */
    private Lock getLockForKey(String key) {
        Lock lock = lockCache.getIfPresent(key);
        if (lock == null) {
            synchronized (this) {
                lock = lockCache.getIfPresent(key);
                if (lock == null) {
                    lock = new ReentrantLock();
                    lockCache.put(key, lock);
                }
            }
        }
        return lock;
    }

    /**
     * 生成二维码图片并保存到文件
     * @param content 二维码内容
     * @param outputFile 输出文件
     * @throws WriterException 编码异常
     * @throws IOException IO异常
     */
    private void generateQrCodeImage(String content, File outputFile) throws WriterException, IOException {
        QRCodeWriter qrCodeWriter = new QRCodeWriter();

        // 设置二维码参数
        Map<EncodeHintType, Object> hints = new HashMap<>();
        hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");
        hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.M);
        hints.put(EncodeHintType.MARGIN, 1); // 边距

        // 生成二维码矩阵
        BitMatrix bitMatrix = qrCodeWriter.encode(
                content,
                BarcodeFormat.QR_CODE,
                QR_CODE_WIDTH,
                QR_CODE_HEIGHT,
                hints
        );

        // 配置：无背景色（透明背景），黑色二维码
        MatrixToImageConfig config = new MatrixToImageConfig(
                0xFF000000,  // 前景色：黑色
                0x00FFFFFF   // 背景色：透明（ARGB，alpha通道为0）
        );

        // 转换为BufferedImage
        BufferedImage image = MatrixToImageWriter.toBufferedImage(bitMatrix, config);

        // 保存为JPG文件
        // 注意：JPG不支持透明，所以这里会自动将透明转为白色
        // 如果需要真正的透明背景，应该使用PNG格式
        ImageIO.write(image, "jpg", outputFile);
    }
}
