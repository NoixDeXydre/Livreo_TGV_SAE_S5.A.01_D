package com.android.livreo;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.android.livreo.utils.EcranUtils;

/**
 * Écran 14 : fin de tournée.
 * Vue seule pour l'instant : le bilan est en dur dans le layout,
 * et "Envoyer les bons en attente" ne fait rien.
 * Pas de flèche retour : la tournée est terminée, on revient à l'accueil.
 */
public class FinTourneeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_fin);
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        EcranUtils.descendreSousBarreEtat(toolbar);
        setTitle(R.string.titre_fin);

        findViewById(R.id.boutonRetourAccueil).setOnClickListener(v -> retourAccueil());
    }

    /**
     * Revient à l'accueil déjà ouvert, en fermant tous les écrans de la tournée
     * (planification, résultat, étape, bon) : le bouton retour n'y ramènera plus.
     */
    private void retourAccueil() {
        Intent intention = new Intent(this, AccueilActivity.class);
        intention.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intention);
    }
}
