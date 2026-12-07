package tn.esprit.backend.service.impl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.entity.ProjetDetaille;
import tn.esprit.backend.repository.ProjetDetailleRepository;
import tn.esprit.backend.repository.ProjetRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProjetDetailleServiceImplTest {

    @Mock
    ProjetDetailleRepository projetDetailleRepository;

    @Mock
    ProjetRepository projetRepository;

    @InjectMocks
    ProjetDetailleServiceImpl projetDetailleService;

    @Test
    void addProjetDetaille_savesAndReturns() {
        ProjetDetaille pd = new ProjetDetaille();
        when(projetDetailleRepository.save(pd)).thenReturn(pd);

        assertSame(pd, projetDetailleService.addProjetDetaille(pd));
    }

    @Test
    void updateProjetDetaille_savesAndReturns() {
        ProjetDetaille pd = new ProjetDetaille();
        when(projetDetailleRepository.save(pd)).thenReturn(pd);

        assertSame(pd, projetDetailleService.updateProjetDetaille(pd));
    }

    @Test
    void deleteProjetDetaille_callsRepository() {
        projetDetailleService.deleteProjetDetaille(1L);

        verify(projetDetailleRepository).deleteById(1L);
    }

    @Test
    void getProjetDetailleById_found() {
        ProjetDetaille pd = new ProjetDetaille();
        when(projetDetailleRepository.findById(1L)).thenReturn(Optional.of(pd));

        assertSame(pd, projetDetailleService.getProjetDetailleById(1L));
    }

    @Test
    void getProjetDetailleById_notFound_returnsNull() {
        when(projetDetailleRepository.findById(99L)).thenReturn(Optional.empty());

        assertNull(projetDetailleService.getProjetDetailleById(99L));
    }

    @Test
    void getAllProjetsDetailles_returnsList() {
        when(projetDetailleRepository.findAll()).thenReturn(List.of(new ProjetDetaille()));

        assertEquals(1, projetDetailleService.getAllProjetsDetailles().size());
    }

    @Test
    void getProjetDetaillesByProjet_returnsList() {
        when(projetDetailleRepository.findByProjetId(4L)).thenReturn(List.of(new ProjetDetaille(), new ProjetDetaille()));

        assertEquals(2, projetDetailleService.getProjetDetaillesByProjet(4L).size());
    }

    @Test
    void assignProjetDetailleToProjet_ok() {
        ProjetDetaille pd = new ProjetDetaille();
        Projet projet = new Projet();
        when(projetDetailleRepository.findById(1L)).thenReturn(Optional.of(pd));
        when(projetRepository.findById(2L)).thenReturn(Optional.of(projet));
        when(projetDetailleRepository.save(pd)).thenReturn(pd);

        ProjetDetaille result = projetDetailleService.assignProjetDetailleToProjet(1L, 2L);

        assertSame(projet, result.getProjet());
    }

    @Test
    void assignProjetDetailleToProjet_detailleNotFound_throws() {
        when(projetDetailleRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> projetDetailleService.assignProjetDetailleToProjet(1L, 2L));
        verify(projetDetailleRepository, never()).save(any());
    }

    @Test
    void assignProjetDetailleToProjet_projetNotFound_throws() {
        when(projetDetailleRepository.findById(1L)).thenReturn(Optional.of(new ProjetDetaille()));
        when(projetRepository.findById(2L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> projetDetailleService.assignProjetDetailleToProjet(1L, 2L));
        verify(projetDetailleRepository, never()).save(any());
    }
}
