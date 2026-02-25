package nl.zivait.zsm.core;

/**
 * Hook called after a state transition has been applied.
 *
 * @param <V> value type the state change is applied to
 * @param <S> state type
 */
@FunctionalInterface
public interface ZsmTransitionAfter<V, S> {

  /**
   * Called after the state change is made.
   *
   * @param transition the transition that was applied
   * @param from the previous state
   * @param to the new state
   * @param value the value that was transitioned
   */
  void after(ZsmTransition<S> transition, S from, S to, V value);
}
