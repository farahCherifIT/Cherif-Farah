package tn.esprit.backend.service.impl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.entity.Equipe;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.repository.EntrepriseRepository;
import tn.esprit.backend.repository.EquipeRepository;
import tn.esprit.backend.repository.ProjetRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EquipeServiceImplTest {

    @Mock
    EquipeRepository equipeRepository;

    @Mock
    EntrepriseRepository entrepriseRepository;

    @Mock
    ProjetRepository projetRepository;

    @InjectMocks
    EquipeServiceImpl equipeService;

    @Test
    void addEquipe_savesAndReturns() {
        Equipe e = new Equipe();
        when(equipeRepository.save(e)).thenReturn(e);

        assertSame(e, equipeService.addEquipe(e));
    }

    @Test
    void updateEquipe_savesAndReturns() {
        Equipe e = new Equipe();
        when(equipeRepository.save(e)).thenReturn(e);

        assertSame(e, equipeService.updateEquipe(e));
    }

    @Test
    void deleteEquipe_callsRepository() {
        equipeService.deleteEquipe(1L);

        verify(equipeRepository).deleteById(1L);
    }

    @Test
    void getEquipeById_found() {
        Equipe e = new Equipe();
        when(equipeRepository.findById(1L)).thenReturn(Optional.of(e));

        assertSame(e, equipeService.getEquipeById(1L));
    }

    @Test
    void getEquipeById_notFound_returnsNull() {
        when(equipeRepository.findById(99L)).thenReturn(Optional.empty());

        assertNull(equipeService.getEquipeById(99L));
    }

    @Test
    void getAllEquipes_returnsList() {
        when(equipeRepository.findAll()).thenReturn(List.of(new Equipe()));

        assertEquals(1, equipeService.getAllEquipes().size());
    }

    @Test
    void getEquipesByEntreprise_returnsList() {
        when(equipeRepository.findByEntrepriseId(5L)).thenReturn(List.of(new Equipe(), new Equipe()));

        assertEquals(2, equipeService.getEquipesByEntreprise(5L).size());
    }

    @Test
    void assignEquipeToEntreprise_ok() {
        Equipe equipe = new Equipe();
        Entreprise entreprise = new Entreprise();
        when(equipeRepository.findById(1L)).thenReturn(Optional.of(equipe));
        when(entrepriseRepository.findById(2L)).thenReturn(Optional.of(entreprise));
        when(equipeRepository.save(equipe)).thenReturn(equipe);

        Equipe result = equipeService.assignEquipeToEntreprise(1L, 2L);

        assertSame(entreprise, result.getEntreprise());
    }

    @Test
    void assignEquipeToEntreprise_equipeNotFound_throws() {
        when(equipeRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> equipeService.assignEquipeToEntreprise(1L, 2L));
        verify(equipeRepository, never()).save(any());
    }

    @Test
    void assignEquipeToEntreprise_entrepriseNotFound_throws() {
        when(equipeRepository.findById(1L)).thenReturn(Optional.of(new Equipe()));
        when(entrepriseRepository.findById(2L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> equipeService.assignEquipeToEntreprise(1L, 2L));
        verify(equipeRepository, never()).save(any());
    }

    @Test
    void assignEquipeToProjet_ok() {
        Equipe equipe = new Equipe();
        Projet projet = new Projet();
        when(equipeRepository.findById(1L)).thenReturn(Optional.of(equipe));
        when(projetRepository.findById(3L)).thenReturn(Optional.of(projet));
        when(equipeRepository.save(equipe)).thenReturn(equipe);

        Equipe result = equipeService.assignEquipeToProjet(1L, 3L);

        assertTrue(result.getProjets().contains(projet));
    }

    @Test
    void assignEquipeToProjet_equipeNotFound_throws() {
        when(equipeRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> equipeService.assignEquipeToProjet(1L, 3L));
    }

    @Test
    void assignEquipeToProjet_projetNotFound_throws() {
        when(equipeRepository.findById(1L)).thenReturn(Optional.of(new Equipe()));
        when(projetRepository.findById(3L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> equipeService.assignEquipeToProjet(1L, 3L));
    }
}
