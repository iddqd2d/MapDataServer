package com.location.importer.weightstation;

import com.location.importer.BaseLocationImporter;
import com.location.mapper.dto.LocationDTO;
import com.location.model.LocationType;
import lombok.RequiredArgsConstructor;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVRecord;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@Component
@ConditionalOnProperty(name = "scheduler.cat.enable", havingValue = "true", matchIfMissing = false)
@RequiredArgsConstructor
public class CatScaleImporter extends BaseLocationImporter {
    private static final String NAME = "CAT#";
    private static final String URL = "https://www.catscale.com/exl.php";
    private final WebClient webClient;

    @Override
    public void runImport() throws Exception {
        byte[] fileBytes = webClient.get()
                .uri(URL)
                .retrieve()
                .bodyToMono(byte[].class)
                .block();
        if (fileBytes != null && fileBytes.length > 0) {
            processCsv(fileBytes);
        }
    }

    private void processCsv(byte[] fileBytes) throws Exception {
        BufferedReader reader = new BufferedReader(new InputStreamReader(new java.io.ByteArrayInputStream(fileBytes), StandardCharsets.UTF_8));

        List<LocationDTO> result = new ArrayList<>();
        Iterable<CSVRecord> rows = CSVFormat.DEFAULT.withFirstRecordAsHeader().parse(reader);

        for (CSVRecord row : rows) {
            String scaleNumber = row.get("CATScaleNumber");
            String lat = row.get("Latitude");
            String lon = row.get("Longitude");

            LocationDTO dto = new LocationDTO(
                    NAME + scaleNumber,
                    LocationType.WEIGHT_STATION,
                    Double.parseDouble(lat),
                    Double.parseDouble(lon),
                    true);
            result.add(dto);
        }
        locationService.addLocations(result);
    }
}
