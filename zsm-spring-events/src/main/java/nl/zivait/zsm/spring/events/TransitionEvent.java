package nl.zivait.zsm.spring.events;

import nl.zivait.zsm.core.ZsmPlaceSupport;
import nl.zivait.zsm.core.ZsmTransition;

/**
 * Base event published by {@link ZsmSpringEventsBuilder} when a state transition occurs.
 *
 * @param <V> value type the state change is applied to
 * @param <S> state type
 */
public class TransitionEvent<V extends ZsmPlaceSupport<S>, S> {

  private final ZsmTransition<S> transition;
  private final S from;
  private final S to;
  private final V value;

  /**
   * Constructs a new transition event.
   *
   * @param transition the transition that occurred
   * @param from the state before the transition
   * @param to the state after the transition
   * @param value the value that was transitioned
   */
  public TransitionEvent(ZsmTransition<S> transition, S from, S to, V value) {
    this.transition = transition;
    this.from = from;
    this.to = to;
    this.value = value;
  }

  /**
   * Returns the transition that occurred.
   *
   * @return the transition
   */
  public ZsmTransition<S> getTransition() {
    return transition;
  }

  /**
   * Returns the state before the transition.
   *
   * @return the source state
   */
  public S getFrom() {
    return from;
  }

  /**
   * Returns the state after the transition.
   *
   * @return the target state
   */
  public S getTo() {
    return to;
  }

  /**
   * Returns the value that was transitioned.
   *
   * @return the transitioned value
   */
  public V getValue() {
    return value;
  }
}
