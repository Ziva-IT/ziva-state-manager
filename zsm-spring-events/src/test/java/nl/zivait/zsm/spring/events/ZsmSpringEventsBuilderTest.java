package nl.zivait.zsm.spring.events;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import nl.zivait.zsm.core.Zsm;
import nl.zivait.zsm.core.ZsmBuilder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ZsmSpringEventsBuilderTest {

  private final List<Object> publishedEvents = new ArrayList<>();
  private ZsmSpringEventsBuilder<ZsmSpringTestOrder, ZsmSpringTestOrderStatus> builder;

  @BeforeEach
  void setUp() {
    publishedEvents.clear();
    builder = new ZsmSpringEventsBuilder<>();
    builder.setApplicationEventPublisher(publishedEvents::add);
  }

  @Test
  void addTransitionWithSingleFromReturnsSameBuilderInstance() {
    ZsmBuilder<ZsmSpringTestOrder, ZsmSpringTestOrderStatus> result =
        builder.addTransition("prepare", ZsmSpringTestOrderStatus.CONCEPT, ZsmSpringTestOrderStatus.PENDING);

    assertThat(result).isSameAs(builder);
    assertThat(result).isInstanceOf(ZsmSpringEventsBuilder.class);
  }

  @Test
  void addTransitionWithSetFromReturnsSameBuilderInstance() {
    ZsmBuilder<ZsmSpringTestOrder, ZsmSpringTestOrderStatus> result =
        builder.addTransition("prepare", Set.of(ZsmSpringTestOrderStatus.CONCEPT), ZsmSpringTestOrderStatus.PENDING);

    assertThat(result).isSameAs(builder);
    assertThat(result).isInstanceOf(ZsmSpringEventsBuilder.class);
  }

  @Test
  void setTransitionBeforeReturnsSameBuilderInstance() {
    ZsmBuilder<ZsmSpringTestOrder, ZsmSpringTestOrderStatus> result =
        builder.setTransitionBefore((transition, from, to, value) -> {});

    assertThat(result).isSameAs(builder);
    assertThat(result).isInstanceOf(ZsmSpringEventsBuilder.class);
  }

  @Test
  void setTransitionAfterReturnsSameBuilderInstance() {
    ZsmBuilder<ZsmSpringTestOrder, ZsmSpringTestOrderStatus> result =
        builder.setTransitionAfter((transition, from, to, value) -> {});

    assertThat(result).isSameAs(builder);
    assertThat(result).isInstanceOf(ZsmSpringEventsBuilder.class);
  }

  @Test
  void transitionBeforeEventPublishesTransitionBeforeEventOnApply() {
    Zsm<ZsmSpringTestOrder, ZsmSpringTestOrderStatus> zsm = builder
        .addTransition("prepare", ZsmSpringTestOrderStatus.CONCEPT, ZsmSpringTestOrderStatus.PENDING)
        .setTransitionBefore(builder.transitionBeforeEvent())
        .build();

    zsm.apply(new ZsmSpringTestOrder(ZsmSpringTestOrderStatus.CONCEPT), "prepare");

    assertThat(publishedEvents).hasSize(1);
    assertThat(publishedEvents.get(0)).isInstanceOf(TransitionBeforeEvent.class);
  }

  @Test
  void transitionAfterEventPublishesTransitionAfterEventOnApply() {
    Zsm<ZsmSpringTestOrder, ZsmSpringTestOrderStatus> zsm = builder
        .addTransition("prepare", ZsmSpringTestOrderStatus.CONCEPT, ZsmSpringTestOrderStatus.PENDING)
        .setTransitionAfter(builder.transitionAfterEvent())
        .build();

    zsm.apply(new ZsmSpringTestOrder(ZsmSpringTestOrderStatus.CONCEPT), "prepare");

    assertThat(publishedEvents).hasSize(1);
    assertThat(publishedEvents.get(0)).isInstanceOf(TransitionAfterEvent.class);
  }

  @Test
  @SuppressWarnings("unchecked")
  void transitionBeforeEventContainsCorrectData() {
    ZsmSpringTestOrder order = new ZsmSpringTestOrder(ZsmSpringTestOrderStatus.CONCEPT);

    Zsm<ZsmSpringTestOrder, ZsmSpringTestOrderStatus> zsm = builder
        .addTransition("prepare", ZsmSpringTestOrderStatus.CONCEPT, ZsmSpringTestOrderStatus.PENDING)
        .setTransitionBefore(builder.transitionBeforeEvent())
        .build();

    zsm.apply(order, "prepare");

    TransitionBeforeEvent<ZsmSpringTestOrder, ZsmSpringTestOrderStatus> event =
        (TransitionBeforeEvent<ZsmSpringTestOrder, ZsmSpringTestOrderStatus>) publishedEvents.get(0);

    assertThat(event.getTransition().getAction()).isEqualTo("prepare");
    assertThat(event.getFrom()).isEqualTo(ZsmSpringTestOrderStatus.CONCEPT);
    assertThat(event.getTo()).isEqualTo(ZsmSpringTestOrderStatus.PENDING);
    assertThat(event.getValue()).isSameAs(order);
  }

  @Test
  @SuppressWarnings("unchecked")
  void transitionAfterEventContainsCorrectData() {
    ZsmSpringTestOrder order = new ZsmSpringTestOrder(ZsmSpringTestOrderStatus.CONCEPT);

    Zsm<ZsmSpringTestOrder, ZsmSpringTestOrderStatus> zsm = builder
        .addTransition("prepare", ZsmSpringTestOrderStatus.CONCEPT, ZsmSpringTestOrderStatus.PENDING)
        .setTransitionAfter(builder.transitionAfterEvent())
        .build();

    zsm.apply(order, "prepare");

    TransitionAfterEvent<ZsmSpringTestOrder, ZsmSpringTestOrderStatus> event =
        (TransitionAfterEvent<ZsmSpringTestOrder, ZsmSpringTestOrderStatus>) publishedEvents.get(0);

    assertThat(event.getTransition().getAction()).isEqualTo("prepare");
    assertThat(event.getFrom()).isEqualTo(ZsmSpringTestOrderStatus.CONCEPT);
    assertThat(event.getTo()).isEqualTo(ZsmSpringTestOrderStatus.PENDING);
    assertThat(event.getValue()).isSameAs(order);
  }

  @Test
  void transitionBeforeEventIsFiredBeforeStateChange() {
    ZsmSpringTestOrder order = new ZsmSpringTestOrder(ZsmSpringTestOrderStatus.CONCEPT);
    List<ZsmSpringTestOrderStatus> statusAtEventTime = new ArrayList<>();

    ZsmSpringEventsBuilder<ZsmSpringTestOrder, ZsmSpringTestOrderStatus> localBuilder =
        new ZsmSpringEventsBuilder<>();
    localBuilder.setApplicationEventPublisher(event -> statusAtEventTime.add(order.getZsmPlace()));

    Zsm<ZsmSpringTestOrder, ZsmSpringTestOrderStatus> zsm = localBuilder
        .addTransition("prepare", ZsmSpringTestOrderStatus.CONCEPT, ZsmSpringTestOrderStatus.PENDING)
        .setTransitionBefore(localBuilder.transitionBeforeEvent())
        .build();

    zsm.apply(order, "prepare");

    assertThat(statusAtEventTime).containsExactly(ZsmSpringTestOrderStatus.CONCEPT);
    assertThat(order.getZsmPlace()).isEqualTo(ZsmSpringTestOrderStatus.PENDING);
  }

  @Test
  void transitionAfterEventIsFiredAfterStateChange() {
    ZsmSpringTestOrder order = new ZsmSpringTestOrder(ZsmSpringTestOrderStatus.CONCEPT);
    List<ZsmSpringTestOrderStatus> statusAtEventTime = new ArrayList<>();

    ZsmSpringEventsBuilder<ZsmSpringTestOrder, ZsmSpringTestOrderStatus> localBuilder =
        new ZsmSpringEventsBuilder<>();
    localBuilder.setApplicationEventPublisher(event -> statusAtEventTime.add(order.getZsmPlace()));

    Zsm<ZsmSpringTestOrder, ZsmSpringTestOrderStatus> zsm = localBuilder
        .addTransition("prepare", ZsmSpringTestOrderStatus.CONCEPT, ZsmSpringTestOrderStatus.PENDING)
        .setTransitionAfter(localBuilder.transitionAfterEvent())
        .build();

    zsm.apply(order, "prepare");

    assertThat(statusAtEventTime).containsExactly(ZsmSpringTestOrderStatus.PENDING);
    assertThat(order.getZsmPlace()).isEqualTo(ZsmSpringTestOrderStatus.PENDING);
  }

  @Test
  void bothBeforeAndAfterEventsArePublishedInOrder() {
    Zsm<ZsmSpringTestOrder, ZsmSpringTestOrderStatus> zsm = builder
        .addTransition("prepare", ZsmSpringTestOrderStatus.CONCEPT, ZsmSpringTestOrderStatus.PENDING)
        .setTransitionBefore(builder.transitionBeforeEvent())
        .setTransitionAfter(builder.transitionAfterEvent())
        .build();

    zsm.apply(new ZsmSpringTestOrder(ZsmSpringTestOrderStatus.CONCEPT), "prepare");

    assertThat(publishedEvents).hasSize(2);
    assertThat(publishedEvents.get(0)).isInstanceOf(TransitionBeforeEvent.class);
    assertThat(publishedEvents.get(1)).isInstanceOf(TransitionAfterEvent.class);
  }
}
