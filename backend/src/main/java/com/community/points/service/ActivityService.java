package com.community.points.service;

import com.community.points.entity.Activity;
import com.community.points.storage.InMemoryStorage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ActivityService {

    @Autowired
    private PointsService pointsService;

    public Activity createActivity(String name, String description, Integer pointsReward,
                                   LocalDateTime startTime, LocalDateTime endTime, Integer maxParticipants) {
        Activity activity = new Activity();
        activity.setId(InMemoryStorage.generateId("A"));
        activity.setName(name);
        activity.setDescription(description);
        activity.setPointsReward(pointsReward);
        activity.setStartTime(startTime);
        activity.setEndTime(endTime);
        activity.setStatus("ACTIVE");
        activity.setMaxParticipants(maxParticipants);
        activity.setCurrentParticipants(0);

        InMemoryStorage.ACTIVITIES.put(activity.getId(), activity);
        return activity;
    }

    public Activity getActivity(String id) {
        return InMemoryStorage.ACTIVITIES.get(id);
    }

    public List<Activity> getAllActivities() {
        return new ArrayList<>(InMemoryStorage.ACTIVITIES.values());
    }

    public void participateActivity(String activityId, String residentId) {
        Activity activity = InMemoryStorage.ACTIVITIES.get(activityId);
        if (activity == null) {
            throw new RuntimeException("活动不存在");
        }

        if (!"ACTIVE".equals(activity.getStatus())) {
            throw new RuntimeException("活动未开始或已结束");
        }

        if (activity.getCurrentParticipants() >= activity.getMaxParticipants()) {
            throw new RuntimeException("活动名额已满");
        }

        activity.setCurrentParticipants(activity.getCurrentParticipants() + 1);

        pointsService.addPoints(residentId, "ACTIVITY", "参与活动: " + activity.getName(), activity.getPointsReward());
    }

    public void participateVolunteer(String residentId, String volunteerType) {
        int points = 100;
        pointsService.addPoints(residentId, "VOLUNTEER", "志愿服务: " + volunteerType, points);
    }

    public void payFee(String residentId, String feeType) {
        int points = 50;
        pointsService.addPoints(residentId, "PAYMENT", "缴纳费用: " + feeType, points);
    }

    public void illegalParking(String residentId) {
        int points = 100;
        pointsService.deductPoints(residentId, "PENALTY", "违规停车", points);
    }

    public void complaintEstablished(String residentId, String reason) {
        int points = 200;
        pointsService.deductPoints(residentId, "COMPLAINT", "投诉成立: " + reason, points);
    }
}
