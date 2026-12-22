package dev.oskrrr.backrooms.features.dna;

public interface VersionedEntity {
    Version backrooms$version();

    void backrooms$rememberVersion(Version version);
}
