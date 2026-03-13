package com.demo.controller;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import javax.annotation.PostConstruct;
import java.util.UUID;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicLong;


@Component
public class LogGenerator {
//    private static final Logger logger = LoggerFactory.getLogger(LogGenerator.class);
//    @Scheduled(cron = "* * * * * *")
//    public void generateLogCron() {
//        logger.info("CRON日志 - 当前时间: {}", new java.util.Date());
//    }



// 使用单独的Logger
private static final Logger batchLogger =
        LoggerFactory.getLogger("BATCH_LOGGER");

    private final ScheduledExecutorService scheduler =
            Executors.newScheduledThreadPool(4, r -> {
                Thread t = new Thread(r);
                t.setDaemon(true);
                t.setPriority(Thread.MAX_PRIORITY);
                return t;
            });

    private final AtomicLong counter = new AtomicLong(0);

    @PostConstruct
    public void startHighFrequencyLogging() {
        // 多个线程并行生成日志
        for (int i = 0; i < 4; i++) {
            scheduler.scheduleAtFixedRate(() -> {
                long start = System.currentTimeMillis();
                int logsPerBatch = 10; // 每个线程每秒10条

                StringBuilder batch = new StringBuilder(4096);
                for (int j = 0; j < logsPerBatch; j++) {
                    batch.append(counter.incrementAndGet())
                            .append("|")
                            .append("第"+j+"位")
                            .append("|")
                            .append(UUID.randomUUID().toString())
                            .append("|")
                            .append(System.nanoTime())
                            .append(";");
                    batchLogger.info(batch.toString());
                }



                long duration = System.currentTimeMillis() - start;
                if (duration > 1) {
                    System.out.println("警告：日志生成耗时 " + duration + "ms");
                }

            }, 0, 1, TimeUnit.SECONDS);  // 每秒执行
        }
    }
}
