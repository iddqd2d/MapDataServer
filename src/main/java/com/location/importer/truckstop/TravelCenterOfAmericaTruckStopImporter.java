package com.location.importer.truckstop;

import com.location.importer.BaseLocationImporter;
import com.location.mapper.dto.LocationDTO;
import com.location.model.LocationType;
import com.location.util.ExcelDataProvider;
import com.location.util.XLSProviderService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
@ConditionalOnProperty(name = "scheduler.travel_center_of_america.enable", havingValue = "true", matchIfMissing = false)
@RequiredArgsConstructor
public class TravelCenterOfAmericaTruckStopImporter extends BaseLocationImporter {
    private static final String NAME = "TA#";
    private static final String DOWNLOAD_LOCATION_URL = "https://www.ta-petro.com/api/locationsdata/download/";

    private final WebClient webClient;
    private final XLSProviderService xlsProviderService;

    @Override
    public void runImport() throws Exception {
        byte[] locationBytes = webClient.get()
                .uri(DOWNLOAD_LOCATION_URL)
                .retrieve()
                .bodyToMono(byte[].class)
                .block();
        if (locationBytes != null && locationBytes.length > 0) {
            processExcel(locationBytes);
        }
    }

    private void processExcel(byte[] locationBytes) throws Exception {
        ExcelDataProvider locationData = xlsProviderService.getXLSData(locationBytes, 0, 0);
        List<LocationDTO> result = new ArrayList<>();

        for (Map<String, String> row : locationData.getAllRows()) {
            String storeNumber = row.get("Site ID");
            String lat = row.get("Latitude");
            String lon = row.get("Longitude");

            LocationDTO dto = new LocationDTO(
                    NAME + storeNumber,
                    LocationType.TRUCK_STOP,
                    Double.parseDouble(lat),
                    Double.parseDouble(lon),
                    true);
            result.add(dto);

            result.add(dto);
        }
        locationService.addLocations(result);
    }
}
