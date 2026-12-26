package tn.esprit.backend;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.controller.*;
import tn.esprit.backend.entity.*;
import tn.esprit.backend.service.*;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ControllersTest {

    @Mock IEntrepriseService entrepriseService;
    @Mock IEquipeService equipeService;
    @Mock IProjetService projetService;
    @Mock IProjetDetailleService projetDetailleService;

    @InjectMocks EntrepriseController entrepriseController;
    @InjectMocks EquipeController equipeController;
    @InjectMocks ProjetController projetController;
    @InjectMocks ProjetDetailleController projetDetailleController;

    // ---------- Entreprise ----------
    @Test
    void entreprise_addAndUpdate() {
        Entreprise toAdd = new Entreprise();
        Entreprise toUpdate = new Entreprise();
        when(entrepriseService.addEntreprise(toAdd)).thenReturn(toAdd);
        when(entrepriseService.updateEntreprise(toUpdate)).thenReturn(toUpdate);

        assertSame(toAdd, entrepriseController.addEntreprise(toAdd));
        assertSame(toUpdate, entrepriseController.updateEntreprise(toUpdate));
    }

    @Test
    void entreprise_getByIdAndAll() {
        Entreprise e = new Entreprise();
        when(entrepriseService.getEntrepriseById(1L)).thenReturn(e);
        when(entrepriseService.getAllEntreprises()).thenReturn(List.of(e));

        assertSame(e, entrepriseController.getEntrepriseById(1L));
        assertEquals(List.of(e), entrepriseController.getAllEntreprises());
    }

    @Test
    void entreprise_delete() {
        entrepriseController.deleteEntreprise(1L);
        verify(entrepriseService).deleteEntreprise(1L);
    }

    // ---------- Equipe ----------
    @Test
    void equipe_addAndUpdate() {
        Equipe toAdd = new Equipe();
        Equipe toUpdate = new Equipe();
        when(equipeService.addEquipe(toAdd)).thenReturn(toAdd);
        when(equipeService.updateEquipe(toUpdate)).thenReturn(toUpdate);

        assertSame(toAdd, equipeController.addEquipe(toAdd));
        assertSame(toUpdate, equipeController.updateEquipe(toUpdate));
    }

    @Test
    void equipe_getByIdAllAndByEntreprise() {
        Equipe e = new Equipe();
        when(equipeService.getEquipeById(1L)).thenReturn(e);
        when(equipeService.getAllEquipes()).thenReturn(List.of(e));
        when(equipeService.getEquipesByEntreprise(5L)).thenReturn(List.of(e));

        assertSame(e, equipeController.getEquipeById(1L));
        assertEquals(List.of(e), equipeController.getAllEquipes());
        assertEquals(List.of(e), equipeController.getEquipesByEntreprise(5L));
    }

    @Test
    void equipe_assign() {
        Equipe e = new Equipe();
        when(equipeService.assignEquipeToEntreprise(1L, 2L)).thenReturn(e);
        when(equipeService.assignEquipeToProjet(1L, 3L)).thenReturn(e);

        assertSame(e, equipeController.assignEquipeToEntreprise(1L, 2L));
        assertSame(e, equipeController.assignEquipeToProjet(1L, 3L));
    }

    @Test
    void equipe_delete() {
        equipeController.deleteEquipe(1L);
        verify(equipeService).deleteEquipe(1L);
    }

    // ---------- Projet ----------
    @Test
    void projet_addAndUpdate() {
        Projet toAdd = new Projet();
        Projet toUpdate = new Projet();
        when(projetService.addProjet(toAdd)).thenReturn(toAdd);
        when(projetService.updateProjet(toUpdate)).thenReturn(toUpdate);

        assertSame(toAdd, projetController.addProjet(toAdd));
        assertSame(toUpdate, projetController.updateProjet(toUpdate));
    }

    @Test
    void projet_getByIdAndAll() {
        Projet p = new Projet();
        when(projetService.getProjetById(1L)).thenReturn(p);
        when(projetService.getAllProjets()).thenReturn(List.of(p));

        assertSame(p, projetController.getProjetById(1L));
        assertEquals(List.of(p), projetController.getAllProjets());
    }

    @Test
    void projet_delete() {
        projetController.deleteProjet(1L);
        verify(projetService).deleteProjet(1L);
    }

    // ---------- ProjetDetaille ----------
    @Test
    void projetDetaille_addAndUpdate() {
        ProjetDetaille toAdd = new ProjetDetaille();
        ProjetDetaille toUpdate = new ProjetDetaille();
        when(projetDetailleService.addProjetDetaille(toAdd)).thenReturn(toAdd);
        when(projetDetailleService.updateProjetDetaille(toUpdate)).thenReturn(toUpdate);

        assertSame(toAdd, projetDetailleController.addProjetDetaille(toAdd));
        assertSame(toUpdate, projetDetailleController.updateProjetDetaille(toUpdate));
    }

    @Test
    void projetDetaille_getByIdAllAndByProjet() {
        ProjetDetaille d = new ProjetDetaille();
        when(projetDetailleService.getProjetDetailleById(1L)).thenReturn(d);
        when(projetDetailleService.getAllProjetsDetailles()).thenReturn(List.of(d));
        when(projetDetailleService.getProjetDetaillesByProjet(4L)).thenReturn(List.of(d));

        assertSame(d, projetDetailleController.getProjetDetailleById(1L));
        assertEquals(List.of(d), projetDetailleController.getAllProjetsDetailles());
        assertEquals(List.of(d), projetDetailleController.getProjetDetaillesByProjet(4L));
    }

    @Test
    void projetDetaille_assignAndDelete() {
        ProjetDetaille d = new ProjetDetaille();
        when(projetDetailleService.assignProjetDetailleToProjet(1L, 4L)).thenReturn(d);

        assertSame(d, projetDetailleController.assignProjetDetailleToProjet(1L, 4L));

        projetDetailleController.deleteProjetDetaille(1L);
        verify(projetDetailleService).deleteProjetDetaille(1L);
    }
}
