package com.community.points.controller;

import com.community.points.common.Result;
import com.community.points.entity.Activity;
import com.community.points.service.ActivityService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/activities")
@CrossOrigin(origins = "http://localhost:3003")
public class ActivityController {

    @Autowired
    private ActivityService activityService;

    @PostMapping
    public Result<Activity> createActivity(@RequestBody Map<String, Object> request) {
        Activity activity = activityService.createActivity(
                (String) request.get("name"),
                (String) request.get("description"),
                (Integer) request.get("pointsReward"),
                LocalDateTime.parse((String) request.get("startTime")),
                LocalDateTime.parse((String) request.get("endTime")),
                (Integer) request.get("maxParticipants")
        );
        return Result.success(activity);
    }

    @GetMapping
    public Result<List<Activity>> getAllActivities() {
        return Result.success(activityService.getAllActivities());
    }

    @PostMapping("/{activityId}/participate")
    public Result<Void> participateActivity(@PathVariable String activityId, @RequestBody Map<String, String> request) {
        activityService.participateActivity(activityId, request.get("residentId"));
        return Result.success();
    }

    @PostMapping("/volunteer")
    public Result<Void> participateVolunteer(@RequestBody Map<String, String> request) {
        activityService.participateVolunteer(request.get("residentId"), request.get("volunteerType"));
        return Result.success();
    }

    @PostMapping("/pay-fee")
    public Result<Void> payFee(@RequestBody Map<String, String> request) {
        activityService.payFee(request.get("residentId"), request.get("feeType"));
        return Result.success();
    }

    @PostMapping("/illegal-parking")
    public Result<Void> illegalParking(@RequestBody Map<String, String> request) {
        activityService.illegalParking(request.get("residentId"));
        return Result.success();
    }

    @PostMapping("/complaint")
    public Result<Void> complaintEstablished(@RequestBody Map<String, String> request) {
        activityService.complaintEstablished(request.get("residentId"), request.get("reason"));
        return Result.success();
    }
}
