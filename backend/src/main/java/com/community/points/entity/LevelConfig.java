package com.community.points.entity;

import java.util.List;

public class LevelConfig {
    private String level;
    private String name;
    private Integer minPoints;
    private Integer maxPoints;
    private List<String> privileges;
    private Integer bookingPriority;

    public String getLevel() { return level; }
    public void setLevel(String level) { this.level = level; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Integer getMinPoints() { return minPoints; }
    public void setMinPoints(Integer minPoints) { this.minPoints = minPoints; }
    public Integer getMaxPoints() { return maxPoints; }
    public void setMaxPoints(Integer maxPoints) { this.maxPoints = maxPoints; }
    public List<String> getPrivileges() { return privileges; }
    public void setPrivileges(List<String> privileges) { this.privileges = privileges; }
    public Integer getBookingPriority() { return bookingPriority; }
    public void setBookingPriority(Integer bookingPriority) { this.bookingPriority = bookingPriority; }
}
