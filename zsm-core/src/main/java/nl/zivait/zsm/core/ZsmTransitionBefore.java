package nl.zivait.zsm.core;

@FunctionalInterface
public interface ZsmTransitionBefore<V, S> {
    void before(ZsmTransition<S> transition, S from, S to, V value);
}
