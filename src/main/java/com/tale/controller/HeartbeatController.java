package com.tale.controller;

import com.blade.ioc.annotation.Inject;
import com.blade.mvc.annotation.*;
import com.blade.mvc.http.Request;
import com.blade.mvc.http.Response;
import com.blade.mvc.ui.RestResponse;
import com.tale.service.HeartbeatService;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;

/**
 * 心跳控制器
 * 提供心跳检测接口
 *
 * @author tale
 */
@Path
@Slf4j
public class HeartbeatController extends BaseController {

    @Inject
    private HeartbeatService heartbeatService;

    /**
     * 心跳检测接口
     * GET /heartbeat
     */
    @GetRoute(value = {"heartbeat", "heartbeat.html"})
    public void heartbeat(Response response) {
        try {
            Map<String, Object> stats = heartbeatService.getStats();
            long uptime = (long) stats.get("uptime");
            
            String heartbeatInfo = String.format(
                "{\"status\":\"ok\",\"count\":%d,\"uptime\":%d,\"timestamp\":%d}",
                stats.get("count"),
                uptime,
                System.currentTimeMillis()
            );
            
            response.json(heartbeatInfo);
        } catch (Exception e) {
            log.error("心跳检测失败", e);
            response.json("{\"status\":\"error\",\"message\":\"heartbeat failed\"}");
        }
    }

    /**
     * 心跳统计信息接口
     * GET /heartbeat/stats
     */
    @GetRoute(value = "heartbeat/stats")
    @JSON
    public RestResponse stats() {
        try {
            Map<String, Object> stats = heartbeatService.getStats();
            return RestResponse.ok(stats);
        } catch (Exception e) {
            log.error("获取心跳统计失败", e);
            return RestResponse.fail("获取统计信息失败");
        }
    }

    /**
     * 启动心跳服务
     * POST /heartbeat/start
     */
    @PostRoute(value = "heartbeat/start")
    @JSON
    public RestResponse start() {
        try {
            if (heartbeatService.isRunning()) {
                return RestResponse.fail("心跳服务已经在运行中");
            }
            heartbeatService.start();
            return RestResponse.ok("心跳服务已启动");
        } catch (Exception e) {
            log.error("启动心跳服务失败", e);
            return RestResponse.fail("启动心跳服务失败: " + e.getMessage());
        }
    }

    /**
     * 停止心跳服务
     * POST /heartbeat/stop
     */
    @PostRoute(value = "heartbeat/stop")
    @JSON
    public RestResponse stop() {
        try {
            if (!heartbeatService.isRunning()) {
                return RestResponse.fail("心跳服务未运行");
            }
            heartbeatService.stop();
            return RestResponse.ok("心跳服务已停止");
        } catch (Exception e) {
            log.error("停止心跳服务失败", e);
            return RestResponse.fail("停止心跳服务失败: " + e.getMessage());
        }
    }
}