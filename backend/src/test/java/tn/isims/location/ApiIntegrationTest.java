package tn.isims.location;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import tn.isims.location.dao.ReservationRepository;
import tn.isims.location.dao.VehiculeRepository;
import tn.isims.location.entities.Reservation;
import tn.isims.location.entities.enums.StatutReservation;

import java.time.LocalDate;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Tests d'intégration de l'API (H2 en mémoire + jeu de données de démonstration). */
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class ApiIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper om;
    @Autowired ReservationRepository reservationRepository;
    @Autowired VehiculeRepository vehiculeRepository;

    private JsonNode login(String user, String pwd) throws Exception {
        MvcResult r = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(Map.of("username", user, "password", pwd))))
                .andExpect(status().isOk()).andReturn();
        return om.readTree(r.getResponse().getContentAsString());
    }

    private String bearer(String user, String pwd) throws Exception {
        return "Bearer " + login(user, pwd).get("accessToken").asText();
    }

    @Test
    void authentification_loginRefreshEtErreurs() throws Exception {
        JsonNode auth = login("admin", "Admin@123");
        assertThat(auth.get("roles").toString()).contains("ADMIN");

        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"admin\",\"password\":\"faux\"}"))
                .andExpect(status().isUnauthorized());

        mvc.perform(post("/api/auth/refresh").contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(Map.of("refreshToken", auth.get("refreshToken").asText()))))
                .andExpect(status().isOk()).andExpect(jsonPath("$.accessToken").isNotEmpty());

        // un jeton d'accès n'est pas accepté comme jeton de rafraîchissement
        mvc.perform(post("/api/auth/refresh").contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(Map.of("refreshToken", auth.get("accessToken").asText()))))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void securite_droitsParRole() throws Exception {
        mvc.perform(get("/api/v1/reservations")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/v1/reservations").header("Authorization", "Bearer jeton.invalide"))
                .andExpect(status().isUnauthorized()).andExpect(jsonPath("$.code").value("TOKEN_INVALIDE"));

        String client = bearer("client", "Client@123");
        String gestionnaire = bearer("gestionnaire", "Gestion@123");
        String agent = bearer("agent.sfax", "Agent@123");

        mvc.perform(get("/api/v1/utilisateurs").header("Authorization", client)).andExpect(status().isForbidden());
        mvc.perform(get("/api/v1/vehicules").header("Authorization", client)).andExpect(status().isForbidden());
        mvc.perform(get("/api/v1/statistiques/flotte").header("Authorization", gestionnaire)).andExpect(status().isOk());
        mvc.perform(get("/api/v1/statistiques/activite").header("Authorization", gestionnaire)).andExpect(status().isForbidden());
        mvc.perform(get("/api/v1/paiements").header("Authorization", agent)).andExpect(status().isForbidden());
        mvc.perform(get("/api/v1/statistiques/activite").header("Authorization", bearer("admin", "Admin@123")))
                .andExpect(status().isOk());
    }

    @Test
    void securite_unClientNeVoitQueSesReservations() throws Exception {
        String client = bearer("client", "Client@123");
        Long clientId = login("client", "Client@123").get("clientId").asLong();
        Reservation autre = reservationRepository.findAll().stream()
                .filter(r -> !r.getClient().getId().equals(clientId)).findFirst().orElseThrow();

        mvc.perform(get("/api/v1/reservations/" + autre.getId()).header("Authorization", client))
                .andExpect(status().isForbidden());
        mvc.perform(patch("/api/v1/reservations/" + autre.getId() + "/annulation").header("Authorization", client))
                .andExpect(status().isForbidden());

        MvcResult res = mvc.perform(get("/api/v1/reservations?size=50").header("Authorization", client))
                .andExpect(status().isOk()).andReturn();
        JsonNode content = om.readTree(res.getResponse().getContentAsString()).get("content");
        assertThat(content.size()).isPositive();
        content.forEach(r -> assertThat(r.get("clientId").asLong()).isEqualTo(clientId));
    }

    @Test
    void securite_unAgentNAgitQueSurSonAgence() throws Exception {
        String agentTunis = bearer("agent.tunis", "Agent@123");
        // réservation EN_COURS de l'agence de Sfax
        Reservation sfax = reservationRepository.findAll().stream()
                .filter(r -> r.getStatut() == StatutReservation.EN_COURS).findFirst().orElseThrow();
        mvc.perform(get("/api/v1/reservations/" + sfax.getId()).header("Authorization", agentTunis))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/v1/reservations/" + sfax.getId()).header("Authorization", bearer("agent.sfax", "Agent@123")))
                .andExpect(status().isOk());
    }

    @Test
    void parcoursComplet_reservationAcompteRemiseRetour() throws Exception {
        String client = bearer("client", "Client@123");
        LocalDate debut = LocalDate.now().plusDays(40);
        String d = debut + "T10:00:00";
        String f = debut.plusDays(3) + "T10:00:00";

        // recherche des véhicules disponibles à Sfax, citadines
        MvcResult dispo = mvc.perform(get("/api/v1/vehicules/disponibles")
                        .param("agenceId", "1").param("debut", debut.toString()).param("fin", debut.plusDays(3).toString())
                        .param("categorie", "CITADINE").header("Authorization", client))
                .andExpect(status().isOk()).andReturn();
        JsonNode liste = om.readTree(dispo.getResponse().getContentAsString());
        assertThat(liste.size()).isPositive();
        long vehiculeId = liste.get(0).get("vehicule").get("id").asLong();
        assertThat(liste.get(0).get("prix").get("nbJours").asInt()).isEqualTo(3);

        // simulation
        String corps = "{\"vehiculeId\":" + vehiculeId + ",\"dateDebut\":\"" + d + "\",\"dateFin\":\"" + f
                + "\",\"options\":[{\"optionId\":1,\"quantite\":1}]}";
        mvc.perform(post("/api/v1/reservations/simulation").header("Authorization", client)
                        .contentType(MediaType.APPLICATION_JSON).content(corps))
                .andExpect(status().isOk()).andExpect(jsonPath("$.coutOptions").value(15.0));

        // création -> EN_ATTENTE
        MvcResult cree = mvc.perform(post("/api/v1/reservations").header("Authorization", client)
                        .contentType(MediaType.APPLICATION_JSON).content(corps))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.statut").value("EN_ATTENTE")).andReturn();
        long id = om.readTree(cree.getResponse().getContentAsString()).get("id").asLong();

        // R1 : le même véhicule ne peut pas être confirmé deux fois sur la même période
        // (une deuxième réservation EN_ATTENTE est permise, mais pas une fois la première CONFIRMEE)
        mvc.perform(post("/api/v1/reservations/" + id + "/acompte").header("Authorization", client)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"mode\":\"CARTE\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.statut").value("CONFIRMEE"));
        mvc.perform(post("/api/v1/reservations").header("Authorization", client)
                        .contentType(MediaType.APPLICATION_JSON).content(corps))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("R1_INDISPONIBLE"));

        // R5 : un client ne peut pas remettre le véhicule ; l'agent de l'agence oui
        mvc.perform(post("/api/v1/reservations/" + id + "/contrat").header("Authorization", client)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"niveauCarburantDepart\":100}"))
                .andExpect(status().isForbidden());
        String agent = bearer("agent.sfax", "Agent@123");
        MvcResult contrat = mvc.perform(post("/api/v1/reservations/" + id + "/contrat").header("Authorization", agent)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"niveauCarburantDepart\":100}"))
                .andExpect(status().isCreated()).andReturn();
        JsonNode c = om.readTree(contrat.getResponse().getContentAsString());
        long contratId = c.get("id").asLong();
        int kmDepart = c.get("kmDepart").asInt();

        // R7 : kilométrage de retour inférieur -> 422
        mvc.perform(post("/api/v1/contrats/" + contratId + "/retour").header("Authorization", agent)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"kmRetour\":" + (kmDepart - 1) + ",\"niveauCarburantRetour\":80}"))
                .andExpect(status().isUnprocessableEntity());
        mvc.perform(post("/api/v1/contrats/" + contratId + "/retour").header("Authorization", agent)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"kmRetour\":" + (kmDepart + 300) + ",\"niveauCarburantRetour\":80}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.montantFinal").isNumber());

        assertThat(reservationRepository.findById(id).orElseThrow().getStatut()).isEqualTo(StatutReservation.TERMINEE);
        // le client peut télécharger son contrat
        mvc.perform(get("/api/v1/contrats/" + contratId + "/document").header("Authorization", client))
                .andExpect(status().isOk());
    }

    @Test
    void r6_annulationPlusDe72hRemboursementTotal_etTransitionInvalide() throws Exception {
        String client = bearer("client", "Client@123");
        Long clientId = login("client", "Client@123").get("clientId").asLong();
        Reservation r = reservationRepository.findAll().stream()
                .filter(x -> x.getClient().getId().equals(clientId) && x.getStatut() == StatutReservation.CONFIRMEE
                        && x.getDateDebut().isAfter(java.time.LocalDateTime.now().plusDays(5)))
                .findFirst().orElseThrow();

        mvc.perform(patch("/api/v1/reservations/" + r.getId() + "/annulation").header("Authorization", client))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pourcentageRembourse").value(100))
                .andExpect(jsonPath("$.statut").value("ANNULEE"));
        // R5 : une réservation annulée ne peut plus changer de statut
        mvc.perform(patch("/api/v1/reservations/" + r.getId() + "/annulation").header("Authorization", client))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("TRANSITION_INVALIDE"));
    }

    @Test
    void validation_erreursRenvoyeesAuFormatApiError() throws Exception {
        String client = bearer("client", "Client@123");
        String d = LocalDate.now().plusDays(5) + "T10:00:00";
        String f = LocalDate.now().plusDays(3) + "T10:00:00";
        mvc.perform(post("/api/v1/reservations").header("Authorization", client).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"vehiculeId\":1,\"dateDebut\":\"" + d + "\",\"dateFin\":\"" + f + "\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION"))
                .andExpect(jsonPath("$.fieldErrors.dateFin").exists());

        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"x\",\"password\":\"123\",\"email\":\"pas-un-email\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.email").exists());
    }

    @Test
    void r10_suppressionLogiqueVehiculeAvecHistorique() throws Exception {
        String admin = bearer("admin", "Admin@123");
        Long id = reservationRepository.findAll().stream()
                .filter(r -> r.getStatut() == StatutReservation.TERMINEE).findFirst().orElseThrow().getVehicule().getId();
        mvc.perform(delete("/api/v1/vehicules/" + id).header("Authorization", admin)).andExpect(status().isNoContent());
        assertThat(vehiculeRepository.findById(id)).isPresent().get()
                .satisfies(v -> assertThat(v.isSupprime()).isTrue());
        mvc.perform(get("/api/v1/vehicules/" + id).header("Authorization", admin)).andExpect(status().isNotFound());
    }

    @Test
    void inscriptionPuisPlanningEtTableauDeBord() throws Exception {
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content("""
                        {"username":"nouveau","password":"Motdepasse1","email":"nouveau@test.tn","nom":"Test","prenom":"Nouveau",
                         "telephone":"+216 20 000 000","dateNaissance":"1990-01-01","numeroPermis":"P-999","datePermis":"2010-01-01"}
                        """))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.clientId").isNumber());

        String agent = bearer("agent.sfax", "Agent@123");
        mvc.perform(get("/api/v1/reservations/tableau-de-bord").header("Authorization", agent))
                .andExpect(status().isOk()).andExpect(jsonPath("$.retours.length()").value(1));
        mvc.perform(get("/api/v1/planning").param("du", LocalDate.now().toString())
                        .param("au", LocalDate.now().plusDays(14).toString()).header("Authorization", agent))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].evenements").isArray());
    }
}
