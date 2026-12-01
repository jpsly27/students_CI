package org.etudiantsci.adapters;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpMethod;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Toute route /admin exige la session du bureau (code compris) et toute route /espace la session d'un étudiant :
 * vérifié sur la liste réelle des routes, pour qu'une route ajoutée plus tard ne puisse pas l'oublier.
 */
class IsolationApiTest extends TestIntegration {

    @Autowired
    @Qualifier("requestMappingHandlerMapping")
    private RequestMappingHandlerMapping routes;

    private record Route(HttpMethod methode, String chemin) {
    }

    private List<Route> routes(String prefixe) {
        List<Route> resultat = new ArrayList<>();
        routes.getHandlerMethods().keySet().forEach(info -> info.getPathPatternsCondition().getPatternValues().stream()
                .filter(p -> p.startsWith(prefixe))
                .forEach(p -> info.getMethodsCondition().getMethods().forEach(m ->
                        resultat.add(new Route(HttpMethod.valueOf(m.name()), p.replaceAll("\\{[^}]+}", "CPT-XXX-XXX"))))));
        assertThat(resultat).as("routes " + prefixe).isNotEmpty();
        return resultat;
    }

    @Test
    void les_routes_du_bureau_refusent_les_visiteurs_et_les_etudiants() {
        ClientApi etudiant = inscrire("Isolation").client();
        for (Route route : routes("/api/v1/admin")) {
            assertThat(client().executer(route.methode(), route.chemin(), null, true).statut())
                    .as("sans session : " + route).isEqualTo(401);
            assertThat(etudiant.executer(route.methode(), route.chemin(), null, true).statut())
                    .as("étudiant : " + route).isEqualTo(403);
        }
    }

    @Test
    void les_routes_de_l_espace_etudiant_exigent_une_session() {
        for (Route route : routes("/api/v1/espace")) {
            assertThat(client().executer(route.methode(), route.chemin(), null, true).statut())
                    .as("sans session : " + route).isEqualTo(401);
        }
    }
}
