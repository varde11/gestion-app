package fr.cours.info.tp.ferroviaire.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import fr.cours.info.tp.ferroviaire.bdd.models.TrainDAO;
import fr.cours.info.tp.ferroviaire.bdd.repositories.TrainRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.openapitools.model.Train;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class TrainServiceTest {
    @Mock
    private TrainRepository repository;
    @InjectMocks
    private TrainService service;

    @Test
    void creer_matricule_ok() {
        Train train = service.creer("8921");
        assertEquals("8921", train.getMatricule());
        assertNotNull(train.getWagons());
        assertTrue(train.getWagons().isEmpty());
        verify(repository).save(any(TrainDAO.class));
    }

    @Test
    void rechercher_ok() {
        TrainDAO dao = new TrainDAO();
        dao.setMatricule("8921");
        when(repository.findByMatricule("8921")).thenReturn(dao);

        assertEquals("8921", service.rechercher("8921").getMatricule());
    }

    @Test
    void rechercher_inconnu_refuse() {
        assertThrows(ResponseStatusException.class, () -> service.rechercher("X"));
    }
}
