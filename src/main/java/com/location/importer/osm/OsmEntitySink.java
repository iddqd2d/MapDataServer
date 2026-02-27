package com.location.importer.osm;

import com.location.mapper.dto.LocationDTO;
import com.location.model.LocationType;
import lombok.Getter;
import org.openstreetmap.osmosis.core.container.v0_6.EntityContainer;
import org.openstreetmap.osmosis.core.domain.v0_6.Entity;
import org.openstreetmap.osmosis.core.domain.v0_6.Node;
import org.openstreetmap.osmosis.core.domain.v0_6.Tag;
import org.openstreetmap.osmosis.core.task.v0_6.Sink;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

import static java.util.Map.entry;

@Getter
public class OsmEntitySink implements Sink {
    private static final String NAME = "OSM#";

    private static final Map<String, LocationType> OSM_TAG_MAPPING = Map.ofEntries(
            entry("highway=rest_area", LocationType.REST_AREA)
    );

    private final List<LocationDTO> result = new ArrayList<>();

    @Override
    public void process(EntityContainer entityContainer) {
        Entity entity = entityContainer.getEntity();
        if (!(entity instanceof Node node)) return;

        Collection<Tag> tags = node.getTags();
        LocationType locationType = determineLocationType(tags);
        if (locationType == null) return;

        boolean locationActive = isLocationActive(tags);

        LocationDTO dto = new LocationDTO(
                NAME + node.getId(),
                locationType,
                node.getLatitude(),
                node.getLongitude(),
                locationActive);
        result.add(dto);
    }

    @Override
    public void initialize(Map<String, Object> map) {
    }

    @Override
    public void complete() {
    }

    @Override
    public void close() {
    }

    private LocationType determineLocationType(Collection<Tag> tags) {
        for (Tag tag : tags) {
            String tagString = tag.getKey() + "=" + tag.getValue();
            LocationType type = OSM_TAG_MAPPING.get(tagString);
            if (type != null) {
                return type;
            }
        }
        return null;
    }


    private boolean isLocationActive(Collection<Tag> tags) {
        // TODO:  Check if the location is open using OSM tags
        return true;
    }
}
