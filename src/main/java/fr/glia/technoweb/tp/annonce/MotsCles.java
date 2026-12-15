package fr.glia.technoweb.tp.annonce;

import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Normalisation des mots-clés saisis (« Vélo, ENFANT ,, vélo » → [vélo, enfant]) pour
 * qu'ils soient stockés comme la recherche les compare : en minuscules, sans espaces autour.
 */
final class MotsCles {

    private MotsCles() {
    }

    static Set<String> depuisSaisie(String saisie) {
        if (saisie == null) {
            return Set.of();
        }
        return Arrays.stream(saisie.split(","))
                .map(mot -> mot.strip().toLowerCase(Locale.ROOT))
                .filter(mot -> !mot.isEmpty())
                // LinkedHashSet : ordre de saisie conservé, doublons retirés
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }
}
