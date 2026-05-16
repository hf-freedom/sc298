package com.community.points.service;

import com.community.points.entity.AuditItem;
import com.community.points.storage.InMemoryStorage;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class AuditService {

    public AuditItem processAudit(String auditId, Boolean approved, String auditor, String auditRemark) {
        AuditItem auditItem = InMemoryStorage.AUDIT_ITEMS.get(auditId);
        if (auditItem == null) {
            throw new RuntimeException("审核项不存在");
        }

        auditItem.setStatus(approved ? "APPROVED" : "REJECTED");
        auditItem.setAuditor(auditor);
        auditItem.setAuditRemark(auditRemark);
        auditItem.setAuditedAt(LocalDateTime.now());

        return auditItem;
    }

    public List<AuditItem> getAllAuditItems() {
        return new ArrayList<>(InMemoryStorage.AUDIT_ITEMS.values());
    }

    public AuditItem getAuditItem(String id) {
        return InMemoryStorage.AUDIT_ITEMS.get(id);
    }
}
