package nl.zivait.zsm.spring.events;

import nl.zivait.zsm.core.ZsmPlaceSupport;
import nl.zivait.zsm.core.ZsmTransition;

/**
 * Published by {@link ZsmSpringEventsBuilder} immediately before a state transition is applied.
 *
 * @param <V> value type the state change is applied to
 * @param <S> state type
 */
public class TransitionBeforeEvent<V extends ZsmPlaceSupport<S>, S> extends TransitionEvent<V, S> {

  /**
   * Constructs a new before-transition event.
   *
   * @param transition the transition about to be applied
   * @param from the current state
   * @param to the target state
   * @param value the value being transitioned
   */
  public TransitionBeforeEvent(ZsmTransition<S> transition, S from, S to, V value) {
    super(transition, from, to, value);
  }
}
