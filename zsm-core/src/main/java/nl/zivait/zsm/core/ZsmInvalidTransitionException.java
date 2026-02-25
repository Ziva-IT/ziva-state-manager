package nl.zivait.zsm.core;

/**
 * Thrown when an action is applied that is not allowed from the current state.
 */
public class ZsmInvalidTransitionException extends RuntimeException {

  /**
   * Constructs a new exception with the given message.
   *
   * @param message detail message
   */
  public ZsmInvalidTransitionException(String message) {
    super(message);
  }
}
