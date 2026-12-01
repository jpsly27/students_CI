package org.etudiantsci.domain.models.commun;

import java.util.List;
import java.util.function.Function;

public record Page<T>(List<T> elements, long total, int page, int taille) {

    public <R> Page<R> map(Function<T, R> conversion) {
        return new Page<>(elements.stream().map(conversion).toList(), total, page, taille);
    }
}
