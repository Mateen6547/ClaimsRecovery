package claimsrecovery;

import java.io.Serializable;

/**
 * Represents the final handling of an item that has not been claimed.
 * Undamaged items can be sent for handover/reuse; damaged items for recycling.
 * Author: Abdulmateen Olatilewa
 */
public class Recovery implements Serializable, Trackable {
    private static final long serialVersionUID = 1L;

    public enum Destination {
        HANDOVER_FOR_REUSE, RECYCLING
    }

    private final int recoveryId;
    private final int itemId;
    private final String itemCondition;
    private final Destination destination;
    private final String handlingNote;

    public Recovery(int recoveryId, int itemId, String itemCondition) {
        if (recoveryId <= 0 || itemId <= 0) {
            throw new IllegalArgumentException("Recovery ID and item ID must be positive.");
        }
        if (itemCondition == null || itemCondition.trim().isEmpty()) {
            throw new IllegalArgumentException("Item condition cannot be empty.");
        }

        String normalized = itemCondition.trim().toLowerCase();
        if (!normalized.equals("damaged") && !normalized.equals("undamaged")) {
            throw new IllegalArgumentException("Condition must be damaged or undamaged.");
        }

        this.recoveryId = recoveryId;
        this.itemId = itemId;
        this.itemCondition = normalized;
        this.destination = normalized.equals("undamaged")
                ? Destination.HANDOVER_FOR_REUSE : Destination.RECYCLING;
        this.handlingNote = normalized.equals("undamaged")
                ? "Suitable for handover, donation or reuse."
                : "Directed towards recycling or responsible disposal.";
    }

    public int getRecoveryId() {
        return recoveryId;
    }

    public int getItemId() {
        return itemId;
    }

    public String getItemCondition() {
        return itemCondition;
    }

    public Destination getDestination() {
        return destination;
    }

    public String getHandlingNote() {
        return handlingNote;
    }

    @Override
    public String getTrackingDetails() {
        return "Recovery #" + recoveryId + " for item #" + itemId
                + " | " + itemCondition + " | Destination: " + destination;
    }

    @Override
    public String toString() {
        return getTrackingDetails() + " | " + handlingNote;
    }
}
