package nl.zivait.zsm.spring.events;

import nl.zivait.zsm.core.ZsmPlaceSupport;
import nl.zivait.zsm.core.ZsmTransition;

public class TransitionEvent<V extends ZsmPlaceSupport<S>, S> {
    private final ZsmTransition<S> transition;
    private final S from;
    private final S to;
    private final V value;

    public TransitionEvent(ZsmTransition<S> transition, S from, S to, V value) {
        this.transition = transition;
        this.from = from;
        this.to = to;
        this.value = value;
    }

    public ZsmTransition<S> getTransition() {
        return transition;
    }

    public S getFrom() {
        return from;
    }

    public S getTo() {
        return to;
    }

    public V getValue() {
        return value;
    }
}