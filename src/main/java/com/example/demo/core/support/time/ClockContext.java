package com.example.demo.core.support.time;


import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.scheduling.concurrent.CustomizableThreadFactory;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

@Slf4j
@RequiredArgsConstructor
public class ClockContext extends Clock implements InitializingBean, DisposableBean {

    private static final String SQL = "select floor(unix_timestamp(now(3))*1000)";

    private static final ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor(new CustomizableThreadFactory("ConsistentTime-"));

    private static final ConsistentClock clock = new ConsistentClock(ZoneId.systemDefault(), 0);


    public static Clock clock() {
        return clock;
    }

    @NotNull
    public static Long now() {
        return clock.millis();
    }

    private final DataSource dataSource;

    @Override
    public void afterPropertiesSet() {
        refreshOffset();
        executor.scheduleAtFixedRate(this::refreshOffset, 60, 60, TimeUnit.SECONDS);
    }

    @Override
    public void destroy() {
        executor.shutdownNow();
    }

    public void refreshOffset() {
        if (dataSource == null) return;
        try (
                Connection connection = dataSource.getConnection()
        ) {
            long currentTimeMillis = System.currentTimeMillis();
            ResultSet rs = connection.createStatement().executeQuery(SQL);
            if (rs.next()) {
                // offset = sysTime+ (network IO)- db time
                clock.setOffset(currentTimeMillis + ((System.currentTimeMillis() - currentTimeMillis) / 2) - rs.getLong(1));
            }
        } catch (SQLException e) {
            log.error(e.getMessage(), e);
        }
    }

    @Override
    public long millis() {
        return clock.millis();
    }

    @Override
    public ZoneId getZone() {
        return clock.getZone();
    }

    public void setZone(String timezone) {
        clock.setZone(ZoneId.of(timezone));
    }

    @Override
    public Clock withZone(ZoneId zone) {
        return clock.withZone(zone);
    }

    @Override
    public Instant instant() {
        return clock.instant();
    }


}
