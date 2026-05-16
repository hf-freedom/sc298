package com.community.points.controller;

import com.community.points.common.Result;
import com.community.points.entity.CommunityResource;
import com.community.points.entity.ResourceBooking;
import com.community.points.service.ResourceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/resources")
@CrossOrigin(origins = "http://localhost:3003")
public class ResourceController {

    @Autowired
    private ResourceService resourceService;

    @PostMapping
    public Result<CommunityResource> createResource(@RequestBody Map<String, Object> request) {
        CommunityResource resource = resourceService.createResource(
                (String) request.get("name"),
                (String) request.get("type"),
                (String) request.get("description"),
                (Boolean) request.get("requiresPriority")
        );
        return Result.success(resource);
    }

    @GetMapping
    public Result<List<CommunityResource>> getAllResources() {
        return Result.success(resourceService.getAllResources());
    }

    @PostMapping("/bookings")
    public Result<ResourceBooking> createBooking(@RequestBody Map<String, Object> request) {
        ResourceBooking booking = resourceService.createBooking(
                (String) request.get("resourceId"),
                (String) request.get("residentId"),
                LocalDateTime.parse((String) request.get("startTime")),
                LocalDateTime.parse((String) request.get("endTime"))
        );
        return Result.success(booking);
    }

    @GetMapping("/bookings")
    public Result<List<ResourceBooking>> getAllBookings() {
        return Result.success(resourceService.getAllBookings());
    }
}
