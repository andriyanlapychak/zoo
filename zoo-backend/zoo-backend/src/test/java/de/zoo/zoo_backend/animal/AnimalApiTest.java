package de.zoo.zoo_backend.animal;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

/**
 * API-Tests für die Tier-Schnittstelle: Sie schicken Anfragen an den Controller und prüfen
 * Statuscode und Antwort. Der ganze Weg ist echt: Controller, Service, Repository und die
 * Testdatenbank zoo_test. Nur der Webserver wird durch MockMvc ersetzt.
 *
 * <p>Jeder Test beginnt mit leeren Tabellen und einer bekannten Ausgangslage,
 * damit kein Test vom Ergebnis eines anderen abhängt.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles({"local", "test"})
class AnimalApiTest {

    /** Schickt Anfragen an die API, ohne echten Server und ohne Browser. */
    @Autowired
    private MockMvc mockMvc;

    /** Direkter SQL-Zugriff, nur um Testdaten vorzubereiten. */
    @Autowired
    private JdbcTemplate jdbc;

    /** ID der Art "Loewe", die vor jedem Test neu angelegt wird. */
    private Long speciesId;

    /**
     * Vorbedingung für jeden Test: alle Tabellen leeren und eine Art anlegen.
     * RESTART IDENTITY setzt die ID-Zähler zurück, CASCADE leert abhängige Tabellen mit.
     */
    @BeforeEach
    void setUp() {
        jdbc.execute("TRUNCATE animal, enclosure, species RESTART IDENTITY CASCADE");
        speciesId = jdbc.queryForObject(
                "INSERT INTO species (name, daily_food_kg) VALUES ('Loewe', 5) RETURNING species_id",
                Long.class);
    }

    /** Entspricht Block 4 in requests.http: Tier anlegen, alles korrekt. */
    @Test
    @DisplayName("POST /api/animals mit gültigen Daten: 201 und das neue Tier")
    void createAnimal_withValidData_returns201() throws Exception {
        String body = """
                {
                  "name": "Nala",
                  "dateOfBirth": "2021-03-01",
                  "speciesId": %d,
                  "enclosureId": null
                }
                """.formatted(speciesId);

        mockMvc.perform(post("/api/animals")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.name").value("Nala"))
                .andExpect(jsonPath("$.speciesId").value(speciesId))
                .andExpect(jsonPath("$.speciesName").value("Loewe"))
                .andExpect(jsonPath("$.enclosureId").isEmpty());
    }

        /** Entspricht Block 5 in requests.http: Fachregel im Service, die Art gibt es nicht. */
    @Test
    @DisplayName("POST mit unbekannter Art: 400 und Fehlertext")
    void createAnimal_withUnknownSpecies_returns400() throws Exception {
        String body = """
                {
                  "name": "Geist",
                  "dateOfBirth": "2021-03-01",
                  "speciesId": 999,
                  "enclosureId": null
                }
                """;

        mockMvc.perform(post("/api/animals")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.messages[0]").value("Art mit id 999 existiert nicht"));
    }

    /** Entspricht Block 7 in requests.http: Formregel im DTO, der Service wird nicht erreicht. */
    @Test
    @DisplayName("POST mit leerem Namen: 400 und Fehlertext")
    void createAnimal_withEmptyName_returns400() throws Exception {
        String body = """
                {
                  "name": "",
                  "dateOfBirth": "2021-03-01",
                  "speciesId": %d,
                  "enclosureId": null
                }
                """.formatted(speciesId);

        mockMvc.perform(post("/api/animals")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.messages[0]").value("Name darf nicht leer sein"));
    }

    /** Entspricht Block 10 in requests.http: Die ID in der Adresse gibt es nicht. */
    @Test
    @DisplayName("GET mit unbekannter Tier-ID: 404 und Fehlertext")
    void getAnimal_withUnknownId_returns404() throws Exception {
        mockMvc.perform(get("/api/animals/9999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.messages[0]").value("Tier mit id 9999 existiert nicht"));
    }

    /** Entspricht Block 13 in requests.http: Ein Tier ohne Gehege kommt in ein Gehege. */
    @Test
    @DisplayName("PUT mit Gehege: 200 und das Tier hat jetzt das Gehege")
    void updateAnimal_withEnclosure_returns200() throws Exception {
        // Vorbedingung: ein Tier ohne Gehege und ein Gehege "Savanne"
        Long animalId = jdbc.queryForObject(
                "INSERT INTO animal (name, species_id) VALUES ('Leo', ?) RETURNING animal_id",
                Long.class, speciesId);
        Long enclosureId = jdbc.queryForObject(
                "INSERT INTO enclosure (name, size_m2) VALUES ('Savanne', 500) RETURNING enclosure_id",
                Long.class);

        String body = """
                {
                  "name": "Leo",
                  "dateOfBirth": "2019-05-01",
                  "speciesId": %d,
                  "enclosureId": %d
                }
                """.formatted(speciesId, enclosureId);

        mockMvc.perform(put("/api/animals/" + animalId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(animalId))
                .andExpect(jsonPath("$.enclosureId").value(enclosureId))
                .andExpect(jsonPath("$.enclosureName").value("Savanne"));
    }
}