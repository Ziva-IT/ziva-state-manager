package nl.zivait.zsm.core;

/**
 * Defines that the implemented object supports a ZSM place (state).
 *
 * @param <S> state type
 */
public interface ZsmPlaceSupport<S> {

  /**
   * Retrieve the current state.
   *
   * @return state
   * @since 0.0.3
   */
  S getZsmPlace();

  /**
   * Set the new state when the action is applied.
   *
   * @param newState the new state
   * @since 0.0.3
   */
  void setZsmPlace(S newState);
}
