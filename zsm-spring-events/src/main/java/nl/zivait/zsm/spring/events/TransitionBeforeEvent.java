package nl.zivait.zsm.spring.events;

import nl.zivait.zsm.core.ZsmPlaceSupport;
import nl.zivait.zsm.core.ZsmTransition;

public class TransitionBeforeEvent<V extends ZsmPlaceSupport<S>, S> extends TransitionEvent<V, S> {

    public TransitionBeforeEvent(ZsmTransition<S> transition, S from, S to, V value) {
        super(transition, from, to, value);
    }
}
