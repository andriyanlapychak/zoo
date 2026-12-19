package de.zoo.zoo_backend.animal;

import java.time.LocalDate;

/**
 * Antwort-DTO für ein Tier: Das ist die Form, in der die API ein Tier nach außen liefert.
 *
 * <p>Neben den lesbaren Namen (speciesName, enclosureName) liefert sie die IDs
 * (speciesId, enclosureId). Das Frontend braucht die IDs, um beim Ändern die
 * Auswahllisten für Art und Gehege vorzubelegen.
 *
 * @param id            technische ID des Tiers
 * @param name          Name des Tiers
 * @param dateOfBirth   Geburtsdatum
 * @param speciesId     ID der Art (immer vorhanden)
 * @param speciesName   Name der Art
 * @param enclosureId   ID des Geheges, null wenn das Tier in keinem Gehege lebt
 * @param enclosureName Name des Geheges, null wenn das Tier in keinem Gehege lebt
 */
public record AnimalResponse(
        Long id,
        String name,
        LocalDate dateOfBirth,
        Long speciesId,
        String speciesName,
        Long enclosureId,
        String enclosureName) {

    /**
     * Baut aus einer Entity (Datenbankobjekt) das Antwort-DTO.
     * Ist kein Gehege zugeordnet, werden enclosureId und enclosureName auf null gesetzt.
     *
     * @param animal das Tier aus der Datenbank
     * @return das DTO für die API-Antwort
     */
    public static AnimalResponse from(Animal animal) {
        return new AnimalResponse(
                animal.getId(),
                animal.getName(),
                animal.getDateOfBirth(),
                animal.getSpecies().getId(),
                animal.getSpecies().getName(),
                animal.getEnclosure() == null ? null : animal.getEnclosure().getId(),
                animal.getEnclosure() == null ? null : animal.getEnclosure().getName());
    }
}