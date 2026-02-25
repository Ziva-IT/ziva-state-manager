package nl.zivait.zsm.core;

/**
 * Hook called before a state transition is applied.
 *
 * @param <V> value type the state change is applied to
 * @param <S> state type
 */
@FunctionalInterface
public interface ZsmTransitionBefore<V, S> {

  /**
   * Called before the state change is made.
   *
   * @param transition the transition being applied
   * @param from the current state
   * @param to the target state
   * @param value the value being transitioned
   */
  void before(ZsmTransition<S> transition, S from, S to, V value);
}
