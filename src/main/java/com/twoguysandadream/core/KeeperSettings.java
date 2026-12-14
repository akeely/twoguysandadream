package com.twoguysandadream.core;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/**
 * The keeper rules for a league: how much contracts grow, the available contract types, and the starting prices for
 * free agent pickups by position.
 *
 * @param increase The multiplier applied to a player's cost for each keeper year.
 * @param locked Whether the commissioner has locked keeper changes for the league.
 * @param slots The configured contract types.
 * @param faPrices The starting cost for free agent pickups, keyed by position.
 */
public record KeeperSettings(BigDecimal increase, boolean locked, List<KeeperSlot> slots,
        Map<String, BigDecimal> faPrices) {

    public KeeperSettings {
        slots = slots == null ? List.of() : List.copyOf(slots);
        faPrices = faPrices == null ? Map.of() : Map.copyOf(faPrices);
    }

    /**
     * The configured contract types, ordered by their maximum length and given page letters starting at A. This is the
     * same ordering the legacy contract page used.
     */
    public List<KeeperContractType> contractTypes() {

        List<KeeperSlot> ordered = new ArrayList<>(slots);
        ordered.sort(Comparator.comparingInt(KeeperSlot::maxYears).reversed()
                .thenComparingInt(KeeperSlot::minYears));

        List<KeeperContractType> types = new ArrayList<>(ordered.size());
        for (int i = 0; i < ordered.size(); i++) {
            KeeperSlot slot = ordered.get(i);
            types.add(new KeeperContractType(String.valueOf((char) ('A' + i)), slot.minYears(), slot.maxYears(),
                    slot.contracts()));
        }
        return List.copyOf(types);
    }

    /**
     * The total number of contracts a team may use.
     */
    public int totalContracts() {

        return slots.stream().mapToInt(KeeperSlot::contracts).sum();
    }

    /**
     * The longest contract allowed by any type.
     */
    public int maxYears() {

        return slots.stream().mapToInt(KeeperSlot::maxYears).max().orElse(1);
    }
}
