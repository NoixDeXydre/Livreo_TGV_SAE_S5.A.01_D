package com.android.livreo;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.viewpager2.widget.ViewPager2;

import com.android.livreo.resultat.AdaptateurOngletsResultat;
import com.android.livreo.utils.EcranUtils;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

/**
 * Écrans 10, 11 et 11b : tournée proposée, en 3 onglets (Chargement, Boucle, Carte).
 * Sur tablette (maquette T11) : 2 onglets à gauche et la carte à droite.
 */
public class ResultatActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_resultat);
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        EcranUtils.descendreSousBarreEtat(toolbar);
        setTitle(R.string.titre_resultat);
        // Flèche retour dans la Toolbar (gérée par onSupportNavigateUp)
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        String[] titreOnglet = {
                getString(R.string.onglet_chargement),
                getString(R.string.onglet_boucle),
                getString(R.string.onglet_carte)
        };

        /*
         * Si le fragment carte existe dans la vue, on est sur tablette (layout-sw600dp) :
         * la carte est toujours visible à droite, l'onglet Carte disparaît (2 onglets).
         */
        boolean tablette = getSupportFragmentManager().findFragmentById(R.id.carte) != null;
        int nbOnglets = tablette ? 2 : 3;

        ViewPager2 gestionnairePagination = findViewById(R.id.pagination);
        TabLayout gestionnaireOnglet = findViewById(R.id.onglets);
        gestionnairePagination.setAdapter(new AdaptateurOngletsResultat(this, nbOnglets));
        // Pas de "glisser" entre les onglets : il gênerait le déplacement de la carte.
        // On change d'onglet en touchant son bouton.
        gestionnairePagination.setUserInputEnabled(false);
        new TabLayoutMediator(gestionnaireOnglet, gestionnairePagination,
                (tab, position) -> tab.setText(titreOnglet[position])
        ).attach();

        // Modifier : retour à la planification
        findViewById(R.id.boutonModifier).setOnClickListener(v -> finish());
        // Valider : la tournée commence à la première étape
        findViewById(R.id.boutonValider).setOnClickListener(v ->
                startActivity(new Intent(this, EtapeActivity.class)));
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
