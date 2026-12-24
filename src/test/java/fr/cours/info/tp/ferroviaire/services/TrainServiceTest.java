package fr.cours.info.tp.ferroviaire.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.openapitools.model.Train;

class TrainServiceTest {
    private final TrainService service = new TrainService();

    @Test
    void creer_matricule_ok() {
        Train train = service.creer("8921");
        assertEquals("8921", train.getMatricule());
        assertNotNull(train.getWagons());
        assertTrue(train.getWagons().isEmpty());
    }
}
