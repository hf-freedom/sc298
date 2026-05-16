package com.community.points.service;

import com.community.points.entity.CommunityResource;
import com.community.points.entity.ResourceBooking;
import com.community.points.storage.InMemoryStorage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ResourceService {

    @Autowired
    private ResidentService residentService;

    public CommunityResource createResource(String name, String type, String description, Boolean requiresPriority) {
        CommunityResource resource = new CommunityResource();
        resource.setId(InMemoryStorage.generateId("RES"));
        resource.setName(name);
        resource.setType(type);
        resource.setDescription(description);
        resource.setRequiresPriority(requiresPriority);

        InMemoryStorage.RESOURCES.put(resource.getId(), resource);
        return resource;
    }

    public List<CommunityResource> getAllResources() {
        return new ArrayList<>(InMemoryStorage.RESOURCES.values());
    }

    public ResourceBooking createBooking(String resourceId, String residentId,
                                          LocalDateTime startTime, LocalDateTime endTime) {
        CommunityResource resource = InMemoryStorage.RESOURCES.get(resourceId);
        if (resource == null) {
            throw new RuntimeException("资源不存在");
        }

        int priority = residentService.getBookingPriority(residentId);

        ResourceBooking booking = new ResourceBooking();
        booking.setId(InMemoryStorage.generateId("B"));
        booking.setResourceId(resourceId);
        booking.setResourceName(resource.getName());
        booking.setResidentId(residentId);
        booking.setResidentName(InMemoryStorage.RESIDENTS.get(residentId).getName());
        booking.setPriority(priority);
        booking.setStartTime(startTime);
        booking.setEndTime(endTime);
        booking.setStatus("PENDING");
        booking.setCreatedAt(LocalDateTime.now());

        InMemoryStorage.RESOURCE_BOOKINGS.put(booking.getId(), booking);

        processBookings(resourceId);

        return booking;
    }

    private void processBookings(String resourceId) {
        List<ResourceBooking> pendingBookings = InMemoryStorage.RESOURCE_BOOKINGS.values().stream()
                .filter(b -> b.getResourceId().equals(resourceId) && "PENDING".equals(b.getStatus()))
                .sorted(Comparator.comparingInt(ResourceBooking::getPriority).reversed()
                        .thenComparing(ResourceBooking::getCreatedAt))
                .collect(Collectors.toList());

        if (!pendingBookings.isEmpty()) {
            ResourceBooking highestPriority = pendingBookings.get(0);
            highestPriority.setStatus("CONFIRMED");
            System.out.println("预约确认: " + highestPriority.getResidentName() +
                    " (优先级:" + highestPriority.getPriority() + ") 预约 " + highestPriority.getResourceName());
        }
    }

    public List<ResourceBooking> getAllBookings() {
        return new ArrayList<>(InMemoryStorage.RESOURCE_BOOKINGS.values());
    }

    public List<ResourceBooking> getResourceBookings(String resourceId) {
        return InMemoryStorage.RESOURCE_BOOKINGS.values().stream()
                .filter(b -> b.getResourceId().equals(resourceId))
                .collect(Collectors.toList());
    }
}
