package com.community.points.controller;

import com.community.points.common.Result;
import com.community.points.entity.PointRecord;
import com.community.points.entity.Resident;
import com.community.points.service.PointsService;
import com.community.points.service.ResidentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/residents")
@CrossOrigin(origins = "http://localhost:3003")
public class ResidentController {

    @Autowired
    private ResidentService residentService;

    @Autowired
    private PointsService pointsService;

    @PostMapping
    public Result<Resident> createResident(@RequestBody Map<String, String> request) {
        Resident resident = residentService.createResident(
                request.get("name"),
                request.get("phone"),
                request.get("address")
        );
        return Result.success(resident);
    }

    @GetMapping("/{id}")
    public Result<Resident> getResident(@PathVariable String id) {
        return Result.success(residentService.getResident(id));
    }

    @GetMapping
    public Result<List<Resident>> getAllResidents() {
        return Result.success(residentService.getAllResidents());
    }

    @PutMapping("/{id}")
    public Result<Resident> updateResident(@PathVariable String id, @RequestBody Map<String, String> request) {
        Resident resident = residentService.updateResident(
                id,
                request.get("name"),
                request.get("phone"),
                request.get("address")
        );
        return Result.success(resident);
    }

    @GetMapping("/{id}/records")
    public Result<List<PointRecord>> getResidentRecords(@PathVariable String id) {
        return Result.success(pointsService.getResidentRecords(id));
    }

    @PostMapping("/{id}/add-points")
    public Result<PointRecord> addPoints(@PathVariable String id, @RequestBody Map<String, Object> request) {
        String type = (String) request.get("type");
        String reason = (String) request.get("reason");
        Integer points = (Integer) request.get("points");
        if (points == null) {
            points = Integer.valueOf(request.get("points").toString());
        }
        return Result.success(pointsService.addPoints(id, type, reason, points));
    }

    @PostMapping("/{id}/deduct-points")
    public Result<PointRecord> deductPoints(@PathVariable String id, @RequestBody Map<String, Object> request) {
        String type = (String) request.get("type");
        String reason = (String) request.get("reason");
        Integer points = (Integer) request.get("points");
        if (points == null) {
            points = Integer.valueOf(request.get("points").toString());
        }
        return Result.success(pointsService.deductPoints(id, type, reason, points));
    }
}
