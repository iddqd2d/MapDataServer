package com.location.importer;

import com.location.service.LocationService;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.jsoup.nodes.Element;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.scheduling.support.CronTrigger;

import java.time.OffsetDateTime;

@Slf4j
public abstract class BaseLocationImporter implements Importer {
    protected static final String USER_AGENT = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36";

    @Autowired
    protected LocationService locationService;

    @Autowired
    private TaskScheduler taskScheduler;

    @Value("${scheduler.default.cron}")
    protected String cron;

    public abstract void runImport() throws Exception;

    @PostConstruct
    public void scheduleTask() {
        taskScheduler.schedule(() -> {
            String errorMessage = null;
            OffsetDateTime startTime = OffsetDateTime.now();
            String operation = this.getClass().getSimpleName();
            try {
                this.runImport();
            } catch (Exception e) {
                errorMessage = e.getMessage();
                log.error("{} | Exception:", operation, e);
            } finally {
//                SystemHealthUtil.addSystemHealthHistory(startTime, errorMessage, operation, log);
            }
        }, new CronTrigger(cron));
    }

    protected String safeText(Element el) {
        return el == null || el.text().trim().isEmpty() ? null : el.text().trim();
    }
}
