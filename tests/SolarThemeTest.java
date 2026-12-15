package com.ninedash.app;

import java.time.Instant;

public final class SolarThemeTest {
    private static long time(String value) { return Instant.parse(value).toEpochMilli(); }

    private static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }

    public static void main(String[] args) {
        double lat = 31.23, lon = 121.47;
        SolarTheme night = SolarTheme.at(time("2026-12-13T20:00:00Z"), lat, lon);
        long morning = night.nextChange;
        // Shanghai winter, local switches around 07:00 and 16:38 (UTC+8).
        check(night.dark && Math.abs(morning - time("2026-12-13T23:00:00Z")) < 5 * 60000, "winter dawn");
        check(SolarTheme.at(morning - 1, lat, lon).dark, "before morning switch");
        SolarTheme day = SolarTheme.at(morning, lat, lon);
        long evening = day.nextChange;
        check(!day.dark && Math.abs(evening - time("2026-12-14T08:38:00Z")) < 5 * 60000, "winter dusk");
        check(!SolarTheme.at(evening - 1, lat, lon).dark, "before evening switch");
        SolarTheme after = SolarTheme.at(evening, lat, lon);
        SolarTheme.Session session = new SolarTheme.Session();
        check(!session.isManual() && session.dark(null, true) && !session.dark(null, false), "system fallback");
        check(!session.dark(day, true) && session.dark(after, false), "solar takes priority");
        session.select(false);
        check(!session.dark(after, true) && !session.dark(null, true), "manual day survives dusk and GPS loss");
        session.select(true);
        check(session.isManual() && session.dark(day, false) && session.dark(null, false), "second tap survives dawn");
        check(!new SolarTheme.Session().dark(day, true), "fresh session resumes solar");
        check(after.dark && after.nextChange > evening, "night with next sunrise");
        check(after.nextChange == SolarTheme.at(time("2026-12-14T16:01:00Z"), lat, lon).nextChange,
                "local midnight keeps next transition");
        check(!SolarTheme.at(time("2026-06-21T09:30:00Z"), lat, lon).dark, "summer evening");
        check(SolarTheme.at(time("2026-06-21T09:30:00Z"), -lat, lon).dark, "southern winter");
        long noon = time("2028-02-29T12:00:00Z");
        check(!SolarTheme.at(noon, 0, 0).dark, "leap day");
        check(SolarTheme.at(noon, 0, -180).dark && SolarTheme.at(noon, 0, 180).dark, "date line");
        check(SolarTheme.at(noon, Double.NaN, 0) == null && SolarTheme.at(noon, 0, 181) == null, "invalid fix");
        for (int hour = 0; hour < 24; hour++) {
            long now = time("2026-06-21T00:00:00Z") + hour * 3_600_000L;
            SolarTheme north = SolarTheme.at(now, 90, 0), south = SolarTheme.at(now, -90, 0);
            check(!north.dark && south.dark && north.nextChange > now && south.nextChange > now, "polar day/night");
        }
        System.out.println("Solar theme: seasonal margins, boundaries, midnight, leap day, poles and invalid fixes passed");
    }
}
