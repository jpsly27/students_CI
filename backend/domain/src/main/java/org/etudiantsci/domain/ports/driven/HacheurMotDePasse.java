package org.etudiantsci.domain.ports.driven;

public interface HacheurMotDePasse {

    String hacher(String motDePasse);

    boolean correspond(String motDePasse, String hache);
}
