package com.karson.todoapp.logic;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.karson.todoapp.model.Item;
import com.karson.todoapp.model.RepeatRule;

import org.junit.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Every-N-weeks rules: weeks are Sunday-to-Saturday calendar weeks, whatever day the task is on. */
public class RepeatWeeksTest {

    // 2026-12-14 is a Monday.

    @Test
    public void singleDay_isAlways14DaysApart() {
        LocalDate day = LocalDate.of(2026, 1, 1);
        for (int i = 0; i < 800; i++, day = day.plusDays(1)) {
            Item t = task(day.toString(), 2, day.getDayOfWeek().getValue() % 7);
            assertEquals(day.plusDays(14).toString(), RepeatRules.nextOccurrenceDate(t));
        }
    }

    @Test
    public void severalDays_skipTheOffWeek() {
        Item t = task("2026-12-14", 2, 1, 3);
        assertEquals(Arrays.asList("2026-12-16", "2026-12-28", "2026-12-30", "2027-01-11"), complete(t, 4));
    }

    @Test
    public void sundayAndSaturday_areTheSameWeek() {
        Item t = task("2026-12-13", 2, 0, 6);
        assertEquals(Arrays.asList("2026-12-19", "2026-12-27", "2027-01-02"), complete(t, 3));
    }

    @Test
    public void previewMatchesWhatCompletingGives() {
        Item t = task("2026-12-16", 2, 1, 3);
        List<String> preview = new ArrayList<>();
        for (Item o : RepeatRules.getOccurrences(t, "2026-12-16", "2027-01-13", "2026-12-16")) preview.add(o.dueDate);
        assertEquals(preview, complete(t, preview.size()));
    }

    @Test
    public void postponedWithinTheWeek_keepsTheRhythm() {
        // A Tuesday task due 12-15, postponed to Wednesday.
        assertEquals("2026-12-29", RepeatRules.nextOccurrenceDate(task("2026-12-16", 2, 2)));
    }

    @Test
    public void everyWeek_isUnchanged() {
        assertEquals(Arrays.asList("2026-12-16", "2026-12-21", "2026-12-23"), complete(task("2026-12-14", 1, 1, 3), 3));
    }

    @Test
    public void firstDate_isTheNextChosenDayEvenInTheFollowingWeek() {
        Item t = task("2026-12-17", 2, 1);
        assertEquals("2026-12-21", RepeatRules.nextValidStartDate("2026-12-17", t.repeatRule, t));
        assertEquals("2026-12-14", RepeatRules.nextValidStartDate("2026-12-14", t.repeatRule, t));
    }

    @Test
    public void firstDate_isNullWhenTheRuleStopsFirstOrHasNoDays() {
        Item t = task("2026-12-16", 2, 2);
        t.repeatRule.stopDate = "2026-12-21";
        assertNull(RepeatRules.nextValidStartDate("2026-12-16", t.repeatRule, t));
        t.repeatRule.stopDate = "2026-12-22";
        assertEquals("2026-12-22", RepeatRules.nextValidStartDate("2026-12-16", t.repeatRule, t));
        Item none = task("2026-12-16", 2);
        assertNull(RepeatRules.nextValidStartDate("2026-12-16", none.repeatRule, none));
    }

    @Test
    public void hasRepeatDays_needsAtLeastOneDay() {
        assertTrue(RepeatRules.hasRepeatDays(task("2026-12-16", 2, 2).repeatRule));
        assertFalse(RepeatRules.hasRepeatDays(task("2026-12-16", 2).repeatRule));
        RepeatRule monthly = new RepeatRule();
        monthly.unit = "month";
        assertFalse(RepeatRules.hasRepeatDays(monthly));
        monthly.monthPattern = "weekday"; // falls back to the first Sunday
        assertTrue(RepeatRules.hasRepeatDays(monthly));
    }

    /** Complete the task {@code times} times, returning each date it moves to. */
    private static List<String> complete(Item t, int times) {
        List<Item> tasks = new ArrayList<>(Arrays.asList(t));
        List<String> dates = new ArrayList<>();
        for (int i = 0; i < times; i++) {
            TaskActions.completeRepeating(tasks, t, "2026-12-14");
            dates.add(t.dueDate);
        }
        return dates;
    }

    private static Item task(String due, int interval, Integer... days) {
        RepeatRule r = new RepeatRule();
        r.interval = interval;
        r.unit = "week";
        r.daysOfWeek = Arrays.asList(days);
        Item t = new Item();
        t.id = "t1";
        t.text = "Bins";
        t.dueDate = due;
        t.repeatRule = r;
        return t;
    }
}
