package nl.zivait.zsm.core;

import org.slf4j.Logger;

import java.util.*;

import static org.slf4j.LoggerFactory.getLogger;

public class ZsmBuilder<V extends ZsmPlaceSupport<S>, S> {
    private static final Logger LOGGER = getLogger(ZsmBuilder.class);
    private ZsmTransitionBefore<V, S> transitionBefore;
    private ZsmTransitionAfter<V, S> transitionAfter;
    private final Map<String, ZsmTransition<S>> transitionMap = new HashMap<>();

    public ZsmBuilder<V, S> addTransition(String action, S from, S to) {
        return addTransition(action, Collections.singleton(from), to);
    }

    public ZsmBuilder<V, S> addTransition(String name, Set<S> from, S to) {
        this.transitionMap.put(name, new ZsmTransition<>(name, from, to));
        return this;
    }

    public List<String> getActions(S state) {
        List<String> transitions = new ArrayList<>();
        this.transitionMap.forEach((key, value) -> {
            if(value.can(state)) {
                transitions.add(value.getName());
            }
        });

        return transitions;
    }

    public ZsmBuilder<V, S> setTransitionBefore(ZsmTransitionBefore<V,S> transitionBefore) {
        this.transitionBefore = transitionBefore;
        return this;
    }

    public ZsmBuilder<V, S> setTransitionAfter(ZsmTransitionAfter<V,S> transitionAfter) {
        this.transitionAfter = transitionAfter;
        return this;
    }

    public boolean can(V value, String action) {
        if (!this.transitionMap.containsKey(action)) {
            LOGGER.error("Could not find transition '{}' for value: {} ", action, value);
            return false;
        }
        return transitionMap.get(action).can(value.getZsmPlace());
    }

    public synchronized void apply(V value, String action) {
        if (!can(value, action)) {
            throw new ZsmInvalidTransitionException("Invalid transition occurred with action: " + action);
        }

        ZsmTransition<S> transition = transitionMap.get(action);

        S fromPlace = value.getZsmPlace();
        S toPlace = transition.getToPlace();

        if (this.transitionBefore != null) {
            this.transitionBefore.before(transition, fromPlace, toPlace, value);
        }

        value.setZsmPlace(toPlace);

        if (this.transitionAfter != null) {
            this.transitionAfter.after(transition, fromPlace, toPlace, value);
        }
    }
}
