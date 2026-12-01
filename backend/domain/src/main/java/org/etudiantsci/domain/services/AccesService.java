package org.etudiantsci.domain.services;

import org.etudiantsci.domain.ddd.DomaineService;
import org.etudiantsci.domain.exceptions.AccesRefuseException;
import org.etudiantsci.domain.models.membres.FicheEtudiant;
import org.etudiantsci.domain.models.securite.Compte;
import org.etudiantsci.domain.models.securite.ContexteBureau;
import org.etudiantsci.domain.models.securite.ContexteEtudiant;
import org.etudiantsci.domain.models.securite.ProfilConnecte;
import org.etudiantsci.domain.ports.driven.CompteRepo;
import org.etudiantsci.domain.ports.driven.EtablissementRepo;
import org.etudiantsci.domain.ports.driven.EtudiantRepo;
import org.etudiantsci.domain.ports.driver.AccesPort;

@DomaineService
public class AccesService implements AccesPort {

    private final CompteRepo compteRepo;
    private final EtudiantRepo etudiantRepo;
    private final EtablissementRepo etablissementRepo;

    public AccesService(CompteRepo compteRepo, EtudiantRepo etudiantRepo, EtablissementRepo etablissementRepo) {
        this.compteRepo = compteRepo;
        this.etudiantRepo = etudiantRepo;
        this.etablissementRepo = etablissementRepo;
    }

    @Override
    public ContexteEtudiant contexteEtudiant(String compteId) {
        Compte compte = compteActif(compteId);
        if (etudiantRepo.trouverParCompte(compteId).isEmpty()) {
            throw new AccesRefuseException("SANS_FICHE", "Ce compte n'a pas de fiche d'étudiant.");
        }
        return new ContexteEtudiant(compte.getId(), compte.getNom());
    }

    @Override
    public ContexteBureau contexteBureau(String compteId) {
        Compte compte = compteActif(compteId);
        if (!compte.isMembreBureau()) {
            throw new AccesRefuseException("HORS_BUREAU", "Vous ne faites pas partie du bureau.");
        }
        return new ContexteBureau(compte.getId(), compte.getNom(), compte.getEmail(), compte.getRoleBureau());
    }

    @Override
    public ProfilConnecte profil(String compteId, boolean bureauVerifie) {
        Compte compte = compteActif(compteId);
        FicheEtudiant fiche = etudiantRepo.trouverParCompte(compteId)
                .map(e -> Fiches.de(e, compte, etablissementRepo))
                .orElse(null);
        return new ProfilConnecte(compte, fiche, bureauVerifie ? compte.getRoleBureau() : null);
    }

    private Compte compteActif(String compteId) {
        return compteRepo.trouverParId(compteId)
                .filter(Compte::isActif)
                .orElseThrow(() -> new AccesRefuseException("COMPTE_DESACTIVE",
                        "Ce compte est désactivé. Contactez le bureau de l'association."));
    }
}
