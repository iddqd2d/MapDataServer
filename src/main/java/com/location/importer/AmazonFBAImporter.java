package com.location.importer;

import com.location.client.PeliasClient;
import com.location.client.vo.PeliasResponse;
import com.location.mapper.dto.LocationDTO;
import com.location.model.LocationType;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.ObjectUtils;
import org.geojson.Feature;
import org.geojson.LngLatAlt;
import org.geojson.Point;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
@ConditionalOnProperty(name = "scheduler.amazon_fba.enable", havingValue = "true", matchIfMissing = false)
@RequiredArgsConstructor
public class AmazonFBAImporter extends BaseLocationImporter {
    private static final String NAME = "AmazonFBA#";

    private static final String URL = "https://amzprep.com/fba-locations/";

    private final PeliasClient peliasClient;

    @Override
    public void runImport() throws Exception {
        List<LocationDTO> result = new ArrayList<>();

        Document doc = Jsoup.connect(URL).userAgent(USER_AGENT).referrer("https://www.google.com").get();
        Elements rows = doc.select("tr[class^=row-]");
        for (Element row : rows) {
            String code = safeText(row.selectFirst("td.column-2"));
            String address = safeText(row.selectFirst("td.column-4"));
            if (ObjectUtils.anyNull(code, address)) continue;

            PeliasResponse search = peliasClient.search(address, "CA,US");
            if (search == null || search.features() == null || search.features().isEmpty()) continue;

            Feature feature = search.features().getFirst();
            if (!(feature.getGeometry() instanceof Point point)) continue;

            LngLatAlt coords = point.getCoordinates();
            LocationDTO dto = new LocationDTO(
                    NAME + code,
                    LocationType.AMAZON_FBA,
                    coords.getLatitude(),
                    coords.getLongitude(),
                    true);
            result.add(dto);
        }
        locationService.addLocations(result);
    }
}
