/**
 * Ein Tier, so wie das Backend es in der Antwort liefert (Entsprechung zu AnimalResponse). Das was zurück kommt.
 * Neben den Namen von Art und Gehege enthält es jetzt auch deren IDs,
 * damit das Formular beim Ändern die Auswahllisten vorbelegen kann.
 */
export interface Animal {
  id: number;
  name: string;
  dateOfBirth: string;
  speciesId: number;
  speciesName: string;
  /** ID des Geheges, null wenn das Tier in keinem Gehege lebt. */
  enclosureId: number | null;
  enclosureName: string | null;
}

/**
 * Das, was Angular beim Anlegen oder Ändern an das Backend schickt
 * (Gegenstück zu AnimalRequest in Java). Referenzen gehen als ID, nicht als Objekt.
 */
export interface AnimalRequest {
  name: string;
  dateOfBirth: string | null;  // Format "2020-05-01" oder null
  speciesId: number;           // Pflicht: das Backend lehnt sonst mit 400 ab
  enclosureId: number | null;  // optional: null = kein Gehege
}