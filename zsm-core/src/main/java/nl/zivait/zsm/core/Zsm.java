package nl.zivait.zsm.core;

import static org.slf4j.LoggerFactory.getLogger;

import java.util.List;
import java.util.Map;
import org.slf4j.Logger;

/**
 * The Ziva IT State Machine (ZSM).
 *
 * @param <V> value type the state change is applied to
 * @param <S> state type, typically an enum
 */
public class Zsm<V extends ZsmPlaceSupport<S>, S> {

  private static final Logger LOGGER = getLogger(Zsm.class);
  private ZsmTransitionBefore<V, S> transitionBefore;
  private ZsmTransitionAfter<V, S> transitionAfter;
  private final Map<String, ZsmTransition<S>> transitionMap;

  Zsm(Map<String, ZsmTransition<S>> transitions) {
    this.transitionMap = Map.copyOf(transitions);
  }

  /**
   * Get the map of all registered transitions.
   *
   * @return map of transitions keyed by action name
   * @since 0.0.3
   */
  public Map<String, ZsmTransition<S>> getTransitionMap() {
    return transitionMap;
  }

  /**
   * Retrieve the action names that are available from the given state.
   *
   * @param state the current state
   *
   * @return list of available action names
   * @since 0.0.3
   */
  public List<String> getActions(S state) {
    return this.transitionMap.values()
        .stream()
        .filter(tr -> tr.can(state))
        .map(ZsmTransition::getAction)
        .toList();
  }

  /**
   * Set the hook that is called before each state transition.
   *
   * @param transitionBefore hook to execute before the transition
   * @since 0.0.3
   */
  public void setTransitionBefore(ZsmTransitionBefore<V, S> transitionBefore) {
    this.transitionBefore = transitionBefore;
  }

  /**
   * Set the hook that is called after each state transition.
   *
   * @param transitionAfter hook to execute after the transition
   * @since 0.0.3
   */
  public void setTransitionAfter(ZsmTransitionAfter<V, S> transitionAfter) {
    this.transitionAfter = transitionAfter;
  }

  /**
   * Check whether the given action can be applied to the value from its current state.
   *
   * @param value the stateful value
   * @param action name of the action
   *
   * @return true if the action is allowed, false otherwise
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
   * Apply the action to the value. Throws {@link ZsmInvalidTransitionException} if the action
   * is not allowed from the current state.
   *
   * @param value the stateful value
   * @param action name of the action
   *
   * @throws ZsmInvalidTransitionException if the transition is not allowed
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
