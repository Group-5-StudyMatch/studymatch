package upt.group5.studymatch.service;

import java.util.ArrayList;
import java.util.List;

import upt.group5.studymatch.exception.InvalidGroupConfigurationException;

public class GroupSizeDistributor {

    public static List<Integer> distribute(int n) {

        // rejects totals that cannot form a group
        if (n < 4) {
            throw new InvalidGroupConfigurationException(n);
        }

        // calculates the number of groups
        int g = (int) Math.ceil(n / 5.0);

        // calculates the minimum size of each group
        int base = n / g;

        // rejects distributions with groups smaller than 4
        if (base < 4) {
            throw new InvalidGroupConfigurationException(n);
        }

        // calculates how many groups receive an extra student
        int remainder = n % g;

        List<Integer> groupSizes = new ArrayList<>();

        // distributes the students across the groups
        for (int i = 0; i < g; i++) {
            if (i < remainder) {
                groupSizes.add(base + 1);
            } else {
                groupSizes.add(base);
            }
        }

        return groupSizes;
    }
}