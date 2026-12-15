package com.ninedash.app;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

public final class RouteDirectionTest {
    private static Route.Point point(int meters) {
        return new Route.Point(110, 30 + meters / 111195.0);
    }

    // Build geometry directly because the host Android jar only contains JSON stubs.
    @SuppressWarnings("unchecked")
    private static Route straight(int spacing) throws Exception {
        Route route = new Route();
        Method add = Route.class.getDeclaredMethod("add", Route.Point.class);
        add.setAccessible(true);
        for (int y = 0; y <= 900; y += spacing) add.invoke(route, point(y));
        Field steps = Route.class.getDeclaredField("steps");
        steps.setAccessible(true);
        Constructor<?> step = Class.forName(Route.class.getName() + "$Step")
                .getDeclaredConstructor(double.class, double.class, int.class, String.class, String.class);
        step.setAccessible(true);
        ((List<Object>) steps.get(route)).add(step.newInstance(0., 900., 180, "直行", "A"));
        Field distance = Route.class.getDeclaredField("reportedMeters");
        distance.setAccessible(true);
        distance.setDouble(route, 900);
        return route;
    }

    public static void main(String[] args) throws Exception {
        for (int spacing : new int[]{900, 30}) {
            Route route = straight(spacing);
            for (int y = 0; y <= 700; y += 10) {
                Route.Update next = route.update(point(y), 5, false);
                check(!next.offRoute && Math.abs(next.remaining - (900 - y)) < 1, "forward " + y);
            }
            Route.Update jitter = route.update(point(680), 5, false);
            check(!jitter.offRoute && Math.abs(jitter.remaining - 200) < 1, "GPS jitter");
            check(!route.update(point(650), 35, false).offRoute, "accuracy-dependent tolerance");
            for (int y = 660; y >= 200; y -= 10) {
                Route.Update reverse = route.update(point(y), 5, false);
                check(reverse.offRoute && !reverse.arrived, "sustained reverse " + y);
            }
            check(!route.update(point(710), 5, true).offRoute, "recovered on route");
            check(route.update(point(900), 5, false).arrived, "arrival after recovery");
        }
        System.out.println("Route forward, jitter, reversal and recovery: passed");
    }

    private static void check(boolean valid, String message) {
        if (!valid) throw new AssertionError(message);
    }
}
