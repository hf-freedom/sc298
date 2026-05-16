package com.community.points.service;

import com.community.points.entity.Resident;
import com.community.points.storage.InMemoryStorage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ResidentService {

    @Autowired
    private PointsService pointsService;

    public Resident createResident(String name, String phone, String address) {
        Resident resident = new Resident();
        resident.setId(InMemoryStorage.generateId("R"));
        resident.setName(name);
        resident.setPhone(phone);
        resident.setAddress(address);
        resident.setTotalPoints(0);
        resident.setAvailablePoints(0);
        resident.setLevel("BRONZE");
        resident.setRank(InMemoryStorage.RESIDENTS.size() + 1);
        resident.setCreatedAt(LocalDateTime.now());
        resident.setUpdatedAt(LocalDateTime.now());
        resident.setPrivileges(new ArrayList<>(InMemoryStorage.LEVEL_CONFIGS.get("BRONZE").getPrivileges()));
        resident.setPointRecords(new ArrayList<>());

        InMemoryStorage.RESIDENTS.put(resident.getId(), resident);
        pointsService.updateRanks();

        return resident;
    }

    public Resident getResident(String id) {
        return InMemoryStorage.RESIDENTS.get(id);
    }

    public List<Resident> getAllResidents() {
        return InMemoryStorage.RESIDENTS.values().stream()
                .sorted(Comparator.comparingInt(Resident::getRank))
                .collect(Collectors.toList());
    }

    public Resident updateResident(String id, String name, String phone, String address) {
        Resident resident = InMemoryStorage.RESIDENTS.get(id);
        if (resident == null) {
            throw new RuntimeException("居民不存在");
        }

        if (name != null) resident.setName(name);
        if (phone != null) resident.setPhone(phone);
        if (address != null) resident.setAddress(address);
        resident.setUpdatedAt(LocalDateTime.now());

        return resident;
    }

    public Integer getBookingPriority(String residentId) {
        Resident resident = InMemoryStorage.RESIDENTS.get(residentId);
        if (resident == null) {
            return 1;
        }
        return InMemoryStorage.LEVEL_CONFIGS.get(resident.getLevel()).getBookingPriority();
    }
}
