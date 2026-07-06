package dev.marktruong.portcheck.service;

public class ManifestNotFoundException extends RuntimeException {

    public ManifestNotFoundException(String entryNumber) {
        super("No entry manifest found with entry number " + entryNumber);
    }
}
