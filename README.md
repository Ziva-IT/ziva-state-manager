# Ziva IT State Manager (ZSM)

[![Build](https://github.com/Ziva-IT/ziva-state-manager/actions/workflows/build.yml/badge.svg)](https://github.com/Ziva-IT/ziva-state-manager/actions/workflows/build.yml)
[![Maven Central](https://img.shields.io/maven-central/v/nl.zivait.zsm/zsm-core)](https://central.sonatype.com/artifact/nl.zivait.zsm/zsm-core)
[![License](https://img.shields.io/badge/license-Apache%202.0-blue.svg)](LICENSE)

A lightweight, framework-independent Java state machine library. No annotations, no classpath scanning — just a builder, named transitions, and two optional hooks.

## Installation

**Gradle**
```groovy
implementation 'nl.zivait.zsm:zsm-core:0.1.0'

// Optional Spring event integration
implementation 'nl.zivait.zsm:zsm-spring-events:0.1.0'
```

**Maven**
```xml
<dependency>
    <groupId>nl.zivait.zsm</groupId>
    <artifactId>zsm-core</artifactId>
    <version>0.1.0</version>
</dependency>

<!-- Optional Spring event integration -->
<dependency>
    <groupId>nl.zivait.zsm</groupId>
    <artifactId>zsm-spring-events</artifactId>
    <version>0.1.0</version>
</dependency>
```

## Quick start

Implement `ZsmPlaceSupport` on your stateful object:

```java
public class Quotation implements ZsmPlaceSupport<QuotationStatus> {
    private QuotationStatus status = QuotationStatus.CONCEPT;

    @Override public QuotationStatus getZsmPlace() { return status; }
    @Override public void setZsmPlace(QuotationStatus s) { this.status = s; }
}
```

Build the state machine once (e.g. as a singleton or Spring bean):

```java
Zsm<Quotation, QuotationStatus> zsm = new ZsmBuilder<Quotation, QuotationStatus>()
        .addTransition("accept", QuotationStatus.CONCEPT, QuotationStatus.ACCEPTED)
        .addTransition("reject", Set.of(QuotationStatus.CONCEPT, QuotationStatus.ACCEPTED), QuotationStatus.REJECTED)
        .setTransitionBefore((transition, from, to, value) -> { /* called before state change */ })
        .setTransitionAfter((transition, from, to, value) -> { /* called after state change */ })
        .build();
```

Check and apply transitions:

```java
boolean allowed = zsm.can(quotation, "accept");             // false if not in CONCEPT
zsm.apply(quotation, "accept");                             // throws ZsmInvalidTransitionException if not allowed
List<String> actions = zsm.getActions(quotation.getZsmPlace()); // e.g. ["accept", "reject"]
```

## Spring events

The `zsm-spring-events` module provides `ZsmSpringEventsBuilder`, which extends `ZsmBuilder` and implements `ApplicationEventPublisherAware`. It publishes `TransitionBeforeEvent` / `TransitionAfterEvent` to the Spring `ApplicationEventPublisher` on every transition.

```java
@Bean
public Zsm<Quotation, QuotationStatus> quotationZsm(ZsmSpringEventsBuilder<Quotation, QuotationStatus> builder) {
    return builder
            .addTransition("accept", QuotationStatus.CONCEPT, QuotationStatus.ACCEPTED)
            .addTransition("reject", Set.of(QuotationStatus.CONCEPT, QuotationStatus.ACCEPTED), QuotationStatus.REJECTED)
            .setTransitionBefore(builder.transitionBeforeEvent())
            .setTransitionAfter(builder.transitionAfterEvent())
            .build();
}

@Bean
public ZsmSpringEventsBuilder<Quotation, QuotationStatus> quotationZsmBuilder() {
    return new ZsmSpringEventsBuilder<>();
}
```

Listen for events anywhere in your application context:

```java
@EventListener
public void onAfter(TransitionAfterEvent<Quotation, QuotationStatus> event) {
    // event.getFrom(), event.getTo(), event.getValue(), event.getTransition()
}
```

## Documentation

See [docs/zsm.md](docs/zsm.md) for a full example including before/after hooks and the Spring events module.

## Contributing

Issues and pull requests are welcome, see [docs/CONTRIBUTING.md](docs/CONTRIBUTING.md). Report security problems as described in [docs/SECURITY.md](docs/SECURITY.md).

## License

Apache License 2.0 — see [LICENSE](LICENSE).
