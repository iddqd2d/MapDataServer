package com.location.service;

import com.location.mapper.dto.LocationDTO;
import com.location.model.Location;
import com.location.repository.LocationRepository;
import com.location.mapper.LocationMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class LocationService {
    private static double RADIUS_METERS = 100.0;

    private final LocationRepository locationRepository;
    private final LocationMapper locationMapper;
    private final LocationHistoryService locationHistoryService;

    public void addLocations(LocationDTO dto) {
        if (dto == null || dto.type() == null) return;
        Location existing = locationRepository.findNearestByTypeAndPositionWithinRadius(dto.type(), dto.lat(), dto.lon(), RADIUS_METERS);
        if (existing == null) {
            Location location = locationMapper.toEntity(dto);
            locationRepository.save(location);
//            locationHistoryService.addLocationHistory(location);
        } else {
            Character newStatus = dto.isActive() ? 'Y' : 'N';
            Character oldStatus = existing.getIsActive();

            if (!newStatus.equals(oldStatus)) {
                existing.setIsActive(newStatus);
                locationRepository.save(existing);
//                locationHistoryService.addLocationHistory(existing);
            }
        }
    }

    public void addLocations(List<com.location.mapper.dto.LocationDTO> dtoList) {
        if (dtoList == null || dtoList.isEmpty()) {
            return;
        }
        for (com.location.mapper.dto.LocationDTO dto : dtoList) {
            addLocations(dto);
        }
    }
}