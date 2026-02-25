# ZSM

## Why ZSM
ZSM was created after searching for a simple and independent, but extendable State Machine. Multiple projects where found.
However, they were no longer maintained or highly coupled to a framework.

## ZSM keywords

**Action**
These are predefined actions that specify a behaviour of the states. For example: The client "accept" the quotation.
In this case `accept` is the action.

**State**
The available states an object can be in, most of the time these are probably enums.
For example the quotation has the states:
 - CONCEPT
 - SEND
 - ACCEPTED
 - REJECTED

**Transition**
A transition brings together the action and the source and target state. To keep it short we call these `from` and `to`.
As there are often multiple sources that can lead to the same state, it is allowed to specify multiple `from` states.

It is possible to execute code before or after a transition using hooks.

---

## Core usage (`zsm-core`)

### 1. Implement `ZsmPlaceSupport` on your domain object

In most cases this will be directly on an entity.

```java
@Data
@Entity
public class Quotation implements ZsmPlaceSupport<QuotationStatus> {
    // other properties omitted

    private QuotationStatus status = QuotationStatus.CONCEPT;

    @Override
    public QuotationStatus getZsmPlace() {
        return this.status;
    }

    @Override
    public void setZsmPlace(QuotationStatus newState) {
        this.status = newState;
    }
}
```

### 2. Build the state machine

Use `ZsmBuilder` to define transitions and (optionally) before/after hooks. Build it once and keep it as a singleton or Spring bean.

```java
public static final String ACTION_CREATE = "create";
public static final String ACTION_ACCEPT = "accept";
public static final String ACTION_REJECT = "reject";

Zsm<Quotation, QuotationStatus> zsm = new ZsmBuilder<Quotation, QuotationStatus>()
        .addTransition(ACTION_CREATE, QuotationStatus.REJECTED, QuotationStatus.CONCEPT)
        .addTransition(ACTION_ACCEPT, QuotationStatus.CONCEPT, QuotationStatus.ACCEPTED)
        .addTransition(ACTION_REJECT,
                Set.of(QuotationStatus.CONCEPT, QuotationStatus.ACCEPTED),
                QuotationStatus.REJECTED)
        .setTransitionBefore((transition, from, to, quotation) -> {
            // called before the state change, e.g. validation or logging
        })
        .setTransitionAfter((transition, from, to, quotation) -> {
            // called after the state change, e.g. persist or notify
        })
        .build();
```

### 3. Check and apply transitions

```java
// Check whether an action is currently allowed
boolean allowed = zsm.can(quotation, ACTION_ACCEPT);

// Apply an action — throws ZsmInvalidTransitionException if not allowed
zsm.apply(quotation, ACTION_ACCEPT);

// Get all actions available from the current state
List<String> actions = zsm.getActions(quotation.getZsmPlace()); // e.g. ["accept", "reject"]
```

### 4. Using a wrapper class (optional pattern)

For larger projects it can be convenient to encapsulate the state machine in a dedicated class:

```java
public class QuotationZsm {
    public static final String ACTION_CREATE = "create";
    public static final String ACTION_ACCEPT = "accept";
    public static final String ACTION_REJECT = "reject";

    private static QuotationZsm instance;
    private final Zsm<Quotation, QuotationStatus> zsm;

    private QuotationZsm(
            ZsmTransitionBefore<Quotation, QuotationStatus> before,
            ZsmTransitionAfter<Quotation, QuotationStatus> after
    ) {
        this.zsm = new ZsmBuilder<Quotation, QuotationStatus>()
                .addTransition(ACTION_CREATE, QuotationStatus.REJECTED, QuotationStatus.CONCEPT)
                .addTransition(ACTION_ACCEPT, QuotationStatus.CONCEPT, QuotationStatus.ACCEPTED)
                .addTransition(ACTION_REJECT,
                        Set.of(QuotationStatus.CONCEPT, QuotationStatus.ACCEPTED),
                        QuotationStatus.REJECTED)
                .setTransitionBefore(before)
                .setTransitionAfter(after)
                .build();
    }

    public static QuotationZsm getInstance() {
        if (instance == null) {
            throw new IllegalStateException("QuotationZsm is not initialized");
        }
        return instance;
    }

    public static QuotationZsm getInstance(
            ZsmTransitionBefore<Quotation, QuotationStatus> before,
            ZsmTransitionAfter<Quotation, QuotationStatus> after
    ) {
        if (instance == null) {
            instance = new QuotationZsm(before, after);
        }
        return instance;
    }

    public Zsm<Quotation, QuotationStatus> getZsm() {
        return zsm;
    }
}
```

Initialize it once (e.g. in a Spring `@Configuration` class):

```java
@Bean
public QuotationZsm quotationZsm() {
    return QuotationZsm.getInstance(
            (transition, from, to, quotation) -> {
                // transition before logic
            },
            (transition, from, to, quotation) -> {
                // transition after logic
            }
    );
}
```

Then use it anywhere:

```java
boolean allowed = quotationZsm.getZsm().can(quotation, QuotationZsm.ACTION_ACCEPT);
quotationZsm.getZsm().apply(quotation, QuotationZsm.ACTION_ACCEPT);
```

---

## Spring events module (`zsm-spring-events`)

The `zsm-spring-events` module provides `ZsmSpringEventsBuilder`, which extends `ZsmBuilder` and implements `ApplicationEventPublisherAware`. It publishes `TransitionBeforeEvent` and `TransitionAfterEvent` (both subclasses of `TransitionEvent`) to the Spring `ApplicationEventPublisher` automatically when a transition occurs.

### 1. Declare the builder as a Spring bean

Because `ZsmSpringEventsBuilder` implements `ApplicationEventPublisherAware`, Spring will inject the `ApplicationEventPublisher` automatically when the bean is created.

```java
@Configuration
public class QuotationZsmConfig {

    @Bean
    public Zsm<Quotation, QuotationStatus> quotationZsm(ZsmSpringEventsBuilder<Quotation, QuotationStatus> builder) {
        return builder
                .addTransition("create", QuotationStatus.REJECTED, QuotationStatus.CONCEPT)
                .addTransition("accept", QuotationStatus.CONCEPT, QuotationStatus.ACCEPTED)
                .addTransition("reject",
                        Set.of(QuotationStatus.CONCEPT, QuotationStatus.ACCEPTED),
                        QuotationStatus.REJECTED)
                .setTransitionBefore(builder.transitionBeforeEvent())
                .setTransitionAfter(builder.transitionAfterEvent())
                .build();
    }

    @Bean
    public ZsmSpringEventsBuilder<Quotation, QuotationStatus> quotationZsmBuilder() {
        return new ZsmSpringEventsBuilder<>();
    }
}
```

### 2. Listen for transition events

```java
@Component
public class QuotationTransitionListener {

    @EventListener
    public void onBefore(TransitionBeforeEvent<Quotation, QuotationStatus> event) {
        // Called before the state change
        // event.getTransition() — the ZsmTransition being applied
        // event.getFrom()       — the current state
        // event.getTo()         — the target state
        // event.getValue()      — the Quotation instance
    }

    @EventListener
    public void onAfter(TransitionAfterEvent<Quotation, QuotationStatus> event) {
        // Called after the state change
    }
}
```

### Event class hierarchy

```
TransitionEvent<V, S>
├── TransitionBeforeEvent<V, S>
└── TransitionAfterEvent<V, S>
```

All three expose `getTransition()`, `getFrom()`, `getTo()`, and `getValue()`.
