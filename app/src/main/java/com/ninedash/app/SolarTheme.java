package com.ninedash.app;

import java.time.LocalDate;

/** Local solar day from UTC time and east-positive GPS longitude. */
final class SolarTheme {
    /** Owned by one dashboard session. A second tap still counts as a manual selection. */
    static final class Session {
        private Boolean manualDark;

        boolean isManual() { return manualDark != null; }

        void select(boolean dark) { manualDark = dark; }

        boolean dark(SolarTheme solar, boolean systemDark) {
            if (manualDark != null) return manualDark;
            return solar != null ? solar.dark : systemDark;
        }
    }

    private static final long MINUTE = 60_000L;
    private static final long DAY = 1440 * MINUTE;
    private static final int MARGIN_MINUTES = 15;
    final boolean dark;
    final long nextChange;

    private SolarTheme(boolean dark, long nextChange) {
        this.dark = dark;
        this.nextChange = nextChange;
    }

    static SolarTheme at(long now, double latitude, double longitude) {
        if (!(Math.abs(latitude) <= 90 && Math.abs(longitude) <= 180)) return null;
        // Use solar longitude rather than the phone's timezone, including at the date line.
        long day = Math.floorDiv(now + Math.round(longitude * 4 * MINUTE), DAY);
        Window today = window(day, latitude, longitude);
        if (now < today.start) return new SolarTheme(true, today.start);
        if (now < today.end) return new SolarTheme(false, today.end);
        Window tomorrow = window(day + 1, latitude, longitude);
        return new SolarTheme(true, tomorrow.start);
    }

    private static final class Window {
        final long start, end;
        Window(long start, long end) { this.start = start; this.end = end; }
    }

    // NOAA General Solar Position Calculations, evaluated at local noon.
    // https://gml.noaa.gov/grad/solcalc/solareqns.PDF
    private static Window window(long day, double latitude, double longitude) {
        LocalDate date = LocalDate.ofEpochDay(day);
        double g = 2 * Math.PI * (date.getDayOfYear() - 1) / date.lengthOfYear();
        double equation = 229.18 * (.000075 + .001868 * Math.cos(g) - .032077 * Math.sin(g)
                - .014615 * Math.cos(2*g) - .040849 * Math.sin(2*g));
        double declination = .006918 - .399912 * Math.cos(g) + .070257 * Math.sin(g)
                - .006758 * Math.cos(2*g) + .000907 * Math.sin(2*g)
                - .002697 * Math.cos(3*g) + .00148 * Math.sin(3*g);
        double lat = Math.toRadians(latitude);
        double cosine = (Math.cos(Math.toRadians(90.833)) - Math.sin(lat) * Math.sin(declination))
                / (Math.cos(lat) * Math.cos(declination));
        long midnight = day * DAY - Math.round(longitude * 4 * MINUTE);
        if (cosine <= -1) return new Window(midnight, midnight + DAY);
        double half = 4 * Math.toDegrees(Math.acos(Math.min(1, cosine))) - MARGIN_MINUTES;
        if (half <= 0) return new Window(midnight, midnight);
        long noon = midnight + Math.round((720 - equation) * MINUTE);
        long radius = Math.round(half * MINUTE);
        return new Window(Math.max(midnight, noon - radius), Math.min(midnight + DAY, noon + radius));
    }
}
