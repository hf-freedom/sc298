package com.community.points.task;

import com.community.points.service.PointsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class ScheduledTasks {

    @Autowired
    private PointsService pointsService;

    @Scheduled(cron = "0 0 2 * * ?")
    public void checkExpiredPoints() {
        System.out.println("[" + LocalDateTime.now() + "] 开始执行积分过期检查...");
        pointsService.checkExpiredPoints();
        System.out.println("[" + LocalDateTime.now() + "] 积分过期检查完成");
    }

    @Scheduled(cron = "0 0 1 * * ?")
    public void updateRanksDaily() {
        System.out.println("[" + LocalDateTime.now() + "] 开始更新居民排名...");
        pointsService.updateRanks();
        System.out.println("[" + LocalDateTime.now() + "] 居民排名更新完成");
    }
}
