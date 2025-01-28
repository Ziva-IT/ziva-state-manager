package nl.zivait.zsm.spring.events;

import nl.zivait.zsm.core.ZsmBuilder;
import nl.zivait.zsm.core.ZsmPlaceSupport;
import nl.zivait.zsm.core.ZsmTransitionAfter;
import nl.zivait.zsm.core.ZsmTransitionBefore;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.ApplicationEventPublisherAware;

public class ZsmSpringEventsBuilder<V extends ZsmPlaceSupport<S>, S>
        extends ZsmBuilder<V, S> implements ApplicationEventPublisherAware {

    private ApplicationEventPublisher applicationEventPublisher;

    public ZsmTransitionBefore<V, S> transitionBeforeEvent() {
        return (transition, from, to, value) -> {
            TransitionEvent<V, S> transitionEvent = new TransitionBeforeEvent<>(transition, from, to, value);
            applicationEventPublisher.publishEvent(transitionEvent);
        };
    }

    public ZsmTransitionAfter<V, S> transitionAfterEvent() {
        return (transition, from, to, value) -> {
            TransitionEvent<V, S> transitionEvent = new TransitionAfterEvent<>(transition, from, to, value);
            applicationEventPublisher.publishEvent(transitionEvent);
        };
    }

    @Override
    public void setApplicationEventPublisher(ApplicationEventPublisher applicationEventPublisher) {
        this.applicationEventPublisher = applicationEventPublisher;
    }
}
