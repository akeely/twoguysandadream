package com.twoguysandadream.core;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * The keeper cost rules shared by the contract and tag pages.
 */
public final class KeeperCosts {

    private static final BigDecimal TEN = new BigDecimal("10");
    private static final BigDecimal HALF = new BigDecimal("0.5");
    private static final BigDecimal TAG_INCREASE = new BigDecimal("1.2");

    private KeeperCosts() {}

    /**
     * The cost of keeping a player for one more year. Costs under ten dollars round to the nearest fifty cents, and
     * always increase; larger costs round up to the next dollar.
     */
    public static BigDecimal nextCost(BigDecimal currentCost, BigDecimal increase) {

        BigDecimal temp = currentCost.multiply(increase);

        if (temp.compareTo(TEN) < 0) {
            BigDecimal floored = temp.setScale(0, RoundingMode.FLOOR);
            BigDecimal fraction = temp.subtract(floored);
            int firstDecimal = fraction.movePointRight(1).intValue();
            boolean moreThanATenth = fraction.compareTo(BigDecimal.valueOf(firstDecimal).movePointLeft(1)) != 0;

            if (firstDecimal <= 5 && (firstDecimal > 0 || moreThanATenth)) {
                BigDecimal rounded = floored.add(HALF);
                // A fifty-cent player must still go up, even if rounding would keep the same cost.
                return rounded.compareTo(currentCost) == 0 ? rounded.add(HALF) : rounded;
            }
            return temp.setScale(0, RoundingMode.CEILING);
        }

        return temp.setScale(0, RoundingMode.CEILING);
    }

    /**
     * The cost to keep a player for one through the given number of years, starting with this year's cost.
     */
    public static List<BigDecimal> schedule(BigDecimal currentCost, BigDecimal increase, int years) {

        List<BigDecimal> costs = new ArrayList<>();
        if (years <= 0) {
            return costs;
        }

        BigDecimal cost = currentCost;
        costs.add(cost);
        for (int year = 1; year < years; year++) {
            cost = nextCost(cost, increase);
            costs.add(cost);
        }
        return costs;
    }

    /**
     * The qualifying offer for a franchise or transition tag: a twenty percent raise, or the league-wide average for
     * the player's position, whichever is higher.
     */
    public static BigDecimal tagCost(BigDecimal currentCost, BigDecimal positionAverage) {

        BigDecimal raised = currentCost.multiply(TAG_INCREASE).setScale(0, RoundingMode.CEILING);
        if (positionAverage != null && positionAverage.compareTo(raised) > 0) {
            return positionAverage;
        }
        return raised;
    }

    /**
     * The first position in a player's position string, e.g. {@code 2B} for {@code 2B/SS}.
     */
    public static String primaryPosition(String positions) {

        if (positions == null) {
            return "";
        }

        String primary = positions;
        for (int i = 0; i < primary.length(); i++) {
            char c = primary.charAt(i);
            if (c == '|' || c == '/' || c == ',') {
                primary = primary.substring(0, i);
                break;
            }
        }
        return primary.trim().toUpperCase(Locale.ROOT);
    }
}
