package claimsrecovery;

import java.io.Serializable;

/**
 * Abstract parent class containing information shared by claim records.
 * Claim extends this class to demonstrate inheritance.
 * Author: Abdulmateen Olatilewa
 */
public abstract class ClaimRecord implements Serializable {
    private static final long serialVersionUID = 1L;

    private final int claimId;
    private final int itemId;
    private final String claimantName;

    public ClaimRecord(int claimId, int itemId, String claimantName) {
        if (claimId <= 0 || itemId <= 0) {
            throw new IllegalArgumentException("Claim ID and item ID must be positive.");
        }
        if (claimantName == null || claimantName.trim().isEmpty()) {
            throw new IllegalArgumentException("Claimant name cannot be empty.");
        }
        this.claimId = claimId;
        this.itemId = itemId;
        this.claimantName = claimantName.trim();
    }

    public int getClaimId() {
        return claimId;
    }

    public int getItemId() {
        return itemId;
    }

    public String getClaimantName() {
        return claimantName;
    }

    // Subclasses must provide their own description of the record.
    public abstract String getRecordDetails();

    public abstract String getStatus();
}
