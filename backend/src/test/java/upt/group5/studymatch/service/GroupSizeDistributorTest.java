package upt.group5.studymatch.service;

import org.junit.jupiter.api.Test;
import upt.group5.studymatch.exception.InvalidGroupConfigurationException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class GroupSizeDistributorTest {

    @Test
    void shouldDistribute23Students() {
        assertEquals(
                List.of(5, 5, 5, 4, 4),
                GroupSizeDistributor.distribute(23)
        );
    }

    @Test
    void shouldDistribute8Students() {
        assertEquals(
                List.of(4, 4),
                GroupSizeDistributor.distribute(8)
        );
    }

    @Test
    void shouldDistribute9Students() {
        assertEquals(
                List.of(5, 4),
                GroupSizeDistributor.distribute(9)
        );
    }

    @Test
    void shouldDistribute4Students() {
        assertEquals(
                List.of(4),
                GroupSizeDistributor.distribute(4)
        );
    }

    @Test
    void shouldDistribute5Students() {
        assertEquals(
                List.of(5),
                GroupSizeDistributor.distribute(5)
        );
    }

    @Test
    void shouldValidateAllTotalsFrom0To60() {

        List<Integer> invalidTotals = new ArrayList<>();

        // tests every number of students from 0 to 60
        for (int n = 0; n <= 60; n++) {

            List<Integer> groupSizes;

            try {
                groupSizes = GroupSizeDistributor.distribute(n);

            } catch (InvalidGroupConfigurationException exception) {

                // records the rejected total
                invalidTotals.add(n);

                // verifies the exception message
                assertEquals(
                        "Cannot build groups of 4 or 5 for "
                                + n + " students",
                        exception.getMessage()
                );

                continue;
            }

            // verifies that at least one group was created
            assertFalse(groupSizes.isEmpty());

            // verifies that all students were distributed
            int total = 0;

            for (int size : groupSizes) {
                total += size;

                // verifies that every group has 4 or 5 students
                assertTrue(
                        size == 4 || size == 5,
                        "Invalid group size for " + n + " students"
                );
            }

            assertEquals(
                    n, total,
                    "Incorrect total for " + n + " students"
            );

            // verifies that group sizes differ by at most 1
            int min = Collections.min(groupSizes);
            int max = Collections.max(groupSizes);

            assertTrue(max - min <= 1);

            // verifies the expected number of groups
            int expectedGroups = (int) Math.ceil(n / 5.0);

            assertEquals(expectedGroups, groupSizes.size());

            // verifies that larger groups appear first
            for (int i = 1; i < groupSizes.size(); i++) {
                assertTrue(
                        groupSizes.get(i - 1) >= groupSizes.get(i)
                );
            }
        }

        // verifies that exactly these totals were rejected
        assertEquals(
                List.of(0, 1, 2, 3, 6, 7, 11),
                invalidTotals
        );
    }

    @Test
    void shouldRejectNegativeTotal() {

        // verifies that negative totals are also rejected
        assertThrows(
                InvalidGroupConfigurationException.class,
                () -> GroupSizeDistributor.distribute(-1)
        );
    }
}