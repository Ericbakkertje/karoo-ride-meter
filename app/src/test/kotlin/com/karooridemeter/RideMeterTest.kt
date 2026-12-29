package com.karooridemeter

import android.graphics.Bitmap
import android.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import kotlin.math.abs

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34])
class RideMeterTest {
    private val outDir = File("build/gauge-previews").apply { mkdirs() }
    private val sizes = listOf(478 to 228, 478 to 456, 478 to 721, 480 to 400, 240 to 266, 240 to 133, 478 to 160)

    private fun state(kmh: Double? = 28.4) = RideState(
        kmh = kmh,
        scaleMaxKmh = 60,
        frontTeeth = kmh?.let { 40 },
        rearTeeth = kmh?.let { 15 },
        distanceKm = kmh?.let { 61.2 },
        rideTimeSec = kmh?.let { 2L * 3600 + 21 * 60 },
        gradePct = kmh?.let { -4.1 },
        cadenceRpm = kmh?.let { 88 },
        shiftBattery = ShiftBattery("AXS", DrivetrainBattery.GOOD),
        clock = "12:44",
    )

    @Test
    fun modelFormatsAllValues() {
        val m = RideGauge.model(state())
        assertEquals("28.4", m.speedText)
        assertEquals("40 / 15", m.gearText)
        assertEquals("61.20 km", m.underSpeedText)
        val avg = RideGauge.model(state().copy(underSpeed = UnderSpeed.AVG_SPEED, avgKmh = 26.08))
        assertEquals("26.08", avg.underSpeedText)
        assertEquals("AVG", avg.underSpeedLabel)
        assertEquals(null, m.underSpeedLabel)
        assertEquals(
            listOf(
                RideSlot("SLOPE %", "-4.1", GaugePalette.ZONES[0]),
                RideSlot("NOW", "12:44", RideGauge.NEUTRAL),
                RideSlot("CADENCE", "88", GaugePalette.ZONES[1]),
            ),
            m.slots,
        )
        assertEquals(28.4f / 60f, m.position!!, 0.0001f)
        assertEquals(60, m.scaleMax)
        assertEquals(ShiftBattery("AXS", DrivetrainBattery.GOOD), m.shiftBattery)
    }

    @Test
    fun modelWithoutDataShowsDashes() {
        val m = RideGauge.model(state(null))
        assertNull(m.speedText)
        assertNull(m.position)
        assertEquals("-- / --", m.gearText)
        assertEquals("-- km", m.underSpeedText)
        assertEquals("--", RideGauge.model(state(null).copy(underSpeed = UnderSpeed.AVG_SPEED)).underSpeedText)
        assertEquals(RideSlot("SLOPE %", null, RideGauge.NEUTRAL), m.slots[0])
    }

    @Test
    fun durationAndColors() {
        assertEquals("0:46", RideGauge.duration(46 * 60 + 5))
        assertEquals("10:00", RideGauge.duration(36000))
        assertEquals(GaugePalette.ZONES[0], RideGauge.slopeColor(-4.1))
        assertEquals(GaugePalette.ZONES[1], RideGauge.slopeColor(0.5))
        assertEquals(GaugePalette.ZONES[5], RideGauge.slopeColor(9.0))
        assertEquals(RideGauge.NEUTRAL, RideGauge.cadenceColor(0))
        assertEquals(GaugePalette.ZONES[1], RideGauge.cadenceColor(88))
    }

    @Test
    fun everyBoxChoiceHasAValueAndLabel() {
        val full = state().copy(
            frontGear = 2, rearGear = 8,
            heartRate = 150, power = 240, power3s = 230, powerToWeight = 3.1234, avgPower = 167, np = 181,
            avgKmh = 26.1, maxKmh = 38.3, climbM = 412.6, temperatureC = 4.5, calories = 1234,
            powerZones = PowerZones.fromFtp(199), hrZones = HeartRateZones.fromMaxHr(182), maxHr = 182,
        )
        for (v in RideSlotValue.entries) {
            val slot = RideGauge.slot(v, full)
            assertEquals(v.label, slot.label)
            assertTrue("$v has no value", slot.value != null)
            assertNull("$v shows a value without data", RideGauge.slot(v, state(null).copy(clock = "--")).value?.takeIf { it != "--" })
        }
        assertEquals("3.12", RideGauge.slot(RideSlotValue.POWER_TO_WEIGHT, full).value)
        assertEquals("413", RideGauge.slot(RideSlotValue.CLIMB, full).value)
        assertEquals("40/15", RideGauge.slot(RideSlotValue.GEAR, full).value)
        assertEquals("2:21", RideGauge.slot(RideSlotValue.RIDE_TIME, full).value)
        // 240 W at FTP 199 (121 %) is Z5; 150 bpm of max 182 (82 %) is Z4 of 5.
        assertEquals(GaugePalette.ZONES[4], RideGauge.slot(RideSlotValue.POWER, full).color)
        assertEquals(GaugePalette.HR_ZONES[3], RideGauge.slot(RideSlotValue.HEART_RATE, full).color)
    }

    @Test
    fun writesChosenBoxesPreview() {
        val s = state().copy(
            slots = listOf(RideSlotValue.POWER, RideSlotValue.HEART_RATE, RideSlotValue.CLIMB),
            power = 240, heartRate = 150, climbM = 412.0,
            powerZones = PowerZones.fromFtp(199), hrZones = HeartRateZones.fromMaxHr(182),
        )
        for ((w, h) in listOf(478 to 228, 478 to 721)) {
            val bmp = RideRenderer.render(RideGauge.model(s), w, h, Bitmap.Config.ARGB_8888)
            File(outDir, "ride_custom_${w}x$h.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
    }

    @Test
    fun writesPreviewsForAllFieldSizes() {
        val cases = listOf("28kmh" to state(), "0kmh" to state(0.0), "70kmh_over" to state(70.0), "nodata" to state(null))
        for ((w, h) in sizes) for ((name, s) in cases) {
            val bmp = RideRenderer.render(RideGauge.model(s), w, h, Bitmap.Config.ARGB_8888)
            assertEquals(w, bmp.width)
            val f = File(outDir, "ride_${name}_${w}x$h.png")
            f.outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
    }

    @Test
    fun drivetrainBatteryFromRawValue() {
        // SDK BatteryStatus ordinals: 0 NEW, 1 GOOD, 2 OK, 3 LOW, 4 CRITICAL, 5 INVALID.
        assertEquals(DrivetrainBattery.NEW, DrivetrainBattery.fromRaw(0.0))
        assertEquals(DrivetrainBattery.GOOD, DrivetrainBattery.fromRaw(1.0))
        assertEquals(DrivetrainBattery.OK, DrivetrainBattery.fromRaw(2.0))
        assertEquals(DrivetrainBattery.LOW, DrivetrainBattery.fromRaw(3.0))
        assertEquals(DrivetrainBattery.CRITICAL, DrivetrainBattery.fromRaw(4.0))
        assertNull(DrivetrainBattery.fromRaw(5.0))
        assertNull(DrivetrainBattery.fromRaw(null))
        // Values above 5 are read as a percentage, with the SDK's own thresholds.
        assertEquals(DrivetrainBattery.NEW, DrivetrainBattery.fromRaw(98.0))
        assertEquals(DrivetrainBattery.GOOD, DrivetrainBattery.fromRaw(85.0))
        assertEquals(DrivetrainBattery.OK, DrivetrainBattery.fromRaw(60.0))
        assertEquals(DrivetrainBattery.LOW, DrivetrainBattery.fromRaw(30.0))
        assertEquals(DrivetrainBattery.CRITICAL, DrivetrainBattery.fromRaw(10.0))
    }

    @Test
    fun shiftBatteryFromAxsOrDi2() {
        assertEquals(ShiftBattery("AXS", DrivetrainBattery.OK), ShiftBattery.pick(axsRaw = 2.0, di2Pct = null))
        assertEquals("OK", ShiftBattery.axs(2.0)!!.text)
        assertEquals(0.6f, ShiftBattery.axs(2.0)!!.fill, 0.001f)
        // Di2 via Ki2: exact percentage, level from the same thresholds.
        val di2 = ShiftBattery.pick(axsRaw = null, di2Pct = 87.4)!!
        assertEquals("Di2", di2.system)
        assertEquals(87, di2.percent)
        assertEquals("87%", di2.text)
        assertEquals(DrivetrainBattery.GOOD, di2.level)
        assertEquals(0.87f, di2.fill, 0.001f)
        assertEquals(DrivetrainBattery.LOW, ShiftBattery.di2(20.0)!!.level)
        assertEquals(DrivetrainBattery.CRITICAL, ShiftBattery.di2(3.0)!!.level) // low % is not read as a status
        // Di2 wins when both report; nothing / out of range = unknown.
        assertEquals("Di2", ShiftBattery.pick(axsRaw = 1.0, di2Pct = 50.0)!!.system)
        assertNull(ShiftBattery.pick(axsRaw = null, di2Pct = null))
        assertNull(ShiftBattery.di2(140.0))
        assertNull(ShiftBattery.axs(5.0))
        assertEquals("TYPE_EXT::ki2::DATATYPE_SHIFTING_BATTERY_PERCENTAGE", RideMeterDataType.KI2_BATTERY)
    }

    @Test
    fun di2IsRememberedWhenKi2PercentPauses() {
        var t = 0L
        val tracker = ShiftBatteryTracker { t }
        // Page start: no data yet, then Ki2 reports 70 %.
        assertNull(tracker.update(axsRaw = null, di2Pct = null))
        t += 1_000
        assertEquals(ShiftBattery.di2(70.0), tracker.update(axsRaw = 1.0, di2Pct = 70.0))
        // Ki2's % stream pauses; only the generic status (fed by Ki2 too) is left: still Di2 70 %, not "AXS GOOD".
        t += 60_000
        assertEquals(ShiftBattery.di2(70.0), tracker.update(axsRaw = 1.0, di2Pct = null))
        // A short gap with no battery data at all keeps Di2 as well.
        t += 30_000
        assertEquals(ShiftBattery.di2(70.0), tracker.update(axsRaw = null, di2Pct = null))
        t += 60_000
        assertEquals("Di2", tracker.update(axsRaw = null, di2Pct = null)!!.system)
    }

    @Test
    fun di2IsForgottenAfterTwoMinutesWithoutBatteryData() {
        var t = 0L
        val tracker = ShiftBatteryTracker { t }
        tracker.update(axsRaw = null, di2Pct = 70.0)
        tracker.update(axsRaw = null, di2Pct = null) // silence starts
        t += ShiftBatteryTracker.FORGET_AFTER_MS + 1
        assertNull(tracker.update(axsRaw = null, di2Pct = null))
        // Now on the AXS bike: shown as AXS.
        assertEquals(ShiftBattery("AXS", DrivetrainBattery.GOOD), tracker.update(axsRaw = 1.0, di2Pct = null))
    }

    @Test
    fun axsOnlyStaysAxs() {
        val tracker = ShiftBatteryTracker { 0L }
        assertEquals(ShiftBattery("AXS", DrivetrainBattery.OK), tracker.update(axsRaw = 2.0, di2Pct = null))
        assertNull(ShiftBatteryTracker { 0L }.update(axsRaw = null, di2Pct = null))
    }

    @Test
    fun tickStepsGiveWholeNumberLabels() {
        assertEquals(10 to 2, RideRenderer.tickSteps(60))
        assertEquals(10 to 5, RideRenderer.tickSteps(90))
        assertEquals(5 to 1, RideRenderer.tickSteps(30))
        assertEquals(5 to 1, RideRenderer.tickSteps(45))
        for (max in RideSettings.SCALE_OPTIONS_KMH) {
            val (major, minor) = RideRenderer.tickSteps(max)
            assertEquals("scale $max ends on a numbered tick", 0, max % major)
            assertEquals(0, major % minor)
        }
    }

    @Test
    fun tickStepsForPowerHeartRateAndCadenceScales() {
        assertEquals(20 to 5, RideRenderer.tickSteps(140)) // cadence 0-140, heart rate 60-200
        assertEquals(50 to 10, RideRenderer.tickSteps(400))
        assertEquals(100 to 20, RideRenderer.tickSteps(800))
        assertEquals(5 to 1, RideRenderer.tickSteps(40)) // 0-40 mph
    }

    @Test
    fun powerDialsGetZoneRing() {
        val zones = PowerZones.fromFtp(250) // Z2 from 140 W, Z6 from 303 W, Z7 from 378 W
        val ring = RideGauge.ringZones(zones, 0, 500)
        assertEquals(7, ring.size)
        assertEquals(0f, ring.first().from, 0f)
        assertEquals(1f, ring.last().to, 0f)
        assertEquals(140f / 500f, ring[1].from, 0.0001f)
        assertEquals(ring[0].to, ring[1].from, 0f)
        assertEquals(GaugePalette.ZONES[4], ring[4].color)
        // Zones above the scale top are left out.
        assertEquals(5, RideGauge.ringZones(zones, 0, 300).size)

        val s = state().copy(power = 285, power3s = 280, ftp = 250, powerZones = zones)
        assertEquals(7, RideGauge.model(s.copy(dial = DialValue.POWER)).ringZones.size)
        assertEquals(7, RideGauge.model(s.copy(dial = DialValue.POWER_3S)).ringZones.size)
        // Speed, heart rate and cadence keep the plain ring.
        for (d in listOf(DialValue.SPEED, DialValue.HEART_RATE, DialValue.CADENCE))
            assertEquals(emptyList<RingZone>(), RideGauge.model(s.copy(dial = d)).ringZones)
        // No zones known: plain ring.
        assertEquals(emptyList<RingZone>(), RideGauge.model(s.copy(dial = DialValue.POWER, powerZones = emptyList())).ringZones)
    }

    @Test
    fun powerHeartRateAndCadenceDials() {
        val s = state().copy(
            power = 245, power3s = 230, avgPower = 212, heartRate = 150, avgHeartRate = 138, avgCadence = 84,
            slots = listOf(RideSlotValue.CADENCE, RideSlotValue.HEART_RATE, RideSlotValue.POWER_3S),
        )
        val pw = RideGauge.model(s.copy(dial = DialValue.POWER, ftp = 199))
        assertEquals("245", pw.speedText)
        assertEquals("watt", pw.unit)
        assertEquals(0 to 400, pw.scaleMin to pw.scaleMax)
        assertEquals(245f / 400f, pw.position!!, 0.0001f)
        assertEquals("212" to "AVG", pw.underSpeedText to pw.underSpeedLabel)
        // Speed takes field 1; the other two keep the choices (power 3s stays: it is not this dial's value).
        assertEquals(listOf("SPEED", "CADENCE", "HR"), pw.slots.map { it.label })
        assertEquals("28.4", pw.slots[0].value)

        val p3 = RideGauge.model(s.copy(dial = DialValue.POWER_3S))
        assertEquals("230", p3.speedText)
        assertEquals(RideGauge.DEFAULT_POWER_SCALE, p3.scaleMax)
        assertEquals(listOf("SPEED", "CADENCE", "HR"), p3.slots.map { it.label })

        val hr = RideGauge.model(s.copy(dial = DialValue.HEART_RATE, maxHr = 182))
        assertEquals("150" to "bpm", hr.speedText to hr.unit)
        assertEquals(60 to 200, hr.scaleMin to hr.scaleMax)
        assertEquals(90f / 140f, hr.position!!, 0.0001f)
        assertEquals("138", hr.underSpeedText)
        assertEquals(listOf("SPEED", "CADENCE", "POWER 3s"), hr.slots.map { it.label })
        // Below 60 bpm the needle rests at the start; a high max HR widens the scale.
        assertEquals(0f, RideGauge.model(s.copy(dial = DialValue.HEART_RATE, heartRate = 50)).position!!, 0f)
        assertEquals(220, RideGauge.model(s.copy(dial = DialValue.HEART_RATE, maxHr = 205)).scaleMax)

        val cd = RideGauge.model(s.copy(dial = DialValue.CADENCE))
        assertEquals("88" to "rpm", cd.speedText to cd.unit)
        assertEquals(0 to 140, cd.scaleMin to cd.scaleMax)
        assertEquals("84", cd.underSpeedText)
        assertEquals(listOf("SPEED", "HR", "POWER 3s"), cd.slots.map { it.label })

        // Power scale: twice the FTP rounded up to 100 W, between 300 and 1000.
        assertEquals(600, RideGauge.scale(s.copy(dial = DialValue.POWER, ftp = 280)).second)
        assertEquals(300, RideGauge.scale(s.copy(dial = DialValue.POWER, ftp = 100)).second)
        assertEquals(1000, RideGauge.scale(s.copy(dial = DialValue.POWER, ftp = 600)).second)

        // Every scale ends on a numbered tick.
        for (m in listOf(pw, p3, hr, cd)) {
            val (major, _) = RideRenderer.tickSteps(m.scaleMax - m.scaleMin)
            assertEquals(0, m.scaleMin % major)
            assertEquals(0, m.scaleMax % major)
        }
    }

    @Test
    fun imperialUnitsFollowTheKaroo() {
        val s = state().copy(
            units = Units.IMPERIAL, avgKmh = 32.0, temperatureC = 20.0, altitudeM = 100.0, climbM = 500.0, toFinishKm = 16.09344,
            statusLeft = StatusValue.TEMPERATURE, statusRight = StatusValue.TO_FINISH,
            slots = listOf(RideSlotValue.AVG_SPEED, RideSlotValue.CLIMB, RideSlotValue.DISTANCE),
        )
        val m = RideGauge.model(s)
        assertEquals("17.6" to "mph", m.speedText to m.unit) // 28.4 km/h
        assertEquals(40, m.scaleMax) // 60 km/h scale -> 40 mph
        assertEquals(17.647f / 40f, m.position!!, 0.001f)
        assertEquals("38.03 mi", m.underSpeedText) // 61.2 km
        assertEquals(StatusItem.Value("68.0", "TEMP °F", true), m.statusLeft)
        assertEquals(StatusItem.Value("10.00", "TO FINISH mi", true), m.statusRight)
        assertEquals(
            listOf(RideSlot("AVG mph", "19.9", RideGauge.NEUTRAL), RideSlot("CLIMB ft", "1640", RideGauge.NEUTRAL), RideSlot("DIST mi", "38.03", RideGauge.NEUTRAL)),
            m.slots,
        )
        assertEquals(listOf(20, 30, 40, 60), RideSettings.SCALE_OPTIONS_KMH.map { Units.mphScale(it) })
        // Mixed units: imperial distance, metric elevation and temperature.
        val mixed = RideGauge.model(s.copy(units = Units(imperialDistance = true)))
        assertEquals(StatusItem.Value("20.0", "TEMP °C", true), mixed.statusLeft)
        assertEquals("CLIMB m", mixed.slots[1].label)
    }

    @Test
    fun shiftingBatteryShowsTheBrandOfItsSensor() {
        fun sensor(id: String, name: String?, maker: String?, enabled: Boolean = true, types: List<String> = listOf("TYPE_SHIFTING_BATTERY_ID")) =
            ShiftingBrand.Sensor(id, name, maker, enabled, types)
        val axs = sensor("ble-1", "AXS System 2065", "SRAM")
        val campa = sensor("ble-2", "Rear derailleur", "Campagnolo S.r.l.")
        val hrm = sensor("ant-3", "HRM", "Garmin", types = listOf("TYPE_HEART_RATE_ID"))
        // The sensor the value came from wins.
        assertEquals("Campa", ShiftingBrand.label("ble-2", listOf(axs, campa, hrm)))
        assertEquals("AXS", ShiftingBrand.label("ble-1", listOf(axs, campa, hrm)))
        // Unknown source: the only shifting brand among the enabled sensors.
        assertEquals("Campa", ShiftingBrand.label(null, listOf(campa, hrm)))
        assertEquals("Campa", ShiftingBrand.label("", listOf(campa, axs.copy(enabled = false), hrm)))
        // Two brands, a brand we do not know, or nothing known yet: neutral name.
        assertEquals("Batt", ShiftingBrand.label(null, listOf(axs, campa)))
        assertEquals("Batt", ShiftingBrand.label("x", listOf(sensor("x", "Shifter", "Acme"))))
        assertEquals("Batt", ShiftingBrand.label(null, emptyList()))
        // Brand from the name when the manufacturer is missing.
        assertEquals("AXS", ShiftingBrand.label(null, listOf(sensor("y", "SRAM AXS RD", null))))
        // SRAM without "AXS" in the name is the older eTap.
        assertEquals("eTap", ShiftingBrand.label("ant-4", listOf(sensor("ant-4", "Drivetrain SL4", "SRAM"), axs)))
        assertEquals("AXS", ShiftingBrand.label("ble-1", listOf(sensor("ant-4", "Drivetrain SL4", "SRAM"), axs)))
        // The tracker shows the level with that name.
        assertEquals(ShiftBattery("Campa", DrivetrainBattery.GOOD), ShiftBatteryTracker { 0L }.update(axsRaw = 1.0, di2Pct = null, system = "Campa"))
        assertEquals("Campa GOOD", ShiftBattery("Campa", DrivetrainBattery.GOOD).let { "${it.system} ${it.text}" })
    }

    @Test
    fun everyDialHasAFieldInExtensionInfo() {
        val xml = File("src/main/res/xml/extension_info.xml").readText()
        val typeIds = Regex("typeId=\"([^\"]+)\"").findAll(xml).map { it.groupValues[1] }.toList()
        assertEquals(DialValue.entries.map { it.typeId }, typeIds)
    }

    @Test
    fun heartRateDialLightsTicksFromSixty() {
        val (w, h) = 478 to 721
        val l = RideRenderer.layout(w, h)
        val m = RideGauge.model(state().copy(dial = DialValue.HEART_RATE, heartRate = 150))
        val bmp = RideRenderer.render(m, w, h, Bitmap.Config.ARGB_8888)
        fun px(bpm: Int) = RideRenderer.pointAt(l, RideRenderer.angleFor((bpm - 60) / 140f), l.radius * (RideRenderer.MAJOR_INNER + RideRenderer.TICK_OUTER) / 2f)
            .let { (x, y) -> bmp.getPixel(x.toInt(), y.toInt()) }
        assertNear("60 bpm tick lit", RideRenderer.TICK_LIT, px(60))
        assertNear("140 bpm tick lit", RideRenderer.TICK_LIT, px(140))
        assertNear("180 bpm tick dim", RideRenderer.TICK_DIM, px(180))
    }

    @Test
    fun dialAndRoundFieldsStayInsideTheField() {
        for ((w, h) in sizes) {
            val l = RideRenderer.layout(w, h)
            assertTrue("$w x $h dial left", l.cx - l.radius >= 0f)
            assertTrue("$w x $h dial top", l.cy - l.radius >= 0f)
            assertTrue("$w x $h dial bottom", l.cy + l.radius * 0.7072f <= h)
            for (f in l.fields) {
                if (f.line != null) {
                    val b = f.line!!
                    assertTrue("$w x $h line $b", b.left >= 0 && b.top >= 0 && b.right <= w && b.bottom <= h)
                    assertTrue("$w x $h line overlaps dial", b.left >= l.cx + l.radius)
                    continue
                }
                val rr = f.diameter / 2f
                assertTrue("$w x $h circle $f", f.cx - rr >= 0 && f.cy - rr >= 0 && f.cx + rr <= w + 0.5f && f.cy + rr <= h + 0.5f)
                assertTrue("$w x $h circle overlaps dial", f.cx - rr >= l.cx + l.radius || f.cy - rr >= l.cy + l.radius * 0.7f)
            }
        }
        // Status row (battery left, gear right) sits above the dial in every size.
        for ((w, h) in sizes) {
            val l = RideRenderer.layout(w, h)
            assertTrue("$w x $h status row above dial", l.statusBottom <= l.cy - l.radius + 0.5f)
            assertTrue("$w x $h status row inside", l.statusTop >= 0f)
        }
        // Full-page field: the row starts right below the Karoo's ride bar (top ~6.3 %), and the dial follows
        // straight after it, so the content sits high with the spare height at the bottom.
        val full = RideRenderer.layout(478, 721)
        assertTrue(full.statusTop >= 721 * 0.06f && full.statusTop <= 721 * 0.07f)
        assertTrue(full.cy - full.radius - full.statusBottom <= full.padding)
        // Wide half-screen field: three stacked circles; short strip: circle, line, circle.
        assertTrue(RideRenderer.layout(478, 456).fields.all { it.line == null })
        assertTrue(RideRenderer.layout(478, 228).fields[1].line != null)
    }

    @Test
    fun ticksLightUpToTheSpeedAndPointerIsRed() {
        val (w, h) = 478 to 456
        val l = RideRenderer.layout(w, h)
        val m = RideGauge.model(state()) // 28.4 of 60 km/h
        val bmp = RideRenderer.render(m, w, h, Bitmap.Config.ARGB_8888)
        fun px(pos: Float, r: Float) = RideRenderer.pointAt(l, RideRenderer.angleFor(pos), l.radius * r)
            .let { (x, y) -> bmp.getPixel(x.toInt(), y.toInt()) }
        val majorMid = (RideRenderer.MAJOR_INNER + RideRenderer.TICK_OUTER) / 2f
        assertNear("10 km/h tick lit", RideRenderer.TICK_LIT, px(10f / 60f, majorMid))
        assertNear("20 km/h tick lit", RideRenderer.TICK_LIT, px(20f / 60f, majorMid))
        assertNear("50 km/h tick dim", RideRenderer.TICK_DIM, px(50f / 60f, majorMid))
        assertNear("pointer", RideRenderer.NEEDLE, px(m.position!!, 0.88f))
    }

    @Test
    fun roundFieldsUseTheSlotColor() {
        val (w, h) = 478 to 721
        val l = RideRenderer.layout(w, h)
        val m = RideGauge.model(state())
        val bmp = RideRenderer.render(m, w, h, Bitmap.Config.ARGB_8888)
        for ((i, f) in l.fields.withIndex()) {
            val border = maxOf(2.5f, f.diameter * 0.045f)
            val x = (f.cx - f.diameter / 2f + border / 2f).toInt()
            assertNear("field ${i + 1} ring", m.slots[i].color, bmp.getPixel(x, f.cy.toInt()))
        }
    }

    @Test
    fun writesDrivetrainBatteryPreviews() {
        val cases = DrivetrainBattery.entries.map { "axs_${it.name.lowercase()}" to ShiftBattery("AXS", it) } +
            listOf(87.0, 58.0, 22.0, 6.0).map { "di2_${it.toInt()}" to ShiftBattery.di2(it) } +
            listOf("unknown" to null)
        for ((name, b) in cases) {
            val bmp = RideRenderer.render(RideGauge.model(state().copy(shiftBattery = b)), 478, 721, Bitmap.Config.ARGB_8888)
            File(outDir, "ride_battery_${name}_478x721.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
    }

    @Test
    fun distanceInTopSpot() {
        val m = RideGauge.model(state().copy(statusLeft = StatusValue.DISTANCE, statusRight = StatusValue.TO_FINISH, toFinishKm = 18.36,
            underSpeed = UnderSpeed.AVG_SPEED, avgKmh = 26.08))
        assertEquals(StatusItem.Value("61.20", "DIST km", true), m.statusLeft)
        assertEquals(StatusItem.Value("18.36", "TO FINISH km", true), m.statusRight)
        assertEquals("26.08" to "AVG", m.underSpeedText to m.underSpeedLabel)
        val mi = RideGauge.model(state().copy(statusLeft = StatusValue.DISTANCE, units = Units(true, true, true)))
        assertEquals(StatusItem.Value("38.03", "DIST mi", true), mi.statusLeft)
        assertEquals(StatusItem.Value("--", "DIST km", false), RideGauge.status(StatusValue.DISTANCE, state(null)))
    }

    @Test
    fun axsFullAndStatusSpots() {
        assertEquals("FULL", ShiftBattery.axs(0.0)!!.text)
        assertEquals("CRITICAL", ShiftBattery.axs(4.0)!!.text)
        val m = RideGauge.model(state())
        assertEquals(StatusItem.Battery(ShiftBattery("AXS", DrivetrainBattery.GOOD)), m.statusLeft)
        assertEquals(StatusItem.Value("40 / 15", "GEAR", true), m.statusRight)
        val other = RideGauge.model(
            state().copy(statusLeft = StatusValue.TEMPERATURE, statusRight = StatusValue.TO_FINISH, temperatureC = 12.34),
        )
        assertEquals(StatusItem.Value("12.3", "TEMP °C", true), other.statusLeft)
        assertEquals(StatusItem.Value("--", "TO FINISH km", false), other.statusRight)
        val none = RideGauge.model(state().copy(statusLeft = StatusValue.NONE, statusRight = StatusValue.NONE))
        assertNull(none.statusLeft)
        assertNull(none.statusRight)
    }

    @Test
    fun withoutStatusRowTheDialMovesUp() {
        for ((w, h) in sizes) {
            val with = RideRenderer.layout(w, h)
            val without = RideRenderer.layout(w, h, statusRow = false)
            assertTrue("$w x $h dial not lower", without.cy - without.radius <= with.cy - with.radius + 0.5f)
            assertTrue("$w x $h dial inside", without.cy - without.radius >= 0f && without.cy + without.radius * 0.7072f <= h)
        }
    }

    @Test
    fun lightModeUsesLightCardAndBrightColors() {
        val (w, h) = 478 to 721
        val l = RideRenderer.layout(w, h)
        val m = RideGauge.model(state().copy(light = true))
        assertEquals(RideTheme(light = true), m.theme)
        val bmp = RideRenderer.render(m, w, h, Bitmap.Config.ARGB_8888)
        assertNear("light background", m.theme.background, bmp.getPixel(2, h - 2))
        val f = l.fields[2]
        val border = maxOf(2.5f, f.diameter * 0.045f)
        // Field 3 is cadence 88 rpm: turquoise, drawn in its bright variant.
        assertNear("bright ring", RideTheme.BRIGHT_ZONES[1], bmp.getPixel((f.cx - f.diameter / 2f + border / 2f).toInt(), f.cy.toInt()))
        // Dark mode keeps the neon colours unless bright is chosen.
        assertEquals(GaugePalette.ZONES[1], RideTheme.DARK.color(GaugePalette.ZONES[1]))
        assertEquals(RideTheme.BRIGHT_ZONES[1], RideTheme(brightColors = true).color(GaugePalette.ZONES[1]))
        File(outDir, "ride_light_478x721.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun assertNear(label: String, expected: Int, actual: Int) {
        val d = abs(Color.red(expected) - Color.red(actual)) + abs(Color.green(expected) - Color.green(actual)) +
            abs(Color.blue(expected) - Color.blue(actual))
        assertTrue("$label: expected #%06X got #%06X".format(expected and 0xFFFFFF, actual and 0xFFFFFF), d < 40)
    }

    @Test
    fun miniDialsOnlyForValuesWithAScale() {
        val base = RideState(
            kmh = 30.0, scaleMaxKmh = 60, ftp = 250, gradePct = 5.0, heartRate = 130, cadenceRpm = 70, clock = "12:00",
            slots = listOf(RideSlotValue.SLOPE, RideSlotValue.HEART_RATE, RideSlotValue.CLOCK),
        )
        assertTrue(RideGauge.model(base).slots.all { it.gauge == null })
        val slots = RideGauge.model(base.copy(miniDials = true)).slots
        assertEquals(SlotGauge(-10, 20, 0.5f), slots[0].gauge)
        assertEquals(60, slots[1].gauge!!.min)
        assertEquals(200, slots[1].gauge!!.max)
        assertEquals(0.5f, slots[1].gauge!!.position!!, 1e-4f)
        assertEquals(null, slots[2].gauge)
        // Power uses the dial's FTP scale (0-500 W at FTP 250); no value = no needle.
        val p = RideGauge.slot(RideSlotValue.POWER, base.copy(miniDials = true, power = 250))
        assertEquals(SlotGauge(0, 500, 0.5f), p.gauge)
        assertEquals(null, RideGauge.slot(RideSlotValue.CADENCE, base.copy(miniDials = true, cadenceRpm = null)).gauge!!.position)
    }

    @Test
    fun classicColorsAreRealRed() {
        assertEquals(RideTheme.CLASSIC_ZONES[5], RideTheme(classic = true).color(GaugePalette.ZONES[5]))
        assertEquals(RideTheme.CLASSIC_LIGHT_ZONES[5], RideTheme(light = true, classic = true).color(GaugePalette.ZONES[5]))
        assertEquals(RideGauge.NEUTRAL, RideTheme(classic = true).color(RideGauge.NEUTRAL))
        assertEquals(true, RideGauge.model(RideState(kmh = 1.0, scaleMaxKmh = 60, classicColors = true)).theme.classic)
    }

    @Test
    fun heartRatePercentOfMax() {
        val s = RideState(kmh = 20.0, scaleMaxKmh = 60, heartRate = 150, maxHr = 182, hrZones = HeartRateZones.fromMaxHr(182), miniDials = true)
        assertEquals(82, RideGauge.hrPctMax(s))
        val slot = RideGauge.slot(RideSlotValue.HR_PCT_MAX, s)
        assertEquals("82", slot.value)
        assertEquals("HR %MAX", slot.label)
        assertEquals(GaugePalette.HR_ZONES[3], slot.color)
        assertEquals(SlotGauge(50, 100, 0.64f), slot.gauge)
        // Unknown max heart rate or no heart rate: "--".
        assertNull(RideGauge.slot(RideSlotValue.HR_PCT_MAX, s.copy(maxHr = 0)).value)
        assertNull(RideGauge.slot(RideSlotValue.HR_PCT_MAX, s.copy(heartRate = null)).value)
        assertEquals("82", (RideGauge.status(StatusValue.HR_PCT_MAX, s) as StatusItem.Value).text)
    }

    @Test
    fun gradeInTopSpotHasZoneColour() {
        val s = RideState(kmh = 20.0, scaleMaxKmh = 60, gradePct = 6.0)
        assertEquals(GaugePalette.ZONES[4], (RideGauge.status(StatusValue.GRADE, s) as StatusItem.Value).color)
        assertEquals(null, (RideGauge.status(StatusValue.GRADE, s.copy(gradePct = null)) as StatusItem.Value).color)
        assertEquals(null, (RideGauge.status(StatusValue.ALTITUDE, s) as StatusItem.Value).color)
        assertEquals(0xFF0B1020.toInt(), RideRenderer.onColor(0xFFFFE000.toInt()))
        assertEquals(0xFFFFFFFF.toInt(), RideRenderer.onColor(0xFF0050D8.toInt()))
    }

    @Test
    fun karooColoursFollowTheTrainingZoneScheme() {
        val t = RideTheme(karoo = true)
        // Power Z1 grey, Z3 green, Z6 red.
        assertEquals(RideTheme.KAROO_ZONES[0], t.color(RideGauge.powerColor(100, PowerZones.fromFtp(250))))
        assertEquals(RideTheme.KAROO_ZONES[2], t.color(RideGauge.powerColor(210, PowerZones.fromFtp(250))))
        // Heart rate 5 zones: grey, blue, green, orange, red.
        val hr = HeartRateZones.fromMaxHr(190)
        assertEquals(listOf(0, 1, 2, 4, 5).map { RideTheme.KAROO_ZONES[it] }, RideGauge.hrColors(5, karoo = true).map { t.color(it) })
        assertEquals(RideTheme.KAROO_ZONES[2], t.color(RideGauge.hrColor(hr[2].min + 1, hr, karoo = true)))
        // Flat road green, battery "good" green.
        assertEquals(RideTheme.KAROO_ZONES[2], t.color(RideGauge.slopeColor(0.5, karoo = true)))
        assertEquals(RideTheme.KAROO_ZONES[2], t.levelColor(DrivetrainBattery.GOOD.color))
        assertEquals(true, RideGauge.model(RideState(kmh = 1.0, scaleMaxKmh = 60, karooColors = true)).theme.karoo)
    }

    @Test
    fun heartRateDialGetsZoneRing() {
        val s = RideState(kmh = 20.0, scaleMaxKmh = 60, dial = DialValue.HEART_RATE, heartRate = 150, maxHr = 190, hrZones = HeartRateZones.fromMaxHr(190))
        val zones = RideGauge.model(s).ringZones
        assertEquals(5, zones.size)
        assertEquals(0f, zones.first().from, 1e-4f)
        assertEquals(1f, zones.last().to, 1e-4f)
        assertEquals(GaugePalette.HR_ZONES, zones.map { it.color })
        assertTrue(RideGauge.model(s.copy(dial = DialValue.CADENCE)).ringZones.isEmpty())
    }

    @Test
    fun triangleFieldsAreBiggerAndStayInside() {
        for ((w, h) in listOf(478 to 721, 480 to 800, 240 to 400, 320 to 533)) {
            val row = RideRenderer.layout(w, h)
            val tri = RideRenderer.layout(w, h, triangle = true)
            assertEquals(3, tri.fields.size)
            assertTrue("$w x $h bigger", tri.fields[0].diameter > row.fields[0].diameter * 1.1f)
            for (f in tri.fields) {
                assertTrue("$w x $h inside", f.cx - f.diameter / 2 >= 0 && f.cx + f.diameter / 2 <= w && f.cy + f.diameter / 2 <= h)
                // Clear of the dial ring.
                val dist = kotlin.math.hypot((f.cx - tri.cx).toDouble(), (f.cy - tri.cy).toDouble())
                assertTrue("$w x $h clear of dial", dist >= tri.radius + f.diameter / 2 - 0.5)
            }
            // Middle field on the bottom edge, below the outer two.
            assertTrue(tri.fields[1].cy > tri.fields[0].cy)
        }
        // Wide fields ignore it.
        assertEquals(RideRenderer.layout(478, 228), RideRenderer.layout(478, 228, triangle = true))
    }

    @Test
    fun writes150Previews() {
        val base = state().copy(
            heartRate = 150, maxHr = 186, power = 240, power3s = 236, ftp = 250, gradePct = 6.2,
            powerZones = PowerZones.fromFtp(250), hrZones = HeartRateZones.fromMaxHr(186),
            statusLeft = StatusValue.GRADE, statusRight = StatusValue.HR_PCT_MAX,
            slots = listOf(RideSlotValue.SLOPE, RideSlotValue.HR_PCT_MAX, RideSlotValue.POWER_3S),
        )
        val cases = listOf(
            "old_under" to base.copy(statusLabels = StatusLabels.UNDER),
            "beside" to base,
            "hidden" to base.copy(statusLabels = StatusLabels.HIDDEN),
            "karoo" to base.copy(karooColors = true),
            "karoo_hrdial" to base.copy(karooColors = true, dial = DialValue.HEART_RATE),
            "neon_hrdial" to base.copy(dial = DialValue.HEART_RATE),
            "row_minidials" to base.copy(miniDials = true, karooColors = true),
            "triangle_minidials" to base.copy(miniDials = true, karooColors = true, triangleFields = true),
            "triangle_numbers" to base.copy(triangleFields = true),
            "karoo_light" to base.copy(karooColors = true, light = true, miniDials = true),
        )
        for ((name, s) in cases) {
            val bmp = RideRenderer.render(RideGauge.model(s), 478, 721, Bitmap.Config.ARGB_8888)
            File(outDir, "v150_$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
    }

    @Test
    fun topSpotsShowHeartRatePowerAndCadence() {
        val s = state().copy(heartRate = 150, power = 240, power3s = 236, cadenceRpm = 88,
            powerZones = PowerZones.fromFtp(250), hrZones = HeartRateZones.fromMaxHr(186))
        assertEquals(StatusItem.Value("150", "HR", true, RideGauge.hrColor(150, s.hrZones)), RideGauge.status(StatusValue.HEART_RATE, s))
        assertEquals(StatusItem.Value("240", "POWER", true, RideGauge.powerColor(240, s.powerZones)), RideGauge.status(StatusValue.POWER, s))
        assertEquals("236", (RideGauge.status(StatusValue.POWER_3S, s) as StatusItem.Value).text)
        assertEquals(StatusItem.Value("88", "CADENCE", true, RideGauge.cadenceColor(88)), RideGauge.status(StatusValue.CADENCE, s))
        // No zones in the profile: plain value, no coloured block.
        assertNull((RideGauge.status(StatusValue.POWER, s.copy(powerZones = emptyList())) as StatusItem.Value).color)
        assertEquals(StatusItem.Value("--", "HR", false), RideGauge.status(StatusValue.HEART_RATE, s.copy(heartRate = null)))
    }

    @Test
    fun writesPreviews151() {
        val dir = File(outDir, "1.5.1").apply { mkdirs() }
        val base = state().copy(
            heartRate = 150, avgHeartRate = 142, maxHr = 186, power = 240, power3s = 236, avgPower = 205,
            ftp = 250, avgCadence = 86, cadenceRpm = 88, avgKmh = 26.4, gradePct = 4.2,
            powerZones = PowerZones.fromFtp(250), hrZones = HeartRateZones.fromMaxHr(186),
            slots = listOf(RideSlotValue.SLOPE, RideSlotValue.HEART_RATE, RideSlotValue.POWER_3S),
        )
        val tall = 478 to 721
        val cases = listOf(
            Triple("a_speed_red_arc", base, tall),
            Triple("b_speed_red_arc_light", base.copy(light = true), tall),
            Triple("c_cadence_red_arc", base.copy(dial = DialValue.CADENCE), tall),
            Triple("d_power_thicker_needle", base.copy(dial = DialValue.POWER), tall),
            Triple("e_top_hr_and_power", base.copy(statusLeft = StatusValue.HEART_RATE, statusRight = StatusValue.POWER,
                slots = listOf(RideSlotValue.SLOPE, RideSlotValue.CADENCE, RideSlotValue.TEMPERATURE)), tall),
            Triple("f_top_hr_and_cadence_mph", base.copy(statusLeft = StatusValue.HEART_RATE, statusRight = StatusValue.CADENCE,
                units = Units(true, true, true), slots = listOf(RideSlotValue.HEART_RATE, RideSlotValue.SLOPE, RideSlotValue.TEMPERATURE)), tall),
        )
        for ((name, s, size) in cases) {
            val bmp = RideRenderer.render(RideGauge.model(s), size.first, size.second, Bitmap.Config.ARGB_8888)
            File(dir, "$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
    }

    @Test
    fun distanceHasTwoDecimalsBelow100() {
        assertEquals("0.00", RideGauge.distanceText(0.0))
        assertEquals("4.93", RideGauge.distanceText(4.93))
        assertEquals("99.99", RideGauge.distanceText(99.99))
        assertEquals("99.99", RideGauge.distanceText(99.9949))
        for (v in listOf(Math.nextDown(99.995), 99.995, 99.9999, 100.0)) {
            assertTrue(RideGauge.distanceText(v) in setOf("99.99", "100.0"))
        }
        assertEquals("100.0", RideGauge.distanceText(100.0))
        assertEquals("123.4", RideGauge.distanceText(123.4))
        assertEquals("1000.0", RideGauge.distanceText(1000.0))
        // The limit is in the shown unit: 120 km is 74.56 mi.
        val mi = RideGauge.model(state().copy(distanceKm = 120.0, units = Units(true, true, true)))
        assertEquals("74.56 mi", mi.underSpeedText)
    }

    @Test
    fun shiftingSpotFallsBackWithoutShiftingData() {
        val noShift = state().copy(
            frontTeeth = null, rearTeeth = null, shiftBattery = null, altitudeM = 120.0, temperatureC = 8.0,
            statusLeft = StatusValue.SHIFT_BATTERY, statusRight = StatusValue.GEAR,
        )
        // No fallback chosen: as before, gear shows "--".
        assertEquals("-- / --", (RideGauge.model(noShift).statusRight as StatusItem.Value).text)
        // Fallback chosen: shown while there is no shifting data.
        val fb = noShift.copy(statusLeftFallback = StatusValue.TEMPERATURE, statusRightFallback = StatusValue.ALTITUDE)
        assertEquals("ALT m", (RideGauge.model(fb).statusRight as StatusItem.Value).label)
        assertEquals("TEMP °C", (RideGauge.model(fb).statusLeft as StatusItem.Value).label)
        // "Nothing" as fallback hides the spot.
        assertEquals(null, RideGauge.model(noShift.copy(statusRightFallback = StatusValue.NONE)).statusRight)
        // With shifting data the chosen value stays.
        val axs = fb.copy(frontTeeth = 48, rearTeeth = 17, shiftBattery = ShiftBattery("AXS", DrivetrainBattery.GOOD))
        assertEquals("48 / 17", (RideGauge.model(axs).statusRight as StatusItem.Value).text)
        assertTrue(RideGauge.model(axs).statusLeft is StatusItem.Battery)
        // A non-shifting choice ignores the fallback; shifting values are never a fallback.
        assertEquals("DIST km", (RideGauge.model(fb.copy(statusRight = StatusValue.DISTANCE, distanceKm = 5.0)).statusRight as StatusItem.Value).label)
        assertEquals(null, StatusValue.fallbackFromName("GEAR"))
        assertEquals(StatusValue.ALTITUDE, StatusValue.fallbackFromName("ALTITUDE"))
        assertEquals(null, StatusValue.FALLBACK_OPTIONS.first())
    }

    @Test
    fun gearNumberIsAChoiceNextToTeeth() {
        val s = state().copy(frontGear = 2, rearGear = 8, statusLeft = StatusValue.GEAR, statusRight = StatusValue.GEAR_NUMBER)
        assertEquals("40 / 15", (RideGauge.model(s).statusLeft as StatusItem.Value).text)
        assertEquals("2 - 8", (RideGauge.model(s).statusRight as StatusItem.Value).text)
        assertEquals("2-8", RideGauge.slot(RideSlotValue.GEAR_NUMBER, s).value)
        // Teeth known but no numbers: "--", or the fallback; a gear number is never a fallback itself.
        val none = s.copy(frontGear = null, rearGear = null)
        assertEquals("--", (RideGauge.model(none).statusRight as StatusItem.Value).text)
        // Only a rear number: just that one, without a dash.
        val rearOnly = s.copy(frontGear = null)
        assertEquals("8", (RideGauge.model(rearOnly).statusRight as StatusItem.Value).text)
        assertEquals("8", RideGauge.slot(RideSlotValue.GEAR_NUMBER, rearOnly).value)
        assertEquals(null, RideGauge.slot(RideSlotValue.GEAR_NUMBER, none).value)
        val fb = none.copy(statusRightFallback = StatusValue.ALTITUDE, altitudeM = 120.0)
        assertEquals("ALT m", (RideGauge.model(fb).statusRight as StatusItem.Value).label)
        assertEquals(null, StatusValue.fallbackFromName("GEAR_NUMBER"))
    }

    @Test
    fun writesPreviewsGearNumber() {
        val dir = File(outDir, "gear-number").apply { mkdirs() }
        val slots = listOf(RideSlotValue.SLOPE, RideSlotValue.GEAR_NUMBER, RideSlotValue.CADENCE)
        for (labels in StatusLabels.entries) for (rear in listOf(8, 12)) for ((w, h) in sizes) {
            val s = state().copy(frontGear = 2, rearGear = rear, statusRight = StatusValue.GEAR_NUMBER, statusLabels = labels, slots = slots)
            val bmp = RideRenderer.render(RideGauge.model(s), w, h, Bitmap.Config.ARGB_8888)
            File(dir, "${w}x${h}_${labels.name.lowercase()}_$rear.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
    }

    @Test
    fun writesPreviews153() {
        val dir = File(outDir, "1.5.3").apply { mkdirs() }
        val noShift = state().copy(frontTeeth = null, rearTeeth = null, shiftBattery = null, altitudeM = 120.0, temperatureC = 8.0)
        val cases = mapOf(
            "before" to noShift,
            "fallback_temp_alt" to noShift.copy(statusLeftFallback = StatusValue.TEMPERATURE, statusRightFallback = StatusValue.ALTITUDE),
            "fallback_nothing" to noShift.copy(statusLeftFallback = StatusValue.NONE, statusRightFallback = StatusValue.NONE),
            "axs_bike" to state().copy(statusLeftFallback = StatusValue.TEMPERATURE, statusRightFallback = StatusValue.ALTITUDE),
        )
        for ((name, s) in cases) for ((w, h) in sizes) {
            val bmp = RideRenderer.render(RideGauge.model(s), w, h, Bitmap.Config.ARGB_8888)
            File(dir, "${w}x${h}_$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
    }

    @Test
    fun writesPreviews152() {
        val dir = File(outDir, "1.5.2").apply { mkdirs() }
        for (km in listOf(4.93, 99.99, 123.4)) for ((w, h) in sizes) {
            val s = state().copy(
                distanceKm = km, toFinishKm = km, statusLeft = StatusValue.DISTANCE, statusRight = StatusValue.TO_FINISH,
                slots = listOf(RideSlotValue.DISTANCE, RideSlotValue.SLOPE, RideSlotValue.CADENCE),
            )
            val bmp = RideRenderer.render(RideGauge.model(s), w, h, Bitmap.Config.ARGB_8888)
            File(dir, "${w}x${h}_$km.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
    }
}
