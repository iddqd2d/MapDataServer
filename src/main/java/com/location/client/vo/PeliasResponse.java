package com.location.client.vo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import org.geojson.Feature;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record PeliasResponse(
        List<Feature> features
) {
}
