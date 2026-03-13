package com.demo.controller;

import com.demo.dto.QrCodeRequestDTO;
import com.demo.dto.QrCodeResponseDTO;
import com.demo.util.FileNameUtil;
import com.demo.util.QrCodeGenerator;
import com.demo.util.SnowflakeIdGenerator;
import com.google.common.util.concurrent.RateLimiter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import javax.annotation.PostConstruct;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;

/**
 * 二维码生成控制器
 */
@RestController
@RequestMapping("/api/qrcode")
public class QrCodeController {

    private static final Logger logger = LoggerFactory.getLogger(QrCodeController.class);

    // 默认保存路径
    private static final String DEFAULT_SAVE_PATH = "D:\\picture";

    // 二维码尺寸
    private static final int QR_WIDTH = 300;
    private static final int QR_HEIGHT = 300;

    // 并发控制：支持30人同时调用
    private Semaphore semaphore;

    // 线程池，用于处理并发请求
    private ExecutorService executorService;

    // 同一单位+用户名的并发锁管理
    private final ConcurrentHashMap<String, ReentrantLock> userLocks = new ConcurrentHashMap<>();

    // 限流器，防止突发流量
    private RateLimiter rateLimiter;

    @PostConstruct
    public void init() {
        // 初始化信号量，允许30个并发
        semaphore = new Semaphore(30);

        // 初始化线程池
        executorService = new ThreadPoolExecutor(
                10,                      // 核心线程数
                30,                      // 最大线程数
                60L,                     // 空闲线程存活时间
                TimeUnit.SECONDS,        // 时间单位
                new LinkedBlockingQueue<>(100), // 任务队列
                new ThreadFactory() {
                    private int count = 0;
                    @Override
                    public Thread newThread(Runnable r) {
                        return new Thread(r, "qrcode-thread-" + (++count));
                    }
                },
                new ThreadPoolExecutor.CallerRunsPolicy() // 拒绝策略
        );

        // 初始化限流器，每秒允许50个请求
        rateLimiter = RateLimiter.create(50.0);

        // 确保保存目录存在
        File saveDir = new File(DEFAULT_SAVE_PATH);
        if (!saveDir.exists()) {
            saveDir.mkdirs();
        }

        logger.info("二维码生成控制器初始化完成，支持最大并发数: 30");
    }

    /**
     * 生成二维码
     * @param requestDTO 请求参数
     * @return 响应结果
     */
    @PostMapping("/generate")
    public QrCodeResponseDTO generateQrCode(@RequestBody QrCodeRequestDTO requestDTO) {
        // 限流控制
        if (!rateLimiter.tryAcquire()) {
            logger.warn("请求过于频繁，请稍后重试");
            return QrCodeResponseDTO.fail("请求过于频繁，请稍后重试");
        }

        // 参数校验
        if (requestDTO == null) {
            return QrCodeResponseDTO.fail("请求参数不能为空");
        }

        String userUnit = requestDTO.getUserUnit();
        String username = requestDTO.getUsername();

        // 校验参数
        try {
            validateParams(userUnit, username);
        } catch (IllegalArgumentException e) {
            logger.warn("参数校验失败: {}", e.getMessage());
            return QrCodeResponseDTO.fail(e.getMessage());
        }

        // 获取或创建用户锁（基于用户单位+用户名）
        String lockKey = userUnit + "-" + username;
        ReentrantLock userLock = userLocks.computeIfAbsent(lockKey, k -> new ReentrantLock());

        // 尝试获取信号量（控制总并发数）
        boolean acquired = false;
        try {
            acquired = semaphore.tryAcquire(10, TimeUnit.SECONDS);
            if (!acquired) {
                logger.warn("系统繁忙，当前并发请求过多");
                return QrCodeResponseDTO.fail("系统繁忙，请稍后重试");
            }

            // 获取用户锁（确保同一单位+用户名的并发安全）
            userLock.lock();

            try {
                return generateQrCodeInternal(userUnit, username);
            } finally {
                userLock.unlock();
            }

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.error("生成二维码时被中断", e);
            return QrCodeResponseDTO.fail("生成二维码失败，请稍后重试");
        } finally {
            if (acquired) {
                semaphore.release();
            }
        }
    }

    /**
     * 内部生成二维码方法
     */
    private QrCodeResponseDTO generateQrCodeInternal(String userUnit, String username) {
        try {
            // 生成雪花算法ID
            long snowflakeId = SnowflakeIdGenerator.getInstance().nextId();

            // 生成文件名（使用雪花ID确保并发时文件名唯一）
            String fileName = FileNameUtil.generateUniqueFileName(userUnit, username, snowflakeId);

            // 生成临时文件路径
            String tempFilePath = DEFAULT_SAVE_PATH + File.separator + "temp_" + fileName;

            // 生成二维码到临时文件
            String qrContent = QrCodeGenerator.generateQrContent(userUnit, username, snowflakeId);
            QrCodeGenerator.generateQrCodeWithFileName(
                    userUnit, username, snowflakeId, "temp_" + fileName,
                    QR_WIDTH, QR_HEIGHT, DEFAULT_SAVE_PATH
            );

            // 最终文件名（不包含雪花ID，符合用户要求：用户单位-用户名.jpg）
            String finalFileName = FileNameUtil.generateValidFileName(userUnit, username);
            String finalFilePath = DEFAULT_SAVE_PATH + File.separator + finalFileName;

            // 原子性移动文件（覆盖同名文件）
            Path tempPath = Paths.get(tempFilePath);
            Path finalPath = Paths.get(finalFilePath);

            try {
                Files.move(tempPath, finalPath, StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException e) {
                // 如果移动失败，尝试直接复制后删除
                Files.copy(tempPath, finalPath, StandardCopyOption.REPLACE_EXISTING);
                Files.deleteIfExists(tempPath);
            }

            logger.info("二维码生成成功: 单位={}, 用户={}, 文件={}, ID={}",
                    userUnit, username, finalFilePath, snowflakeId);

            return QrCodeResponseDTO.success(finalFilePath, snowflakeId);

        } catch (IllegalArgumentException e) {
            logger.warn("生成二维码参数错误: {}", e.getMessage());
            return QrCodeResponseDTO.fail(e.getMessage());
        } catch (Exception e) {
            logger.error("生成二维码失败", e);
            return QrCodeResponseDTO.fail("生成二维码失败: " + e.getMessage());
        }
    }

    /**
     * 校验参数
     */
    private void validateParams(String userUnit, String username) {
        if (userUnit == null || userUnit.trim().isEmpty()) {
            throw new IllegalArgumentException("用户单位不能为空");
        }
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("用户名不能为空");
        }

        // 去除前后空格
        userUnit = userUnit.trim();
        username = username.trim();

        // 校验长度（单个字段不超过50字符）
        if (userUnit.length() > 50) {
            throw new IllegalArgumentException("用户单位长度不能超过50字符");
        }
        if (username.length() > 50) {
            throw new IllegalArgumentException("用户名长度不能超过50字符");
        }
    }

    /**
     * 获取系统状态（用于监控）
     */
    @GetMapping("/status")
    public String getStatus() {
        return "当前可用许可数: " + semaphore.availablePermits() +
               ", 队列中等待线程数: " + semaphore.getQueueLength();
    }
}
