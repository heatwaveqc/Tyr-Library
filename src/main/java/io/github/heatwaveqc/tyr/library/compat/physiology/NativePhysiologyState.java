package io.github.heatwaveqc.tyr.library.compat.physiology;

import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;

/** Immutable native provider facts, independent of consumer admission and gameplay policy. */
public final class NativePhysiologyState {
    private NativePhysiologyState(){}
    public enum Form {
        JAWR_VAMPIRE, JAWR_WEREWOLF, GOETY_LICH, FORBIDDEN_MAGIC_LICH,
        CAVE_DRAGON, FOREST_DRAGON, SEA_DRAGON
    }

    /** ABSENT includes a provider mod that is not installed; UNKNOWN means a loaded
     * provider could not be reliably observed. Never map UNKNOWN to ABSENT. */
    public enum Presence { PRESENT, ABSENT, UNKNOWN }

    /** An immutable, complete record of all supported provider states. */
    public record Snapshot(Map<Form, Presence> states) {
        public Snapshot {
            Objects.requireNonNull(states, "states");
            EnumMap<Form, Presence> verified = new EnumMap<>(Form.class);
            for (Form form : Form.values()) {
                Presence state = states.get(form);
                if (state == null)
                    throw new IllegalArgumentException("Missing observation: " + form);
                verified.put(form, state);
            }
            states = Map.copyOf(verified);
        }

        public Presence get(Form form) {
            return states.get(Objects.requireNonNull(form, "form"));
        }

        public boolean hasUnknown() {
            return states.values().stream().anyMatch(p -> p == Presence.UNKNOWN);
        }

        public static Snapshot allAbsent() {
            EnumMap<Form, Presence> absent = new EnumMap<>(Form.class);
            for (Form form : Form.values()) absent.put(form, Presence.ABSENT);
            return new Snapshot(absent);
        }
    }

}
