package nl.zivait.zsm.core;

import org.assertj.core.util.Sets;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ZsmBuilderTest {
    private Zsm<ZsmTestOrder, ZsmTestOrderStatus> zsm;

    @BeforeEach
    void setUp() {
        ZsmBuilder<ZsmTestOrder, ZsmTestOrderStatus> zsmBuilder = new ZsmBuilder<>();
        zsmBuilder = zsmBuilder
                .addTransition("prepare", ZsmTestOrderStatus.CONCEPT, ZsmTestOrderStatus.PENDING)
                .addTransition("complete", ZsmTestOrderStatus.IN_PROGRESS, ZsmTestOrderStatus.COMPLETED)
                .addTransition("concept", Sets.set(
                        ZsmTestOrderStatus.PENDING,
                        ZsmTestOrderStatus.CANCELLED
                ), ZsmTestOrderStatus.CONCEPT);
        this.zsm = zsmBuilder.build();
    }

    @Test
    void shouldAllowTransitionState() {
        ZsmTestOrder order = new ZsmTestOrder();
        order.setStatus(ZsmTestOrderStatus.CONCEPT);

        boolean assign = zsm.can(order, "prepare");
        assertThat(assign).isTrue();
    }

    @Test
    void shouldNotAllowTransitionState() {
        ZsmTestOrder order = new ZsmTestOrder();
        order.setStatus(ZsmTestOrderStatus.PENDING);

        boolean assign = zsm.can(order, "prepare");
        assertThat(assign).isFalse();
    }

    @Test
    void shouldAllowAction() {
        List<String> possibleActions = zsm.getActions(ZsmTestOrderStatus.CONCEPT);

        boolean assign = possibleActions.contains("prepare");

        assertThat(assign).isTrue();
    }

    @Test
    void shouldNotAllowAction() {
        List<String> possibleActions = zsm.getActions(ZsmTestOrderStatus.PENDING);

        boolean assign = possibleActions.contains("prepare");

        assertThat(assign).isFalse();
    }

    @Test
    void shouldUpdateEntityAfterTransition() {
        ZsmTestOrder order = new ZsmTestOrder();
        order.setStatus(ZsmTestOrderStatus.CONCEPT);

        boolean assign = zsm.can(order, "prepare");
        assertThat(assign).isTrue();

        zsm.apply(order, "prepare");
        assertThat(order.getStatus()).isEqualTo(ZsmTestOrderStatus.PENDING);
    }

    @Test
    void shouldNotUpdateEntityAfterTransitionWithException() {
        ZsmTestOrder order = new ZsmTestOrder();
        order.setStatus(ZsmTestOrderStatus.CANCELLED);

        boolean assign = zsm.can(order, "complete");
        assertThat(assign).isFalse();

        ZsmInvalidTransitionException thrown = assertThrows(
                ZsmInvalidTransitionException.class,
                () -> zsm.apply(order, "complete"),
                "Expected apply() to throw, but it didn't"
        );

        assertThat(order.getStatus()).isEqualTo(ZsmTestOrderStatus.CANCELLED);
        assertThat(thrown).isNotNull();
        assertThat(thrown.getMessage()).isEqualTo("Invalid transition occurred with action: complete");
    }

    @Test
    void shouldNotAllowInvalidTransitionName() {
        ZsmTestOrder order = new ZsmTestOrder();

        boolean assign = zsm.can(order, "wrong");
        assertThat(assign).isFalse();
    }

    @Test
    void shouldTriggerTransitionBefore() {
        ZsmTestOrder order = new ZsmTestOrder();
        order.setStatus(ZsmTestOrderStatus.CONCEPT);

        AtomicBoolean beforeTransition = new AtomicBoolean(false);
        zsm.setTransitionBefore((transition, from, to, value) -> {
            assertThat(transition).isNotNull();
            assertThat(transition.getAction()).isEqualTo("prepare");
            assertThat(value).isNotNull();
            assertThat(value).isInstanceOf(ZsmTestOrder.class);
            assertThat(value.getStatus()).isEqualTo(ZsmTestOrderStatus.CONCEPT);
            assertThat(from).isEqualTo(ZsmTestOrderStatus.CONCEPT);
            assertThat(to).isEqualTo(ZsmTestOrderStatus.PENDING);

            beforeTransition.set(true);
        });

        boolean assign = zsm.can(order, "prepare");
        assertThat(assign).isTrue();

        assertThat(beforeTransition.get()).isFalse();

        zsm.apply(order, "prepare");
        assertThat(order.getStatus()).isEqualTo(ZsmTestOrderStatus.PENDING);
        assertThat(beforeTransition.get()).isTrue();
    }

    @Test
    void shouldTriggerTransitionAfter() {
        ZsmTestOrder order = new ZsmTestOrder();
        order.setStatus(ZsmTestOrderStatus.CONCEPT);

        AtomicBoolean afterTransition = new AtomicBoolean(false);
        zsm.setTransitionAfter((transition, from, to, value) -> {
            assertThat(transition).isNotNull();
            assertThat(transition.getAction()).isEqualTo("prepare");
            assertThat(value).isNotNull();
            assertThat(value).isInstanceOf(ZsmTestOrder.class);
            assertThat(value.getStatus()).isEqualTo(ZsmTestOrderStatus.PENDING);
            assertThat(from).isEqualTo(ZsmTestOrderStatus.CONCEPT);
            assertThat(to).isEqualTo(ZsmTestOrderStatus.PENDING);

            afterTransition.set(true);
        });

        boolean assign = zsm.can(order, "prepare");
        assertThat(assign).isTrue();

        assertThat(afterTransition.get()).isFalse();

        zsm.apply(order, "prepare");
        assertThat(order.getStatus()).isEqualTo(ZsmTestOrderStatus.PENDING);
        assertThat(afterTransition.get()).isTrue();
    }
}