package io.github.heatwaveqc.tyr.library.transaction;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/** Pure receipt history operations; caller owns identity format, authorization and durable commit. */
public final class ReceiptHistory {
    private ReceiptHistory(){}
    public static <T> List<T> appendRecent(List<T> prior,T receipt,int limit){
        if(limit<1)throw new IllegalArgumentException("Invalid history limit");
        var next=new ArrayList<>(prior);next.add(Objects.requireNonNull(receipt));
        while(next.size()>limit)next.removeFirst();
        return List.copyOf(next);
    }
    public static <T> Set<T> appendRecent(Set<T> prior,T receipt,int limit){
        if(limit<1)throw new IllegalArgumentException("Invalid history limit");
        var next=new LinkedHashSet<>(prior);next.add(Objects.requireNonNull(receipt));
        while(next.size()>limit){var oldest=next.iterator();oldest.next();oldest.remove();}
        return Collections.unmodifiableSet(next);
    }
    /** Never evict permanent receipts; duplicates or exhausted capacity reject the claim. */
    public static <T> Optional<List<T>> claimOnce(List<T> prior,T receipt,int limit){
        Objects.requireNonNull(receipt);
        if(limit<1)throw new IllegalArgumentException("Invalid history limit");
        if(prior.contains(receipt)||prior.size()>=limit)return Optional.empty();
        var next=new ArrayList<>(prior);next.add(receipt);return Optional.of(List.copyOf(next));
    }
}
