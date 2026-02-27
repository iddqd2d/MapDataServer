package com.location.repository;

import com.location.model.Location;
import com.location.model.LocationType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface LocationRepository extends JpaRepository<Location, Long> {

    @Query(value = """
        SELECT *
        FROM location l
        WHERE l.type = :type
          AND ST_DWithin(
                l.position::geography,
                ST_SetSRID(ST_MakePoint(:lon, :lat), 4326)::geography,
                :radiusMeters
          )
        ORDER BY ST_Distance(
                l.position::geography,
                ST_SetSRID(ST_MakePoint(:lon, :lat), 4326)::geography
        )
        LIMIT 1
        """, nativeQuery = true)
    Location findNearestByTypeAndPositionWithinRadius(
            @Param("type") LocationType type,
            @Param("lon") double lon,
            @Param("lat") double lat,
            @Param("radiusMeters") double radiusMeters
    );
}