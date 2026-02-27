package com.location.importer.osm;

import com.location.importer.BaseLocationImporter;
import crosby.binary.osmosis.OsmosisReader;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.io.File;

@Component
@ConditionalOnProperty(name = "scheduler.osm.enable", havingValue = "true", matchIfMissing = false)
@RequiredArgsConstructor
public class OSMDataImporter extends BaseLocationImporter {

    @Value("${osm.pbf_path}")
    private String pbfFilePath;

    private long lastModified;

    @Override
    public void runImport() throws Exception {
        File pbfFile = new File(pbfFilePath);
        if (!pbfFile.exists()) throw new Exception("PBF file does not exist");
        if (pbfFile.lastModified() <= lastModified) throw new Exception("PBF file does not last modified");
        lastModified = pbfFile.lastModified();
        OsmEntitySink sink = new OsmEntitySink();
        OsmosisReader reader = new OsmosisReader(pbfFile);
        reader.setSink(sink);
        reader.run();
        locationService.addLocations(sink.getResult());
    }
}
