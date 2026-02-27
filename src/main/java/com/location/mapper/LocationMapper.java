package com.location.mapper;

import com.location.model.Location;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.geom.PrecisionModel;
import org.springframework.stereotype.Component;

@Component
public class LocationMapper {

    private final GeometryFactory geometryFactory =
            new GeometryFactory(new PrecisionModel(), 4326);

    public Location toEntity(com.location.mapper.dto.LocationDTO dto) {
        Point point = geometryFactory.createPoint(new Coordinate(dto.lon(), dto.lat()));
        Location location = new Location();
        location.setRefId(dto.refId());
        location.setType(dto.type());
        location.setPosition(point);
        location.setIsActive(dto.isActive() ? 'Y' : 'N');
        return location;
    }
}