package io.github.heatwaveqc.tyr.library.state;

import com.mojang.serialization.Codec;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.Set;

/** Existing string-decimal and insertion-ordered list/set encodings. Product owns field names and schema. */
public final class StateCodecs {
    private StateCodecs(){}
    public static final Codec<BigDecimal> DECIMAL_STRING=Codec.STRING.xmap(BigDecimal::new,BigDecimal::toPlainString);
    public static final Codec<Set<String>> ORDERED_STRING_SET=Codec.STRING.listOf().xmap(LinkedHashSet::new,ArrayList::new);
}
