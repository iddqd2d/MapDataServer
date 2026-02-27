package com.geo.poi;

import com.geo.poi.client.PeliasClient;
import com.geo.poi.client.vo.PeliasResponse;
import org.geojson.Feature;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
public class PeliasClientTest {

    @Autowired
    private PeliasClient peliasClient;

    @Test
    public void testSearch() {
        String query = "Toronto";
        PeliasResponse response = peliasClient.search(query, "CA,US");

        assertThat(response).isNotNull();
        List<Feature> features = response.features();
        assertThat(features).isNotEmpty();

        for (Feature feature : features) {
            System.out.println("Name: " + feature.getProperty("name"));
            System.out.println("Coordinates: " + feature.getGeometry());
        }
    }
}
