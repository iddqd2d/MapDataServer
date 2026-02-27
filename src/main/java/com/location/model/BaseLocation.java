package com.location.model;

import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;
import lombok.Setter;
import org.locationtech.jts.geom.Point;

import java.time.Instant;

@MappedSuperclass
@Getter
@Setter
public abstract class BaseLocation {

    private String refId;

    @Enumerated(EnumType.STRING)
    private LocationType type;

    @Column(columnDefinition = "geometry(POINT, 4326)")
    private Point position;

    @Column(columnDefinition = "timestamp default now()")
    private Instant createDate;

    private Character isActive = 'Y';
}