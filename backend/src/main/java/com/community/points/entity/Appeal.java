package com.community.points.entity;

import java.time.LocalDateTime;

public class Appeal {
    private String id;
    private String residentId;
    private String residentName;
    private String recordId;
    private Integer deductedPoints;
    private String reason;
    private String status;
    private String auditor;
    private String auditRemark;
    private LocalDateTime createdAt;
    private LocalDateTime auditedAt;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getResidentId() { return residentId; }
    public void setResidentId(String residentId) { this.residentId = residentId; }
    public String getResidentName() { return residentName; }
    public void setResidentName(String residentName) { this.residentName = residentName; }
    public String getRecordId() { return recordId; }
    public void setRecordId(String recordId) { this.recordId = recordId; }
    public Integer getDeductedPoints() { return deductedPoints; }
    public void setDeductedPoints(Integer deductedPoints) { this.deductedPoints = deductedPoints; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getAuditor() { return auditor; }
    public void setAuditor(String auditor) { this.auditor = auditor; }
    public String getAuditRemark() { return auditRemark; }
    public void setAuditRemark(String auditRemark) { this.auditRemark = auditRemark; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getAuditedAt() { return auditedAt; }
    public void setAuditedAt(LocalDateTime auditedAt) { this.auditedAt = auditedAt; }
}
