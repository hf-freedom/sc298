package com.community.points.service;

import com.community.points.entity.*;
import com.community.points.storage.InMemoryStorage;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class PointsService {

    private static final int ABNORMAL_THRESHOLD = 1000;
    private static final int EXPIRE_MONTHS = 12;

    public PointRecord addPoints(String residentId, String type, String reason, Integer points) {
        Resident resident = InMemoryStorage.RESIDENTS.get(residentId);
        if (resident == null) {
            throw new RuntimeException("居民不存在");
        }

        PointRecord record = new PointRecord();
        record.setId(InMemoryStorage.generateId("PR"));
        record.setResidentId(residentId);
        record.setResidentName(resident.getName());
        record.setType(type);
        record.setReason(reason);
        record.setPoints(points);
        record.setStatus("COMPLETED");
        record.setCreatedAt(LocalDateTime.now());
        record.setExpireAt(LocalDateTime.now().plusMonths(EXPIRE_MONTHS));
        record.setIsExpired(false);

        InMemoryStorage.POINT_RECORDS.put(record.getId(), record);

        int oldTotal = resident.getTotalPoints();
        String oldLevel = resident.getLevel();

        resident.setTotalPoints(resident.getTotalPoints() + points);
        resident.setAvailablePoints(resident.getAvailablePoints() + points);
        resident.setUpdatedAt(LocalDateTime.now());

        updateResidentLevel(resident, oldTotal, oldLevel);

        if (points >= ABNORMAL_THRESHOLD) {
            createAuditItem(resident, record);
        }

        resident.getPointRecords().add(record);
        updateRanks();

        return record;
    }

    public PointRecord deductPoints(String residentId, String type, String reason, Integer points) {
        Resident resident = InMemoryStorage.RESIDENTS.get(residentId);
        if (resident == null) {
            throw new RuntimeException("居民不存在");
        }

        if (resident.getAvailablePoints() < points) {
            throw new RuntimeException("可用积分不足");
        }

        PointRecord record = new PointRecord();
        record.setId(InMemoryStorage.generateId("PR"));
        record.setResidentId(residentId);
        record.setResidentName(resident.getName());
        record.setType(type);
        record.setReason(reason);
        record.setPoints(-points);
        record.setStatus("COMPLETED");
        record.setCreatedAt(LocalDateTime.now());
        record.setIsExpired(false);

        InMemoryStorage.POINT_RECORDS.put(record.getId(), record);

        int oldTotal = resident.getTotalPoints();
        String oldLevel = resident.getLevel();

        resident.setTotalPoints(resident.getTotalPoints() - points);
        resident.setAvailablePoints(resident.getAvailablePoints() - points);
        resident.setUpdatedAt(LocalDateTime.now());

        updateResidentLevel(resident, oldTotal, oldLevel);

        resident.getPointRecords().add(record);
        updateRanks();

        return record;
    }

    private void updateResidentLevel(Resident resident, int oldTotal, String oldLevel) {
        LevelConfig newLevelConfig = calculateLevel(resident.getTotalPoints());

        if (!newLevelConfig.getLevel().equals(oldLevel)) {
            resident.setLevel(newLevelConfig.getLevel());
            resident.setPrivileges(new ArrayList<>(newLevelConfig.getPrivileges()));

            System.out.println("居民 " + resident.getName() + " 等级变化: " + oldLevel + " -> " + newLevelConfig.getLevel());
            System.out.println("权益已同步调整: " + newLevelConfig.getPrivileges());
        }
    }

    private LevelConfig calculateLevel(int totalPoints) {
        for (LevelConfig config : InMemoryStorage.LEVEL_CONFIGS.values()) {
            if (totalPoints >= config.getMinPoints() && totalPoints <= config.getMaxPoints()) {
                return config;
            }
        }
        return InMemoryStorage.LEVEL_CONFIGS.get("BRONZE");
    }

    private void createAuditItem(Resident resident, PointRecord record) {
        AuditItem auditItem = new AuditItem();
        auditItem.setId(InMemoryStorage.generateId("AU"));
        auditItem.setResidentId(resident.getId());
        auditItem.setResidentName(resident.getName());
        auditItem.setRecordId(record.getId());
        auditItem.setPoints(record.getPoints());
        auditItem.setReason("积分异常增长: " + record.getPoints() + "分");
        auditItem.setStatus("PENDING");
        auditItem.setCreatedAt(LocalDateTime.now());
        InMemoryStorage.AUDIT_ITEMS.put(auditItem.getId(), auditItem);
    }

    public void updateRanks() {
        List<Resident> sortedResidents = InMemoryStorage.RESIDENTS.values().stream()
                .sorted((a, b) -> b.getTotalPoints().compareTo(a.getTotalPoints()))
                .collect(Collectors.toList());

        for (int i = 0; i < sortedResidents.size(); i++) {
            sortedResidents.get(i).setRank(i + 1);
        }
    }

    public void checkExpiredPoints() {
        LocalDateTime now = LocalDateTime.now();
        for (PointRecord record : InMemoryStorage.POINT_RECORDS.values()) {
            if (record.getExpireAt() != null && !record.getIsExpired() && record.getExpireAt().isBefore(now)) {
                record.setIsExpired(true);
                Resident resident = InMemoryStorage.RESIDENTS.get(record.getResidentId());
                if (resident != null && record.getPoints() > 0) {
                    resident.setAvailablePoints(resident.getAvailablePoints() - record.getPoints());
                    System.out.println("积分过期: 居民 " + resident.getName() + " 扣除 " + record.getPoints() + "分");
                }
            }
        }
    }

    public Appeal createAppeal(String residentId, String recordId, String reason) {
        PointRecord record = InMemoryStorage.POINT_RECORDS.get(recordId);
        if (record == null) {
            throw new RuntimeException("积分记录不存在");
        }

        Resident resident = InMemoryStorage.RESIDENTS.get(residentId);
        if (resident == null) {
            throw new RuntimeException("居民不存在");
        }

        Appeal appeal = new Appeal();
        appeal.setId(InMemoryStorage.generateId("AP"));
        appeal.setResidentId(residentId);
        appeal.setResidentName(resident.getName());
        appeal.setRecordId(recordId);
        appeal.setDeductedPoints(Math.abs(record.getPoints()));
        appeal.setReason(reason);
        appeal.setStatus("PENDING");
        appeal.setCreatedAt(LocalDateTime.now());
        InMemoryStorage.APPEALS.put(appeal.getId(), appeal);

        return appeal;
    }

    public Appeal processAppeal(String appealId, Boolean approved, String auditor, String auditRemark) {
        Appeal appeal = InMemoryStorage.APPEALS.get(appealId);
        if (appeal == null) {
            throw new RuntimeException("申诉不存在");
        }

        appeal.setStatus(approved ? "APPROVED" : "REJECTED");
        appeal.setAuditor(auditor);
        appeal.setAuditRemark(auditRemark);
        appeal.setAuditedAt(LocalDateTime.now());

        if (approved) {
            Resident resident = InMemoryStorage.RESIDENTS.get(appeal.getResidentId());
            if (resident != null) {
                int oldTotal = resident.getTotalPoints();
                String oldLevel = resident.getLevel();

                resident.setTotalPoints(resident.getTotalPoints() + appeal.getDeductedPoints());
                resident.setAvailablePoints(resident.getAvailablePoints() + appeal.getDeductedPoints());
                resident.setUpdatedAt(LocalDateTime.now());

                updateResidentLevel(resident, oldTotal, oldLevel);
                updateRanks();

                System.out.println("申诉成功: 居民 " + resident.getName() + " 恢复 " + appeal.getDeductedPoints() + "分");
            }
        }

        return appeal;
    }

    public List<PointRecord> getResidentRecords(String residentId) {
        return InMemoryStorage.POINT_RECORDS.values().stream()
                .filter(r -> r.getResidentId().equals(residentId))
                .sorted((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt()))
                .collect(Collectors.toList());
    }

    public List<LevelConfig> getAllLevelConfigs() {
        return new ArrayList<>(InMemoryStorage.LEVEL_CONFIGS.values());
    }
}
