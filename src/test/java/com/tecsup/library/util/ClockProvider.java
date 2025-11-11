package com.tecsup.library.util;

import java.time.Clock;
import java.time.ZoneId;

/**
 * Proveedor de reloj configurable.
 * Permite fijar una fecha y hora específica durante las pruebas.
 */
public final class ClockProvider {

    private static Clock clock = Clock.systemDefaultZone();

    private ClockProvider() {
        // Evita instanciación
    }

    public static Clock getClock() {
        return clock;
    }

    public static void setFixedClock(Clock fixedClock) {
        clock = fixedClock;
    }

    public static void reset() {
        clock = Clock.systemDefaultZone();
    }

    public static java.time.LocalDate today() {
        return java.time.LocalDate.now(clock);
    }

    public static java.time.LocalDateTime now() {
        return java.time.LocalDateTime.now(clock);
    }

    public static void setZone(String zoneId) {
        clock = Clock.system(ZoneId.of(zoneId));
    }
}
