package claimsrecovery;

import java.io.*;
import java.util.ArrayList;

/**
 * Controls claim and recovery records.
 * Uses ArrayLists for object storage and serialisation for file reading/writing.
 * Author: Abdulmateen Olatilewa
 */
public class ClaimsRecovery {
    private static final String DATA_FILE = "refind_claims_recovery.dat";

    private ArrayList<Claim> claims;
    private ArrayList<Recovery> recoveries;

    public ClaimsRecovery() {
        claims = new ArrayList<Claim>();
        recoveries = new ArrayList<Recovery>();
        loadFromFile();
    }

    public ArrayList<Claim> getClaims() {
        return new ArrayList<Claim>(claims);
    }

    public ArrayList<Recovery> getRecoveries() {
        return new ArrayList<Recovery>(recoveries);
    }

    public Claim addClaim(int claimId, int itemId, String claimantName,
                          String evidence) {
        if (findClaimById(claimId) != null) {
            throw new IllegalArgumentException("That claim ID already exists.");
        }
        Claim claim = new Claim(claimId, itemId, claimantName, evidence);
        claims.add(claim);
        saveToFile();
        return claim;
    }

    public boolean deleteClaim(int claimId) {
        Claim claim = findClaimById(claimId);
        if (claim == null) {
            return false;
        }
        if (claim.getStatusValue() == Claim.Status.APPROVED) {
            throw new IllegalStateException("An approved claim cannot be deleted.");
        }
        claims.remove(claim);
        saveToFile();
        return true;
    }

    public Claim findClaimById(int claimId) {
        for (Claim claim : claims) {
            if (claim.getClaimId() == claimId) {
                return claim;
            }
        }
        return null;
    }

    public ArrayList<Claim> searchClaimsByItemId(int itemId) {
        ArrayList<Claim> matches = new ArrayList<Claim>();
        for (Claim claim : claims) {
            if (claim.getItemId() == itemId) {
                matches.add(claim);
            }
        }
        return matches;
    }

    public void approveClaim(int claimId, String note) {
        Claim claim = findClaimById(claimId);
        if (claim == null) {
            throw new IllegalArgumentException("Claim not found.");
        }
        // Prevent two approved claims for the same item.
        for (Claim other : claims) {
            if (other.getItemId() == claim.getItemId()
                    && other.getStatusValue() == Claim.Status.APPROVED) {
                throw new IllegalStateException("Another claim for this item is already approved.");
            }
        }
        claim.approve(note);
        saveToFile();
    }

    public void rejectClaim(int claimId, String note) {
        Claim claim = findClaimById(claimId);
        if (claim == null) {
            throw new IllegalArgumentException("Claim not found.");
        }
        claim.reject(note);
        saveToFile();
    }

    public Recovery processUnclaimedItem(int recoveryId, int itemId,
                                         String itemCondition) {
        for (Recovery existing : recoveries) {
            if (existing.getItemId() == itemId) {
                throw new IllegalArgumentException("This item already has a recovery record.");
            }
        }
        for (Claim claim : claims) {
            if (claim.getItemId() == itemId
                    && claim.getStatusValue() == Claim.Status.APPROVED) {
                throw new IllegalStateException("An approved claim exists. This item cannot be processed as unclaimed.");
            }
            if (claim.getItemId() == itemId
                    && claim.getStatusValue() == Claim.Status.PENDING) {
                throw new IllegalStateException("A pending claim exists. Review it before processing this item.");
            }
        }

        Recovery recovery = new Recovery(recoveryId, itemId, itemCondition);
        recoveries.add(recovery);
        saveToFile();
        return recovery;
    }

    public Recovery findRecoveryById(int recoveryId) {
        for (Recovery recovery : recoveries) {
            if (recovery.getRecoveryId() == recoveryId) {
                return recovery;
            }
        }
        return null;
    }

    public boolean deleteRecovery(int recoveryId) {
        Recovery recovery = findRecoveryById(recoveryId);
        if (recovery == null) {
            return false;
        }
        recoveries.remove(recovery);
        saveToFile();
        return true;
    }

    /**
     * Demonstrates polymorphism: both Claim and Recovery can be handled
     * through the Trackable interface.
     */
    public ArrayList<String> getAllTrackingDetails() {
        ArrayList<String> details = new ArrayList<String>();
        for (Claim claim : claims) {
            Trackable record = claim;
            details.add(record.getTrackingDetails());
        }
        for (Recovery recovery : recoveries) {
            Trackable record = recovery;
            details.add(record.getTrackingDetails());
        }
        return details;
    }

    private void saveToFile() {
        try (ObjectOutputStream output = new ObjectOutputStream(
                new FileOutputStream(DATA_FILE))) {
            output.writeObject(claims);
            output.writeObject(recoveries);
        } catch (IOException e) {
            throw new IllegalStateException("Could not save ReFind records: " + e.getMessage(), e);
        }
    }

    @SuppressWarnings("unchecked")
    private void loadFromFile() {
        File file = new File(DATA_FILE);
        if (!file.exists()) {
            return;
        }

        try (ObjectInputStream input = new ObjectInputStream(
                new FileInputStream(file))) {
            claims = (ArrayList<Claim>) input.readObject();
            recoveries = (ArrayList<Recovery>) input.readObject();
        } catch (IOException | ClassNotFoundException | ClassCastException e) {
            claims = new ArrayList<Claim>();
            recoveries = new ArrayList<Recovery>();
            System.err.println("Could not load saved ReFind records: " + e.getMessage());
        }
    }
}
