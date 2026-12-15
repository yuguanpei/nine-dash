package com.ninedash.app;

public final class VehicleDisplayTest {
    private static int checks;

    public static void main(String[] args) {
        for (int percent = 0; percent <= 100; percent++) {
            VehicleDisplay display = new VehicleDisplay(true, percent, "18 km", false);
            check(display.battery.equals(percent + "%") && display.range.equals("18 km"), "real readings retained");
            check(display.batteryLow == (percent < 20) && display.rangeLow == (percent < 20), "red below 20 only");
            check(display.batteryCritical == (percent < 10) && display.rangeCritical == (percent < 10), "glow below 10 only");
        }
        for (int percent : new int[]{-1, -10, 101, Integer.MAX_VALUE}) {
            VehicleDisplay display = new VehicleDisplay(true, percent, "", false);
            check(display.battery.equals("-%") && display.range.equals("-km"), "invalid data has unit placeholders");
            check(!display.batteryLow && !display.rangeCritical, "missing values cannot trigger warnings");
        }
        VehicleDisplay disconnected = new VehicleDisplay(false, 5, "12 km", false);
        check(disconnected.battery.equals("-%") && disconnected.range.equals("-km"), "disconnected cached data is not presented as live");
        check(disconnected.percent == -1 && !disconnected.batteryCritical, "disconnected cache cannot alert");
        VehicleDisplay partial = new VehicleDisplay(true, 9, null, false);
        check(partial.batteryCritical && !partial.rangeCritical && partial.range.equals("-km"), "unknown range placeholder does not glow");
        partial = new VehicleDisplay(true, -1, "  121 km  ", false);
        check(partial.range.equals("121 km") && partial.battery.equals("-%") && !partial.rangeLow, "range can display independently of battery");
        VehicleDisplay stale = new VehicleDisplay(true, 5, "12 km", true);
        check(stale.old && !stale.batteryLow && !stale.batteryCritical && stale.battery.equals("5%"), "old readings retain existing dimmed treatment without stale alerts");
        VehicleDisplay recovered = new VehicleDisplay(true, 80, "121 km", false);
        check(!recovered.old && !recovered.batteryLow && !recovered.batteryCritical, "fresh recovery removes alert state");
        NinebotVehicle.Reading low = new NinebotVehicle.Reading(9, "18 km", 123);
        check(low.updated(true, false, -1, "", 234) == low, "loading preserves reading and timestamp");
        for (NinebotVehicle.Reading cleared : new NinebotVehicle.Reading[]{
                low.updated(false, false, 9, "18 km", 345),
                low.updated(false, true, -1, "", 345)}) {
            check(cleared.percent == -1 && cleared.range.isEmpty() && cleared.readAt == 0,
                    "empty vehicle or invalid data clears both fields and timestamp");
            VehicleDisplay blank = new VehicleDisplay(true, cleared.percent, cleared.range, false);
            check(!blank.batteryLow && !blank.rangeCritical, "cleared reading stops alerts");
            NinebotVehicle.Reading rangeOnly = cleared.updated(false, true, -1, "12 km", 456);
            check(rangeOnly.percent == -1 && rangeOnly.range.equals("12 km") && rangeOnly.readAt == 456,
                    "partial recovery cannot restore old percent");
            NinebotVehicle.Reading full = rangeOnly.updated(false, true, 80, "81 km", 567);
            check(full.percent == 80 && full.range.equals("81 km") && full.readAt == 567, "full recovery");
        }
        float previous = VehicleDisplay.glow(0);
        for (long t = 16; t <= 3200; t += 16) {
            float next = VehicleDisplay.glow(t);
            check(next >= 0 && next <= 1 && Math.abs(next - previous) < .04f, "smooth bounded pulse without abrupt flashes");
            check(Math.abs(next - VehicleDisplay.glow(t + 1600)) < .0001f, "1.6 second breathing cycle");
            previous = next;
        }
        check(VehicleDisplay.glow(0) == 0 && VehicleDisplay.glow(800) == 1 && VehicleDisplay.glow(1600) == 0, "pulse has clear low and high phases");
        System.out.println("Vehicle placeholders, battery boundaries and text glow: " + checks + " checks passed");
    }

    private static void check(boolean valid, String message) {
        checks++;
        if (!valid) throw new AssertionError(message);
    }
}
