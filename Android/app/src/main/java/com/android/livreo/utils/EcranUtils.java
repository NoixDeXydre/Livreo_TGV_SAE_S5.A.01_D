package com.android.livreo.utils;

import androidx.appcompat.widget.Toolbar;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

/**
 * Méthode commune à toutes les activités.
 *
 * Avec le targetSdk de l'appli, Android dessine l'écran sous la barre d'état (heure, batterie) :
 * le haut de la Toolbar est caché derrière, elle paraît écrasée et son titre peut passer sous
 * l'heure (surtout avec un sous-titre, comme sur l'étape en cours tablette).
 */
public final class EcranUtils {

    private EcranUtils() {
    }

    /**
     * Ajoute en haut de la Toolbar une marge intérieure égale à la hauteur de la barre d'état :
     * le fond brique reste derrière l'heure et le titre passe juste en dessous.
     * À appeler dans onCreate, après setContentView.
     */
    public static void descendreSousBarreEtat(Toolbar toolbar) {
        ViewCompat.setOnApplyWindowInsetsListener(toolbar, (vue, insets) -> {
            int hauteurBarreEtat = insets.getInsets(WindowInsetsCompat.Type.statusBars()).top;
            vue.setPadding(vue.getPaddingLeft(), hauteurBarreEtat,
                    vue.getPaddingRight(), vue.getPaddingBottom());
            return insets;
        });
    }
}
