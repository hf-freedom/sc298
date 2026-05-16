package com.community.points.controller;

import com.community.points.common.Result;
import com.community.points.entity.AuditItem;
import com.community.points.entity.Appeal;
import com.community.points.service.AuditService;
import com.community.points.service.PointsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.community.points.storage.InMemoryStorage;

@RestController
@RequestMapping("/api/audit")
@CrossOrigin(origins = "http://localhost:3003")
public class AuditController {

    @Autowired
    private AuditService auditService;

    @Autowired
    private PointsService pointsService;

    @GetMapping
    public Result<List<AuditItem>> getAllAuditItems() {
        return Result.success(auditService.getAllAuditItems());
    }

    @PutMapping("/{auditId}")
    public Result<AuditItem> processAudit(@PathVariable String auditId, @RequestBody Map<String, Object> request) {
        AuditItem auditItem = auditService.processAudit(
                auditId,
                (Boolean) request.get("approved"),
                (String) request.get("auditor"),
                (String) request.get("auditRemark")
        );
        return Result.success(auditItem);
    }

    @PostMapping("/appeals")
    public Result<Appeal> createAppeal(@RequestBody Map<String, String> request) {
        Appeal appeal = pointsService.createAppeal(
                request.get("residentId"),
                request.get("recordId"),
                request.get("reason")
        );
        return Result.success(appeal);
    }

    @PutMapping("/appeals/{appealId}")
    public Result<Appeal> processAppeal(@PathVariable String appealId, @RequestBody Map<String, Object> request) {
        Appeal appeal = pointsService.processAppeal(
                appealId,
                (Boolean) request.get("approved"),
                (String) request.get("auditor"),
                (String) request.get("auditRemark")
        );
        return Result.success(appeal);
    }

    @GetMapping("/appeals")
    public Result<List<Appeal>> getAllAppeals() {
        return Result.success(new ArrayList<>(InMemoryStorage.APPEALS.values()));
    }
}
