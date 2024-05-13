package nl.zivait.zsm.core;

import java.util.Set;

/**
 * Transition class that contains the information about the transition
 * @param <S>
 */
public class ZsmTransition<S> {
    private final String action;
    private final Set<S> fromPlaces;
    private final S toPlace;

    /**
     * Create a new transition
     * @param action the name of the action, for example process
     * @param from the from states allowed for this action, for example [CONCEPT, PUBLISHED]
     * @param to the end state, for example [PROCESSED]
     * @since 0.0.3
     */
    public ZsmTransition(String action, Set<S> from, S to) {
        this.action = action;
        this.fromPlaces = from;
        this.toPlace = to;
    }

    /**
     * Retrieve the name of the action for this transition
     * @return name of the action
     * @since 0.0.3
     */
    public String getAction() {
        return action;
    }

    /**
     * Retrieve the to place of this transition
     * @return to state
     * @since 0.0.3
     */
    public S getToPlace() {
        return toPlace;
    }

    /**
     * Retrieve the allowed from states
     * @return Set of places
     * @since 0.0.3
     */
    public Set<S> getFromPlaces() {
        return fromPlaces;
    }

    /**
     * Check if the given state is supported by this transition
     * @param from from state
     * @return true if it is supported
     * @since 0.0.3
     */
    public boolean can(S from) {
        return fromPlaces.contains(from);
    }
}
