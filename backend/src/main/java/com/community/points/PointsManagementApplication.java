package com.community.points;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.web.bind.annotation.CrossOrigin;

@SpringBootApplication
@EnableScheduling
@CrossOrigin(origins = "http://localhost:3003")
public class PointsManagementApplication {

    public static void main(String[] args) {
        SpringApplication.run(PointsManagementApplication.class, args);
        System.out.println("========================================");
        System.out.println("社区积分治理系统后端启动成功！");
        System.out.println("访问地址: http://localhost:8003");
        System.out.println("========================================");
    }
}
