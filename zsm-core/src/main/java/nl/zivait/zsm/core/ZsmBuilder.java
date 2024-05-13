package nl.zivait.zsm.core;

import java.util.Collections;
import java.util.Set;

/**
 * ZsmBuilder helps you build the state machine
 * @param <V> Value to which the state change is applied
 * @param <S> State object like an enum
 */
public class ZsmBuilder<V extends ZsmPlaceSupport<S>, S> {
    private final Zsm<V, S> zsm = new Zsm<>();

    /**
     * Add an transaction to the state manager
     * @param action the action of the transition, for example publish
     * @param from the from status, for example CONCEPT
     * @param to the to status, for example PUBLISHED
     * @return the current builder
     * @since 0.0.3
     */
    public ZsmBuilder<V, S> addTransition(String action, S from, S to) {
        return addTransition(action, Collections.singleton(from), to);
    }

    /**
     * Add a transaction to the state manager
     * @param action the action of the transition, for example publish
     * @param from the from status, for example CONCEPT
     * @param to the to status, for example PUBLISHED
     * @return the current builder
     * @since 0.0.3
     */
    public ZsmBuilder<V, S> addTransition(String action, Set<S> from, S to) {
        zsm.getTransitionMap().put(action, new ZsmTransition<>(action, from, to));
        return this;
    }

    /**
     * Set the transition before hook which is called before the transition to the new state is made
     * @param transitionBefore function which is executed
     * @return the current builder
     * @since 0.0.3
     */
    public ZsmBuilder<V, S> setTransitionBefore(ZsmTransitionBefore<V, S> transitionBefore) {
        zsm.setTransitionBefore(transitionBefore);
        return this;
    }

    /**
     * Set the transition after hook which is called after the transition to the new state is made
     * @param transitionAfter function which is executed
     * @return the current builder
     * @since 0.0.3
     */
    public ZsmBuilder<V, S> setTransitionAfter(ZsmTransitionAfter<V, S> transitionAfter) {
        zsm.setTransitionAfter(transitionAfter);
        return this;
    }

    /**
     * Build the state manager and return it
     * @return the state manager (zsm)
     * @since 0.0.3
     */
    public Zsm<V, S> build() {
        return zsm;
    }
}
