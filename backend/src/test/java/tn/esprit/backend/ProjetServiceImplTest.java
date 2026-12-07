package tn.esprit.backend.service.impl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.repository.ProjetRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProjetServiceImplTest {

    @Mock
    ProjetRepository projetRepository;

    @InjectMocks
    ProjetServiceImpl projetService;

    @Test
    void addProjet_savesAndReturns() {
        Projet p = new Projet();
        when(projetRepository.save(p)).thenReturn(p);

        assertSame(p, projetService.addProjet(p));
    }

    @Test
    void updateProjet_savesAndReturns() {
        Projet p = new Projet();
        when(projetRepository.save(p)).thenReturn(p);

        assertSame(p, projetService.updateProjet(p));
    }

    @Test
    void deleteProjet_callsRepository() {
        projetService.deleteProjet(1L);

        verify(projetRepository).deleteById(1L);
    }

    @Test
    void getProjetById_found() {
        Projet p = new Projet();
        when(projetRepository.findById(1L)).thenReturn(Optional.of(p));

        assertSame(p, projetService.getProjetById(1L));
    }

    @Test
    void getProjetById_notFound_returnsNull() {
        when(projetRepository.findById(99L)).thenReturn(Optional.empty());

        assertNull(projetService.getProjetById(99L));
    }

    @Test
    void getAllProjets_returnsList() {
        when(projetRepository.findAll()).thenReturn(List.of(new Projet(), new Projet(), new Projet()));

        assertEquals(3, projetService.getAllProjets().size());
    }
}
