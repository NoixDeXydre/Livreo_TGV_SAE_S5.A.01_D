package com.android.livreo;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.viewpager2.widget.ViewPager2;

import com.android.livreo.resultat.AdaptateurOngletsResultat;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

/**
 * Écrans 10, 11 et 11b : tournée proposée, en 3 onglets (Chargement, Boucle, Carte).
 */
public class ResultatActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_resultat);
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        setTitle(R.string.titre_resultat);
        // Flèche retour dans la Toolbar (gérée par onSupportNavigateUp)
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        String[] titreOnglet = {
                getString(R.string.onglet_chargement),
                getString(R.string.onglet_boucle),
                getString(R.string.onglet_carte)
        };

        ViewPager2 gestionnairePagination = findViewById(R.id.pagination);
        TabLayout gestionnaireOnglet = findViewById(R.id.onglets);
        gestionnairePagination.setAdapter(new AdaptateurOngletsResultat(this));
        // Pas de "glisser" entre les onglets : il gênerait le déplacement de la carte.
        // On change d'onglet en touchant son bouton.
        gestionnairePagination.setUserInputEnabled(false);
        new TabLayoutMediator(gestionnaireOnglet, gestionnairePagination,
                (tab, position) -> tab.setText(titreOnglet[position])
        ).attach();

        // Modifier : retour à la planification
        findViewById(R.id.boutonModifier).setOnClickListener(v -> finish());
        // Écran Étape en cours (12) pas encore fait
        findViewById(R.id.boutonValider).setOnClickListener(v ->
                Toast.makeText(this, R.string.ecran_a_venir, Toast.LENGTH_SHORT).show());
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
