package com.location.importer.truckstop;

import com.location.importer.BaseLocationImporter;
import com.location.mapper.dto.LocationDTO;
import com.location.model.LocationType;
import com.location.util.ExcelDataProvider;
import com.location.util.XLSProviderService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
@ConditionalOnProperty(name = "scheduler.love.enable", havingValue = "true", matchIfMissing = false)
@RequiredArgsConstructor
public class LovesTravelTruckStopImporter extends BaseLocationImporter {
    private static final String NAME = "LovesTravel#";
    private static final String URL = "https://www.loves.com/api/locations_report";

    private final WebClient webClient;
    private final XLSProviderService xlsProviderService;

    private final Map<String, Object> body = Map.of(
            "StoreTypes", List.of("Travel Stop"),
            "Amenities", List.of(),
            "Restaurants", List.of(),
            "FoodConcepts", List.of(),
            "State", "",
            "City", "",
            "Highway", ""
    );

    @Override
    public void runImport() throws Exception {
        byte[] fileBytes = webClient.post()
                .uri(URL)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(body)
                .retrieve()
                .bodyToMono(byte[].class)
                .block();
        if (fileBytes != null && fileBytes.length > 0) {
            processExcel(fileBytes);
        }
    }

    private void processExcel(byte[] fileBytes) throws IOException {
        List<LocationDTO> result = new ArrayList<>();
        ExcelDataProvider locationData = xlsProviderService.getXLSData(fileBytes, 0, 2);
        for (Map<String, String> row : locationData.getAllRows()) {
            String storeNumber = row.get("StoreNumber");
            String lat = row.get("Latitude");
            String lon = row.get("Longitude");

            LocationDTO dto = new LocationDTO(
                    NAME + storeNumber,
                    LocationType.TRUCK_STOP,
                    Double.parseDouble(lat),
                    Double.parseDouble(lon),
                    true);
            result.add(dto);
        }
        locationService.addLocations(result);
    }
}

