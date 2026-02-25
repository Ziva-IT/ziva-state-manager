package nl.zivait.zsm.core;

import java.util.Set;

/**
 * Holds the definition of a single state transition: a named action, the set of allowed
 * source states, and the target state.
 *
 * @param <S> state type
 */
public class ZsmTransition<S> {

  private final String action;
  private final Set<S> fromPlaces;
  private final S toPlace;

  /**
   * Creates a new transition.
   *
   * @param action the name of the action, for example "publish"
   * @param from the set of allowed source states
   * @param to the target state
   * @since 0.0.3
   */
  public ZsmTransition(String action, Set<S> from, S to) {
    this.action = action;
    this.fromPlaces = from;
    this.toPlace = to;
  }

  /**
   * Retrieve the name of the action for this transition.
   *
   * @return name of the action
   * @since 0.0.3
   */
  public String getAction() {
    return action;
  }

  /**
   * Retrieve the target state of this transition.
   *
   * @return target state
   * @since 0.0.3
   */
  public S getToPlace() {
    return toPlace;
  }

  /**
   * Retrieve the set of allowed source states for this transition.
   *
   * @return set of allowed source states
   * @since 0.0.3
   */
  public Set<S> getFromPlaces() {
    return fromPlaces;
  }

  /**
   * Check whether the given state is an allowed source for this transition.
   *
   * @param from the current state
   *
   * @return true if the transition is allowed from this state
   * @since 0.0.3
   */
  public boolean can(S from) {
    return fromPlaces.contains(from);
  }
}
