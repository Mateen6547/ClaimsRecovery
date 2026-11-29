package claimsrecovery;

/**
 * Represents a user's claim for a found item.
 * Inherits common information from ClaimRecord and implements Trackable.
 * Author: Abdulmateen Olatilewa
 */
public class Claim extends ClaimRecord implements Trackable {
    private static final long serialVersionUID = 1L;

    public enum Status {
        PENDING, APPROVED, REJECTED, CANCELLED
    }

    private final String ownershipEvidence;
    private Status status;
    private String decisionNote;

    public Claim(int claimId, int itemId, String claimantName,
                 String ownershipEvidence) {
        super(claimId, itemId, claimantName);

        if (ownershipEvidence == null || ownershipEvidence.trim().isEmpty()) {
            throw new IllegalArgumentException("Ownership evidence cannot be empty.");
        }

        this.ownershipEvidence = ownershipEvidence.trim();
        this.status = Status.PENDING;
        this.decisionNote = "Awaiting review";
    }

    public String getOwnershipEvidence() {
        return ownershipEvidence;
    }

    public Status getStatusValue() {
        return status;
    }

    public String getDecisionNote() {
        return decisionNote;
    }

    public void approve(String note) {
        if (status != Status.PENDING) {
            throw new IllegalStateException("Only pending claims can be approved or rejected.");
        }
        status = Status.APPROVED;
        decisionNote = cleanNote(note, "Claim approved.");
    }

    public void reject(String note) {
        if (status != Status.PENDING) {
            throw new IllegalStateException("Only pending claims can be approved or rejected.");
        }
        status = Status.REJECTED;
        decisionNote = cleanNote(note, "Claim rejected.");
    }

    public void cancel() {
        if (status != Status.PENDING) {
            throw new IllegalStateException("Only pending claims can be cancelled.");
        }
        status = Status.CANCELLED;
        decisionNote = "Claim cancelled by claimant.";
    }

    private String cleanNote(String note, String defaultNote) {
        return (note == null || note.trim().isEmpty()) ? defaultNote : note.trim();
    }

    // Overridden method: demonstrates runtime polymorphism.
    @Override
    public String getRecordDetails() {
        return "Claim #" + getClaimId()
                + " | Item #" + getItemId()
                + " | Claimant: " + getClaimantName()
                + " | Status: " + status
                + " | Evidence: " + ownershipEvidence
                + " | Decision: " + decisionNote;
    }

    @Override
    public String getStatus() {
        return status.name();
    }

    // Implementation of the Trackable interface.
    @Override
    public String getTrackingDetails() {
        return "Claim #" + getClaimId() + " for item #" + getItemId()
                + " is " + status + ". " + decisionNote;
    }

    @Override
    public String toString() {
        return getRecordDetails();
    }
}
