package nl.zivait.zsm.core;

@FunctionalInterface
public interface ZsmTransitionAfter<V, S> {
    void after(ZsmTransition<S> transition, S from, S to, V value);
}
