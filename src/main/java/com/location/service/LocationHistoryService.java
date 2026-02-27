package com.location.service;

import com.location.model.Location;
import com.location.model.LocationHistory;
import com.location.repository.LocationHistoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LocationHistoryService {
    private final LocationHistoryRepository historyRepository;

    public void addLocationHistory(Location location) {
        LocationHistory history = new LocationHistory();
        history.setLocationId(location.getId());
        history.setType(location.getType());
        history.setPosition(location.getPosition());
        history.setIsActive(location.getIsActive());
        historyRepository.save(history);
    }
}
