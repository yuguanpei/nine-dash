#!/usr/bin/env bash
set -euo pipefail

root="$(cd "$(dirname "$0")/.." && pwd)"
sdk="${ANDROID_SDK_ROOT:-${ANDROID_HOME:-$HOME/Library/Android/sdk}}"
jdk="${JAVA_HOME:-/Applications/Android Studio.app/Contents/jbr/Contents/Home}"
android_jar="$sdk/platforms/${ANDROID_PLATFORM:-android-37.0}/android.jar"
stage="$(mktemp -d "${TMPDIR:-/tmp}/ninedash-tests.XXXXXX")"
trap 'rm -rf "$stage"' EXIT
sources="$root/app/src/main/java/com/ninedash/app"

node --check "$root/app/src/main/assets/map.js"
node "$root/tests/map.test.js"
"$jdk/bin/javac" -encoding UTF-8 -source 8 -target 8 -Xlint:-options \
    -classpath "$android_jar" -d "$stage" "$sources/GpsSpeedReading.java" \
    "$sources/RideSensors.java" "$sources/VibrationReading.java" "$sources/RideLog.java" \
    "$sources/LogFiles.java" "$root/tests/LogFilesTest.java" \
    "$sources/BikeBluetooth.java" "$sources/AppleBle.java" "$sources/IPhoneServices.java" "$root/tests/BluetoothInstallTest.java" "$root/tests/MediaMetadataTest.java" \
    "$sources/Route.java" "$root/tests/RouteDirectionTest.java" "$sources/NavigationPlan.java" "$root/tests/NavigationPlanTest.java" \
    "$sources/NinebotVehicle.java" "$sources/VehicleDisplay.java" "$sources/VehicleTextGlow.java" "$root/tests/VehicleDisplayTest.java" \
    "$sources/HeadingReading.java" "$sources/HeadingFrame.java" "$sources/RouteSamples.java" "$sources/VolumeKeys.java" \
    "$root/tests/HeadingReadingTest.java" "$root/tests/RouteSamplesTest.java" "$root/tests/VolumeKeysTest.java" \
    "$sources/ChartAnimation.java" "$root/tests/RideReadingsTest.java" "$root/tests/DisplayTransitionsTest.java" \
    "$sources/LandscapeRotation.java" "$sources/ReadingColumns.java" "$sources/LocationAccuracyReading.java" \
    "$root/tests/DashboardDisplayTest.java" "$sources/SolarTheme.java" "$root/tests/SolarThemeTest.java" "$sources/WeatherReading.java" "$root/tests/WeatherReadingTest.java"
"$jdk/bin/java" -classpath "$stage:$android_jar" com.ninedash.app.RideReadingsTest
"$jdk/bin/java" -classpath "$stage:$android_jar" com.ninedash.app.DisplayTransitionsTest
"$jdk/bin/java" -classpath "$stage:$android_jar" com.ninedash.app.DashboardDisplayTest
"$jdk/bin/java" -classpath "$stage:$android_jar" com.ninedash.app.WeatherReadingTest
"$jdk/bin/java" -classpath "$stage:$android_jar" com.ninedash.app.VehicleDisplayTest
"$jdk/bin/java" -classpath "$stage:$android_jar" com.ninedash.app.LogFilesTest

"$jdk/bin/java" -classpath "$stage:$android_jar" com.ninedash.app.HeadingReadingTest
"$jdk/bin/java" -classpath "$stage:$android_jar" com.ninedash.app.RouteSamplesTest
"$jdk/bin/java" -classpath "$stage:$android_jar" com.ninedash.app.NavigationPlanTest
"$jdk/bin/java" -classpath "$stage:$android_jar" com.ninedash.app.RouteDirectionTest
"$jdk/bin/java" -classpath "$stage:$android_jar" com.ninedash.app.BluetoothInstallTest
"$jdk/bin/java" -classpath "$stage:$android_jar" com.ninedash.app.MediaMetadataTest
"$jdk/bin/java" -classpath "$stage:$android_jar" com.ninedash.app.VolumeKeysTest
"$jdk/bin/java" -classpath "$stage:$android_jar" com.ninedash.app.SolarThemeTest
