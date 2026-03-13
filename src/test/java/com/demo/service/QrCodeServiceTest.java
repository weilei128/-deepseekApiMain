package com.demo.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 二维码生成服务测试类
 * 测试功能正确性和线程安全性
 */
@SpringBootTest
class QrCodeServiceTest {

    @Autowired
    private QrCodeService qrCodeService;

    /**
     * 测试基本功能：正常生成二维码
     */
    @Test
    void testGenerateQrCode_NormalCase() {
        String result = qrCodeService.generateQrCode("测试公司", "张三");
        System.out.println(result);
        assertTrue(result.startsWith("成功"));
    }

    /**
     * 测试非法字符过滤
     */
    @Test
    void testGenerateQrCode_IllegalChars() {
        // 包含Windows非法字符的单位名
        String company = "测试\\公司:名称*?";
        String result = qrCodeService.generateQrCode(company, "张三");
        System.out.println(result);
        assertTrue(result.startsWith("成功"));
    }

    /**
     * 测试文件名过长的情况
     */
    @Test
    void testGenerateQrCode_FileNameTooLong() {
        // 创建一个很长的单位名
        StringBuilder longCompany = new StringBuilder();
        for (int i = 0; i < 100; i++) {
            longCompany.append("a");
        }
        String result = qrCodeService.generateQrCode(longCompany.toString(), "张三");
        System.out.println(result);
        assertTrue(result.startsWith("错误：文件名长度超过100字符限制"));
    }

    /**
     * 测试空参数
     */
    @Test
    void testGenerateQrCode_EmptyParams() {
        String result1 = qrCodeService.generateQrCode("", "张三");
        assertTrue(result1.startsWith("错误：用户单位不能为空"));

        String result2 = qrCodeService.generateQrCode("测试公司", "");
        assertTrue(result2.startsWith("错误：用户名不能为空"));
    }

    /**
     * 测试并发场景：30个线程同时调用，其中10个是同一单位同一用户
     * 验证线程安全性和并发控制
     */
    @Test
    void testGenerateQrCode_Concurrent() throws InterruptedException {
        int totalThreads = 30;
        int sameUserThreads = 10;
        ExecutorService executorService = Executors.newFixedThreadPool(totalThreads);
        CountDownLatch latch = new CountDownLatch(totalThreads);
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger errorCount = new AtomicInteger(0);

        // 10个线程调用同一单位同一用户
        for (int i = 0; i < sameUserThreads; i++) {
            executorService.submit(() -> {
                try {
                    String result = qrCodeService.generateQrCode("并发测试公司", "并发用户");
                    if (result.startsWith("成功")) {
                        successCount.incrementAndGet();
                    } else {
                        errorCount.incrementAndGet();
                        System.out.println("错误: " + result);
                    }
                } finally {
                    latch.countDown();
                }
            });
        }

        // 20个线程调用不同的单位和用户
        for (int i = 0; i < totalThreads - sameUserThreads; i++) {
            final int index = i;
            executorService.submit(() -> {
                try {
                    String result = qrCodeService.generateQrCode("公司" + index, "用户" + index);
                    if (result.startsWith("成功")) {
                        successCount.incrementAndGet();
                    } else {
                        errorCount.incrementAndGet();
                        System.out.println("错误: " + result);
                    }
                } finally {
                    latch.countDown();
                }
            });
        }

        // 等待所有线程完成
        latch.await();
        executorService.shutdown();

        System.out.println("并发测试结果：成功=" + successCount.get() + ", 失败=" + errorCount.get());

        // 所有请求都应该成功
        assertEquals(totalThreads, successCount.get());
        assertEquals(0, errorCount.get());
    }
}
