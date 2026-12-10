package com.karson.todoapp.logic;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import com.karson.todoapp.model.Item;
import com.karson.todoapp.model.RepeatRule;

import org.junit.Test;

import java.util.Arrays;

/** Tests for {@link RepeatRules#resumeDate}: pausing a repeating task until a date. */
public class RepeatPauseTest {

    @Test
    public void daily_resumesOnThePickedDay() {
        Item t = task("2026-12-09", rule(1, "day"));
        assertEquals("2026-12-20", RepeatRules.resumeDate(t, "2026-12-20"));
    }

    @Test
    public void everyThreeDays_keepsTheRhythm() {
        // 12-09, 12-12, 12-15, 12-18, 12-21 ...
        Item t = task("2026-12-09", rule(3, "day"));
        assertEquals("2026-12-21", RepeatRules.resumeDate(t, "2026-12-19"));
        assertEquals("2026-12-18", RepeatRules.resumeDate(t, "2026-12-18"));
    }

    @Test
    public void weeklyOnDays_landsOnNextScheduledWeekday() {
        // 2026-12-09 is a Wednesday; rule is Mon/Wed. Resume Thu 12-17 -> Mon 12-21.
        RepeatRule r = rule(1, "week");
        r.daysOfWeek = Arrays.asList(1, 3);
        Item t = task("2026-12-09", r);
        assertEquals("2026-12-21", RepeatRules.resumeDate(t, "2026-12-17"));
    }

    @Test
    public void everyTwoWeeks_keepsOriginalPhase() {
        // Wednesdays every 2 weeks from 12-09: 12-23, 01-06 ... Resume 12-24 skips the off week 12-30.
        RepeatRule r = rule(2, "week");
        r.daysOfWeek = Arrays.asList(3);
        Item t = task("2026-12-09", r);
        assertEquals("2027-01-06", RepeatRules.resumeDate(t, "2026-12-24"));
    }

    @Test
    public void monthlyOnDays() {
        RepeatRule r = rule(1, "month");
        r.daysOfMonth = Arrays.asList(1, 15);
        Item t = task("2026-12-01", r);
        assertEquals("2027-01-01", RepeatRules.resumeDate(t, "2026-12-16"));
    }

    @Test
    public void stopDateBeforeResume_returnsNull() {
        RepeatRule r = rule(1, "day");
        r.stopDate = "2026-12-15";
        Item t = task("2026-12-09", r);
        assertNull(RepeatRules.resumeDate(t, "2026-12-20"));
        assertEquals("2026-12-15", RepeatRules.resumeDate(t, "2026-12-15"));
    }

    @Test
    public void event_usesStartDate() {
        Item t = task(null, rule(7, "day"));
        t.type = "event";
        t.startDate = "2026-12-09";
        assertEquals("2026-12-23", RepeatRules.resumeDate(t, "2026-12-17"));
    }

    @Test
    public void notRepeating_returnsNull() {
        assertNull(RepeatRules.resumeDate(task("2026-12-09", null), "2026-12-20"));
    }

    private static RepeatRule rule(int interval, String unit) {
        RepeatRule r = new RepeatRule();
        r.interval = interval;
        r.unit = unit;
        return r;
    }

    private static Item task(String due, RepeatRule rule) {
        Item t = new Item();
        t.id = "t1";
        t.text = "Water plants";
        t.dueDate = due;
        t.repeatRule = rule;
        return t;
    }
}
