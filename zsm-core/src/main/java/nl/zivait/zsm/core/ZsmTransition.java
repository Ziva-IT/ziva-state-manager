package nl.zivait.zsm.core;

import java.util.Set;

public class ZsmTransition<S> {
    private final String name;
    private final Set<S> fromPlaces;
    private final S toPlace;

    public ZsmTransition(String name, Set<S> from, S to) {
        this.name = name;
        this.fromPlaces = from;
        this.toPlace = to;
    }

    public String getName() {
        return name;
    }

    public S getToPlace() {
        return toPlace;
    }
    public Set getFromPlaces() {
        return fromPlaces;
    }

    public boolean can(S from) {
        return fromPlaces.contains(from);
    }
}
