package com.example.demo.core.support.time;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.Objects;

public class ConsistentClock extends Clock {
    private ZoneId zone;
    private long offset;

    public ConsistentClock(ZoneId zone, long offset) {
        this.zone = zone;
        this.offset = offset;
    }

    void setOffset(long offset) {
        this.offset = offset;
    }

    @Override
    public ZoneId getZone() {
        return zone;
    }

    void setZone(ZoneId zone) {
        this.zone = zone;
    }

    @Override
    public Clock withZone(ZoneId zone) {
        if (Objects.equals(this.zone, zone)) return this;
        return new ConsistentClock(zone, offset);
    }

    @Override
    public Instant instant() {
        return Instant.ofEpochMilli(millis());
    }

    @Override
    public long millis() {
        return System.currentTimeMillis() - offset;
    }

    @Override
    public final boolean equals(Object o) {
        if (!(o instanceof ConsistentClock that)) return false;
        if (!super.equals(o)) return false;

        return offset == that.offset && Objects.equals(getZone(), that.getZone());
    }

    @Override
    public int hashCode() {
        int result = super.hashCode();
        result = 31 * result + Objects.hashCode(getZone());
        result = 31 * result + Long.hashCode(offset);
        return result;
    }
}
