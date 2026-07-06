package dev.marktruong.portcheck.service;

public class ImporterNotFoundException extends RuntimeException {

    public ImporterNotFoundException(String ein) {
        super("No importer found with EIN " + ein);
    }
}
