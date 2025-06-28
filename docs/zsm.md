# ZSM

## Why ZSM
ZSM was created after searching for a simple and independent, but extendable State Machine. Multiple projects where found. 
However, they were no longer maintained or highly coupled to a framework.

## ZSM-keywords

**Action**
These are predefined actions that specify a behaviour of the states. For example: The client "accept" the quotation.
In this case accept is the action.

**State**
The available states an object can be in, most of the time these are probably enums.
For example the quotation has the states:
 - CONCEPT
 - SEND
 - ACCEPTED
 - REJECTED

**Transition**
A transitions brings together the action and the source and target state. To keep it short we call these from and to.
As there are often multiple sources that can lead to the same state it is allowed to specify multiple from states.

It is possible to execute code before or after a transition.

### Example
In this example a wrapper class is created that contains all the logic we need around ZSM. 
This is done to keep ZSM as simple as possible. Also this class make sure that there is only one ZSM specified, 
by implementing the singleton pattern. 

The example is just an example and not based on any real procedure.

First we need to implement the ZsmPlaceSupport interface on a class. 
In most case this will probably be directly on a entity.

```java
@Data
@Entity
public class Quotation implements ZsmPlaceSupport<QuotationStatus> {
    // skipped other properties
    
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

Next we use ZsmBuilder to create a zsm instance based on the defined transitions:
```java
public class QuotationZsm {
    // Define the available actions
    public static final String ACTION_CREATE = "create";
    public static final String ACTION_ACCEPT = "accept";
    public static final String ACTION_REJECT = "reject";

    private final Zsm<Quotation, QuotationStatus> zsm;
    private static QuotationZsm instance;

    // Allow to get the instance after configuration
    public static QuotationZsm getInstance() {
        if (instance == null) {
            throw new IllegalStateException("QuotationZsm is not initialized");
        }
        return instance;
    }
    
    // Create an instance if it is not available and specify the transition before and after hooks.
    public static QuotationZsm getInstance(
            ZsmTransitionBefore<Quotation, QuotationStatus> before,
            ZsmTransitionAfter<Quotation, QuotationStatus> after
    ) {
        if (instance == null) {
            instance = new QuotationZsm();
            instance.zsm.setTransitionBefore(before);
            instance.zsm.setTransitionAfter(after);
        }
        return instance;
    }

    // Return the build zsm
    public Zsm<Quotation, QuotationStatus> getZsm() {
        return zsm;
    }

    // Initialize the zsm in the constructor
    private QuotationZsm() {
        ZsmBuilder<Quotation, QuotationStatus> zsmBuilder = new ZsmBuilder<>();

        zsmBuilder
                .addTransition(
                        ACTION_CREATE,
                        Sets.newHashSet(
                                QuotationStatus.REJECTED
                        ),
                        QuotationStatus.CONCEPT
                )
                .addTransition(
                        ACTION_ACCEPT,
                        Sets.newHashSet(
                                QuotationStatus.CONCEPT
                        ),
                        QuotationStatus.ACCEPTED
                )
                .addTransition(
                        ACTION_REJECT,
                        Sets.newHashSet(
                                QuotationStatus.CONCEPT,
                                QuotationStatus.ACCEPTED
                        ),
                        QuotationStatus.REJECTED
                );
        this.zsm = zsmBuilder.build();
    }
}
```

After building this wrapper we can easily initialize it in any setup or configuration class.
```java
// Initialize QuotationZsm and make it available as a bean in Spring
@Bean
public static QuotationZsm quotationZsm() {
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

After initializing we can easily check if an action is allowed
```java
public void validateAction(Quotation quotation, QuotationStatus status) {
    boolean allowed = QuotationZsm.getInstance().can(quotation, status);
    // other logic ...
}     
```
And applying an actions is also easy.
```java
public void doAction(Quotation quotation, QuotationStatus status) {
    QuotationZsm.getInstance().apply(quotation, action);
}
```
If this action is not allowed there will be an `ZsmInvalidTransitionException` thrown.