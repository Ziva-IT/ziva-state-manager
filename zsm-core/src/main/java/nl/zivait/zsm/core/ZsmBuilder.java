package nl.zivait.zsm.core;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Fluent builder for constructing a {@link Zsm} instance with transitions and optional hooks.
 *
 * @param <V> value type the state change is applied to
 * @param <S> state type, typically an enum
 */
public class ZsmBuilder<V extends ZsmPlaceSupport<S>, S> {

  private final Map<String, ZsmTransition<S>> transitionMap = new HashMap<>();
  private ZsmTransitionBefore<V, S> transitionBefore;
  private ZsmTransitionAfter<V, S> transitionAfter;

  /**
   * Add a transition with a single allowed source state.
   *
   * @param action the action name, for example "publish"
   * @param from the allowed source state
   * @param to the target state
   *
   * @return this builder
   * @since 0.0.3
   */
  public ZsmBuilder<V, S> addTransition(String action, S from, S to) {
    return addTransition(action, Collections.singleton(from), to);
  }

  /**
   * Add a transition with multiple allowed source states.
   *
   * @param action the action name, for example "publish"
   * @param from the set of allowed source states
   * @param to the target state
   *
   * @return this builder
   * @since 0.0.3
   */
  public ZsmBuilder<V, S> addTransition(String action, Set<S> from, S to) {
    transitionMap.put(action, new ZsmTransition<>(action, from, to));
    return this;
  }

  /**
   * Set the hook that is called before each state transition.
   *
   * @param transitionBefore hook to execute before the transition
   *
   * @return this builder
   * @since 0.0.3
   */
  public ZsmBuilder<V, S> setTransitionBefore(ZsmTransitionBefore<V, S> transitionBefore) {
    this.transitionBefore = transitionBefore;
    return this;
  }

  /**
   * Set the hook that is called after each state transition.
   *
   * @param transitionAfter hook to execute after the transition
   *
   * @return this builder
   * @since 0.0.3
   */
  public ZsmBuilder<V, S> setTransitionAfter(ZsmTransitionAfter<V, S> transitionAfter) {
    this.transitionAfter = transitionAfter;
    return this;
  }

  /**
   * Build and return the configured {@link Zsm} instance.
   *
   * @return the configured state machine
   * @since 0.0.3
   */
  public Zsm<V, S> build() {
    Zsm<V, S> zsm = new Zsm<>(transitionMap);
    zsm.setTransitionBefore(transitionBefore);
    zsm.setTransitionAfter(transitionAfter);
    return zsm;
  }
}
