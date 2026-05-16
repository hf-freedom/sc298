package com.community.points.entity;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Resident {
    private String id;
    private String name;
    private String phone;
    private String address;
    private Integer totalPoints;
    private Integer availablePoints;
    private String level;
    private Integer rank;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<PointRecord> pointRecords = new ArrayList<>();
    private List<String> privileges = new ArrayList<>();

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public Integer getTotalPoints() { return totalPoints; }
    public void setTotalPoints(Integer totalPoints) { this.totalPoints = totalPoints; }
    public Integer getAvailablePoints() { return availablePoints; }
    public void setAvailablePoints(Integer availablePoints) { this.availablePoints = availablePoints; }
    public String getLevel() { return level; }
    public void setLevel(String level) { this.level = level; }
    public Integer getRank() { return rank; }
    public void setRank(Integer rank) { this.rank = rank; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    public List<PointRecord> getPointRecords() { return pointRecords; }
    public void setPointRecords(List<PointRecord> pointRecords) { this.pointRecords = pointRecords; }
    public List<String> getPrivileges() { return privileges; }
    public void setPrivileges(List<String> privileges) { this.privileges = privileges; }
}
