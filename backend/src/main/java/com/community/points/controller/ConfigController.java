package com.community.points.controller;

import com.community.points.common.Result;
import com.community.points.entity.LevelConfig;
import com.community.points.service.PointsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/config")
@CrossOrigin(origins = "http://localhost:3003")
public class ConfigController {

    @Autowired
    private PointsService pointsService;

    @GetMapping("/levels")
    public Result<List<LevelConfig>> getAllLevelConfigs() {
        return Result.success(pointsService.getAllLevelConfigs());
    }
}
