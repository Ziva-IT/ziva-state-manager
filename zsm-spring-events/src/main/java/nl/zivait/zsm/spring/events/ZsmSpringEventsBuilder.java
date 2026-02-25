package nl.zivait.zsm.spring.events;

import java.util.Collections;
import java.util.Set;
import nl.zivait.zsm.core.ZsmBuilder;
import nl.zivait.zsm.core.ZsmPlaceSupport;
import nl.zivait.zsm.core.ZsmTransitionAfter;
import nl.zivait.zsm.core.ZsmTransitionBefore;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.ApplicationEventPublisherAware;

/**
 * Extension of {@link ZsmBuilder} that publishes {@link TransitionBeforeEvent} and
 * {@link TransitionAfterEvent} to the Spring {@link ApplicationEventPublisher} on each transition.
 *
 * <p>Implements {@link ApplicationEventPublisherAware} so Spring injects the publisher
 * automatically when this class is used as a bean.
 *
 * @param <V> value type the state change is applied to
 * @param <S> state type, typically an enum
 */
public class ZsmSpringEventsBuilder<V extends ZsmPlaceSupport<S>, S>
    extends ZsmBuilder<V, S> implements ApplicationEventPublisherAware {

  private ApplicationEventPublisher applicationEventPublisher;

  @Override
  public ZsmSpringEventsBuilder<V, S> addTransition(String action, S from, S to) {
    return addTransition(action, Collections.singleton(from), to);
  }

  @Override
  public ZsmSpringEventsBuilder<V, S> addTransition(String action, Set<S> from, S to) {
    super.addTransition(action, from, to);
    return this;
  }

  @Override
  public ZsmSpringEventsBuilder<V, S> setTransitionBefore(
      ZsmTransitionBefore<V, S> transitionBefore) {
    super.setTransitionBefore(transitionBefore);
    return this;
  }

  @Override
  public ZsmSpringEventsBuilder<V, S> setTransitionAfter(
      ZsmTransitionAfter<V, S> transitionAfter) {
    super.setTransitionAfter(transitionAfter);
    return this;
  }

  /**
   * Returns a {@link ZsmTransitionBefore} hook that publishes a {@link TransitionBeforeEvent}
   * before each transition.
   *
   * @return before-transition hook that fires a Spring event
   */
  public ZsmTransitionBefore<V, S> transitionBeforeEvent() {
    return (transition, from, to, value) -> {
      TransitionEvent<V, S> event = new TransitionBeforeEvent<>(transition, from, to, value);
      applicationEventPublisher.publishEvent(event);
    };
  }

  /**
   * Returns a {@link ZsmTransitionAfter} hook that publishes a {@link TransitionAfterEvent}
   * after each transition.
   *
   * @return after-transition hook that fires a Spring event
   */
  public ZsmTransitionAfter<V, S> transitionAfterEvent() {
    return (transition, from, to, value) -> {
      TransitionEvent<V, S> event = new TransitionAfterEvent<>(transition, from, to, value);
      applicationEventPublisher.publishEvent(event);
    };
  }

  @Override
  public void setApplicationEventPublisher(ApplicationEventPublisher applicationEventPublisher) {
    this.applicationEventPublisher = applicationEventPublisher;
  }
}
