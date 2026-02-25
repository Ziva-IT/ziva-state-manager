package nl.zivait.zsm.spring.events;

import nl.zivait.zsm.core.ZsmPlaceSupport;
import nl.zivait.zsm.core.ZsmTransition;

/**
 * Published by {@link ZsmSpringEventsBuilder} immediately after a state transition is applied.
 *
 * @param <V> value type the state change is applied to
 * @param <S> state type
 */
public class TransitionAfterEvent<V extends ZsmPlaceSupport<S>, S> extends TransitionEvent<V, S> {

  /**
   * Constructs a new after-transition event.
   *
   * @param transition the transition that was applied
   * @param from the previous state
   * @param to the new state
   * @param value the value that was transitioned
   */
  public TransitionAfterEvent(ZsmTransition<S> transition, S from, S to, V value) {
    super(transition, from, to, value);
  }
}
