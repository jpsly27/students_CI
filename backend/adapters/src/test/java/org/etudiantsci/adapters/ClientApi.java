package org.etudiantsci.adapters;

import com.jayway.jsonpath.JsonPath;
import jakarta.servlet.http.Cookie;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.AbstractMockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import tools.jackson.databind.json.JsonMapper;

import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Se comporte comme le navigateur : garde les cookies (session, XSRF-TOKEN) et renvoie le jeton CSRF
 * dans l'en-tête X-XSRF-TOKEN pour chaque écriture.
 */
public class ClientApi {

    private static final JsonMapper JSON = JsonMapper.builder().build();

    private final MockMvc mockMvc;
    private final Map<String, Cookie> cookies = new LinkedHashMap<>();

    public ClientApi(MockMvc mockMvc) {
        this.mockMvc = mockMvc;
    }

    public Reponse get(String url) {
        return executer(HttpMethod.GET, url, null, false);
    }

    /** GET conditionnel, comme le navigateur qui a gardé une réponse portant un ETag. */
    public Reponse getSiModifie(String url, String etag) {
        return envoyer(MockMvcRequestBuilders.get(url).header("If-None-Match", etag), false);
    }

    public Reponse post(String url, Object corps) {
        return executer(HttpMethod.POST, url, corps, true);
    }

    public Reponse put(String url, Object corps) {
        return executer(HttpMethod.PUT, url, corps, true);
    }

    public Reponse patch(String url, Object corps) {
        return executer(HttpMethod.PATCH, url, corps, true);
    }

    public Reponse delete(String url) {
        return executer(HttpMethod.DELETE, url, null, true);
    }

    public Reponse delete(String url, Object corps) {
        return executer(HttpMethod.DELETE, url, corps, true);
    }

    /** POST avec un en-tête de plus (Idempotency-Key…) ; valeur null : en-tête absent. */
    public Reponse postAvecEnTete(String url, Object corps, String enTete, String valeur) {
        if (!cookies.containsKey("XSRF-TOKEN")) {
            executer(HttpMethod.GET, "/api/v1/auth/csrf", null, false);
        }
        MockHttpServletRequestBuilder requete = MockMvcRequestBuilders.post(url)
                .contentType(MediaType.APPLICATION_JSON).content(JSON.writeValueAsString(corps));
        if (valeur != null) {
            requete.header(enTete, valeur);
        }
        return envoyer(requete, true);
    }

    public Reponse postSansCsrf(String url, Object corps) {
        return executer(HttpMethod.POST, url, corps, false);
    }

    /** Formulaire multipart avec un fichier dans la partie « fichier », comme un champ input type=file. */
    public Reponse televerser(String url, byte[] contenu, String nomFichier) {
        if (!cookies.containsKey("XSRF-TOKEN")) {
            executer(HttpMethod.GET, "/api/v1/auth/csrf", null, false);
        }
        return envoyer(MockMvcRequestBuilders.multipart(url)
                .file(new MockMultipartFile("fichier", nomFichier, "application/octet-stream", contenu)), true);
    }

    public Reponse executer(HttpMethod methode, String url, Object corps, boolean avecCsrf) {
        if (avecCsrf && !cookies.containsKey("XSRF-TOKEN")) {
            executer(HttpMethod.GET, "/api/v1/auth/csrf", null, false);
        }
        MockHttpServletRequestBuilder requete = MockMvcRequestBuilders.request(methode, url);
        if (corps != null) {
            requete.contentType(MediaType.APPLICATION_JSON).content(JSON.writeValueAsString(corps));
        }
        return envoyer(requete, avecCsrf);
    }

    private Reponse envoyer(AbstractMockHttpServletRequestBuilder<?> requete, boolean avecCsrf) {
        if (!cookies.isEmpty()) {
            requete.cookie(cookies.values().toArray(Cookie[]::new));
        }
        if (avecCsrf) {
            requete.header("X-XSRF-TOKEN", cookies.get("XSRF-TOKEN").getValue());
        }
        try {
            MvcResult resultat = mockMvc.perform(requete).andReturn();
            for (Cookie cookie : resultat.getResponse().getCookies()) {
                if (cookie.getMaxAge() == 0) {
                    cookies.remove(cookie.getName());
                } else {
                    cookies.put(cookie.getName(), cookie);
                }
            }
            return new Reponse(resultat.getResponse().getStatus(),
                    resultat.getResponse().getContentAsString(StandardCharsets.UTF_8),
                    resultat.getResponse().getContentType(), resultat.getResponse().getHeader("Cache-Control"),
                    resultat.getResponse().getContentAsByteArray(), resultat.getResponse().getHeader("ETag"));
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    public record Reponse(int statut, String corps, String typeContenu, String cache, byte[] octets, String etag) {

        public <T> T json(String chemin) {
            return JsonPath.read(corps, chemin);
        }

        public String code() {
            return json("$.code");
        }

        @Override
        public String toString() {
            return statut + " " + corps;
        }
    }
}
