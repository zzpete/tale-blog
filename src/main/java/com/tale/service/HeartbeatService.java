package com.tale.service;

import com.blade.ioc.annotation.Bean;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 心跳服务
 * 用于监控应用状态，定时执行心跳检查
 *
 * @author tale
 */
@Bean
@Slf4j
public class HeartbeatService {

    private static final long DEFAULT_INTERVAL = 30; // 默认心跳间隔30秒
    
    private ScheduledExecutorService scheduler;
    private final AtomicInteger heartbeatCount = new AtomicInteger(0);
    private long startTime;
    private boolean running = false;
    
    /**
     * 启动心跳服务
     */
    public void start() {
        start(DEFAULT_INTERVAL, TimeUnit.SECONDS);
    }
    
    /**
     * 启动心跳服务
     * @param interval 心跳间隔
     * @param unit 时间单位
     */
    public void start(long interval, TimeUnit unit) {
        if (running) {
            log.warn("心跳服务已经在运行中");
            return;
        }
        
        scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "heartbeat-scheduler");
            t.setDaemon(true);
            return t;
        });
        
        startTime = System.currentTimeMillis();
        running = true;
        
        scheduler.scheduleAtFixedRate(() -> {
            try {
                doHeartbeat();
            } catch (Exception e) {
                log.error("心跳执行异常", e);
            }
        }, 0, interval, unit);
        
        log.info("心跳服务已启动，间隔: {} {}", interval, unit.name().toLowerCase());
    }
    
    /**
     * 执行心跳
     */
    private void doHeartbeat() {
        int count = heartbeatCount.incrementAndGet();
        long uptime = System.currentTimeMillis() - startTime;
        
        log.debug("心跳 #{} 执行中，运行时间: {}", count, formatUptime(uptime));
        
        // 这里可以添加自定义的心跳检查逻辑
        // 例如：检查数据库连接、检查缓存、检查外部服务等
    }
    
    /**
     * 停止心跳服务
     */
    public void stop() {
        if (!running) {
            return;
        }
        
        running = false;
        if (scheduler != null && !scheduler.isShutdown()) {
            scheduler.shutdown();
            try {
                if (!scheduler.awaitTermination(5, TimeUnit.SECONDS)) {
                    scheduler.shutdownNow();
                }
            } catch (InterruptedException e) {
                scheduler.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }
        
        log.info("心跳服务已停止，累计执行 {} 次", heartbeatCount.get());
    }
    
    /**
     * 获取心跳统计信息
     */
    public Map<String, Object> getStats() {
        return Map.of(
            "count", heartbeatCount.get(),
            "uptime", System.currentTimeMillis() - startTime,
            "running", running
        );
    }
    
    /**
     * 获取心跳次数
     */
    public int getHeartbeatCount() {
        return heartbeatCount.get();
    }
    
    /**
     * 获取运行时间(毫秒)
     */
    public long getUptime() {
        return running ? System.currentTimeMillis() - startTime : 0;
    }
    
    /**
     * 是否正在运行
     */
    public boolean isRunning() {
        return running;
    }
    
    /**
     * 格式化运行时间
     */
    private String formatUptime(long millis) {
        long seconds = millis / 1000;
        long minutes = seconds / 60;
        long hours = minutes / 60;
        long days = hours / 24;
        
        if (days > 0) {
            return String.format("%d天 %d小时 %d分钟 %d秒", days, hours % 24, minutes % 60, seconds % 60);
        } else if (hours > 0) {
            return String.format("%d小时 %d分钟 %d秒", hours, minutes % 60, seconds % 60);
        } else if (minutes > 0) {
            return String.format("%d分钟 %d秒", minutes, seconds % 60);
        } else {
            return String.format("%d秒", seconds);
        }
    }
}