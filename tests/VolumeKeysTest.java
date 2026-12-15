package com.ninedash.app;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class VolumeKeysTest {
    public static void main(String[] args) {
        singlePress();
        doublePressSkips();
        doublePressHoldSkips();
        slowDoubleIsTwoSingles();
        separatePresses(true, false, 200);
        separatePresses(false, true, 200);
        separatePresses(true, true, 431);
        System.out.println("Volume key gesture recognition: passed");
    }

    private static final class Recorder implements VolumeKeys.Listener {
        final List<String> events = new ArrayList<>();
        public void single(boolean up) { events.add("single:" + up); }
        public void skip(boolean up) { events.add("skip:" + up); }
    }

    private static void singlePress() {
        Recorder r = new Recorder();
        VolumeKeys keys = new VolumeKeys(r);
        keys.down(true, false, 0);
        keys.up(true, 120);
        keys.resolve(120 + 351);
        check(r.events.equals(Arrays.asList("single:true")), "single press fires once after the window: " + r.events);
    }

    private static void doublePressSkips() {
        Recorder r = new Recorder();
        VolumeKeys keys = new VolumeKeys(r);
        keys.down(false, false, 0);
        keys.up(false, 80);
        keys.down(false, false, 200);
        keys.up(false, 320);
        check(r.events.equals(Arrays.asList("skip:false")), "double press must skip: " + r.events);
    }

    private static void doublePressHoldSkips() {
        Recorder r = new Recorder();
        VolumeKeys keys = new VolumeKeys(r);
        keys.down(false, false, 0);
        keys.up(false, 80);
        keys.down(false, false, 200);
        keys.down(false, true, 600);
        keys.up(false, 700);
        check(r.events.equals(Arrays.asList("skip:false")), "held second press skips on release: " + r.events);
    }

    private static void slowDoubleIsTwoSingles() {
        Recorder r = new Recorder();
        VolumeKeys keys = new VolumeKeys(r);
        keys.down(true, false, 0);
        keys.up(true, 80);
        keys.resolve(80 + 351);
        keys.down(true, false, 500);
        keys.up(true, 600);
        keys.resolve(600 + 351);
        check(r.events.equals(Arrays.asList("single:true", "single:true")), "slow presses are two singles: " + r.events);
    }

    private static void separatePresses(boolean first, boolean second, long nextDown) {
        Recorder r = new Recorder();
        VolumeKeys keys = new VolumeKeys(r);
        keys.down(first, false, 0);
        keys.up(first, 80);
        keys.down(second, false, nextDown);
        check(keys.resolveAt() == -1, "old timer cancelled");
        keys.up(second, nextDown + 50);
        keys.resolve(430);
        keys.resolve(nextDown + 400);
        keys.resolve(nextDown + 500);
        check(r.events.equals(Arrays.asList("single:" + first, "single:" + second)),
                "independent presses must not skip or drop a press: " + r.events);
    }

    private static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }
}
