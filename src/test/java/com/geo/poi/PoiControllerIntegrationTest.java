package com.geo.poi;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.geo.poi.dto.IntersectingGeometry;
import com.geo.poi.dto.PoiSearchRequest;
import com.geo.poi.model.PoiType;
import org.geojson.GeometryCollection;
import org.geojson.Point;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class PoiControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private PoiSearchRequest request;

    @BeforeEach
    void setup() {
        System.out.println("DEBUG: entering test");

        GeometryCollection geometryCollection = new GeometryCollection();
        geometryCollection.setGeometries(List.of(new Point(-95.763259, 39.176375)));

        var intersecting = new IntersectingGeometry();
        intersecting.setGeometryCollection(geometryCollection);
        intersecting.setBufferRadius(10000000.0);
        request = new PoiSearchRequest();
        request.setTypes(List.of(PoiType.WEATHER));
        request.setSubtypes(List.of("EXTREME_HEAT"));
        request.setIntersectingGeometry(intersecting);
    }

    @Test
    void shouldReturnPoiList() throws Exception {
        mockMvc.perform(post("/api/poi/find")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }
}
