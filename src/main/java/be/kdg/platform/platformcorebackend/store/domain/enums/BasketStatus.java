package be.kdg.platform.platformcorebackend.store.domain.enums;

/**
 * Represents the lifecycle state of a basket.
 * A basket is either open for modifications or already checked out.
 */
public enum BasketStatus {
    OPEN,
    CHECKED_OUT
}
