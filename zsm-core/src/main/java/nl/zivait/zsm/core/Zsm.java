package nl.zivait.zsm.core;

import org.slf4j.Logger;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.slf4j.LoggerFactory.getLogger;

/**
 * The Ziva IT State Machine (ZSM)
 * @param <V> Value to which the state change is applied
 * @param <S> State object like an enum
 */
public class Zsm<V extends ZsmPlaceSupport<S>, S> {
    private static final Logger LOGGER = getLogger(Zsm.class);
    private ZsmTransitionBefore<V, S> transitionBefore;
    private ZsmTransitionAfter<V, S> transitionAfter;
    private final Map<String, ZsmTransition<S>> transitionMap = new HashMap<>();

    /**
     * Get the map with the available transitions between states
     * @return Map of transitions
     * @since 0.0.3
     */
    public Map<String, ZsmTransition<S>> getTransitionMap() {
        return transitionMap;
    }

    /**
     * Retrieve the actions which are available for the given state
     * @param state the state
     * @return List of action names
     * @since 0.0.3
     */
    public List<String> getActions(S state) {
        return this.transitionMap.values()
                .stream()
                .filter(sZsmTransition -> sZsmTransition.can(state))
                .map(ZsmTransition::getAction)
                .toList();
    }

    /**
     * Set the transition before hook which is called before the transition to the new state is made
     * @param transitionBefore function which is executed
     * @since 0.0.3
     */
    public void setTransitionBefore(ZsmTransitionBefore<V, S> transitionBefore) {
        this.transitionBefore = transitionBefore;
    }

    /**
     * Set the transition after hook which is called after the transition to the new state is made
     * @param transitionAfter function which is executed
     * @since 0.0.3
     */
    public void setTransitionAfter(ZsmTransitionAfter<V, S> transitionAfter) {
        this.transitionAfter = transitionAfter;
    }

    /**
     * Check if the given action can be applied to the value
     * @param value Value to which the state change is applied
     * @param action Name of the action
     * @return true if it is allowed, else false
     * @since 0.0.3
     */
    public boolean can(V value, String action) {
        if (!this.transitionMap.containsKey(action)) {
            LOGGER.error("Could not find transition '{}' for value: {} ", action, value);
            return false;
        }
        return transitionMap.get(action).can(value.getZsmPlace());
    }

    /**
     * Apply the action to the value, if it is not allowed there will be an ZsmInvalidTransitionException thrown
     * @param value Value to which the state change is applied
     * @param action Name of the action
     * @since 0.0.3
     */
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
