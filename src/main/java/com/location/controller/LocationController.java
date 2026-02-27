package com.location.controller;

import com.location.mapper.dto.LocationDTO;
import com.location.model.LocationType;
import com.location.service.LocationService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVRecord;
import org.apache.commons.lang3.StringUtils;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/poi")
@RequiredArgsConstructor
public class LocationController {

    private final LocationService locationService;

    @PostMapping("/upload")
    public ResponseEntity<Void> uploadLocations(@RequestBody List<LocationDTO> locations) {
        locationService.addLocations(locations);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/upload/csv")
    public ResponseEntity<Void> uploadCsv(@RequestParam("file") MultipartFile file) throws IOException {
        BufferedReader reader = new BufferedReader(new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8));
        List<LocationDTO> locationDTOS = parseCsv(reader);
        locationService.addLocations(locationDTOS);
        return ResponseEntity.noContent().build();
    }

    private List<LocationDTO> parseCsv(BufferedReader reader) throws IOException {
        List<LocationDTO> result = new ArrayList<>();

        CSVFormat format = CSVFormat.DEFAULT.builder()
                .setHeader()
                .setSkipHeaderRecord(true)
                .setTrim(true)
                .get();

        Iterable<CSVRecord> rows = format.parse(reader);
        for (CSVRecord row : rows) {
            String refId = row.get("refId");
            String type = row.get("type");
            String lat = row.get("lat");
            String lon = row.get("lon");
            String isActive = row.get("isActive");

            if (lat == null || lon == null || lat.isBlank() || lon.isBlank()) {
                continue;
            }
            result.add(new LocationDTO(
                    refId,
                    LocationType.valueOf(type),
                    Double.parseDouble(lat),
                    Double.parseDouble(lon),
                    StringUtils.isEmpty(isActive) || isActive.charAt(0) == 'Y'
            ));
        }
        return result;
    }
}