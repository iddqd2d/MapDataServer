package com.location.mapper.dto;


import com.location.model.LocationType;

public record LocationDTO(
        String refId,
        LocationType type,
        double lat,
        double lon,
        boolean isActive
) {
}