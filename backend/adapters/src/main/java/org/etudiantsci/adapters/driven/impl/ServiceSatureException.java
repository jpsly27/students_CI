package org.etudiantsci.adapters.driven.impl;

/**
 * Ressource du serveur momentanément pleine (traitement d'images, vérification des mots de passe) : la demande est
 * refusée tout de suite plutôt que d'épuiser la mémoire. Traduite en 503 avec Retry-After.
 */
public class ServiceSatureException extends RuntimeException {

    public ServiceSatureException(String message) {
        super(message);
    }
}
