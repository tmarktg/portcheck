package dev.marktruong.portcheck.service;

import dev.marktruong.portcheck.domain.ManifestStatus;

public class ManifestNotAwaitingDecisionException extends RuntimeException {

    public ManifestNotAwaitingDecisionException(String entryNumber, ManifestStatus currentStatus) {
        super("Manifest " + entryNumber + " is not awaiting a decision (status: " + currentStatus + ")");
    }
}
