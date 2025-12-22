package be.kdg.platform.platformcorebackend.common.domain.exceptions;

/**
 * Base exception for domain rule violations and business logic errors.
 * <p>
 * Thrown when domain invariants are violated or business rules are not satisfied.
 */
public class DomainException extends RuntimeException {

    public DomainException(String message) {
        super(message);
    }

    public DomainException(String message, Throwable cause) {
        super(message, cause);
    }
}
