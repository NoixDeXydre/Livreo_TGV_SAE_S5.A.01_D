package com.android.livreo;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.viewpager2.widget.ViewPager2;

import com.android.livreo.donnees.BouchonDonnees;
import com.android.livreo.modele.Client;
import com.android.livreo.planif.AdaptateurOngletsPlanif;
import com.android.livreo.planif.ManuelFragment;
import com.android.livreo.resultat.CarteFragment;
import com.android.livreo.utils.EcranUtils;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

import java.util.ArrayList;
import java.util.List;

/**
 * Écrans planifier la tournée, en 2 onglets (Manuel et Optimisé).
 * Sur tablette (layout-sw600dp), une carte est affichée à droite des onglets :
 * l'activité, écouteur de l'onglet Manuel, lui transmet chaque nouvel ordre de passage.
 */
public class PlanifActivity extends AppCompatActivity implements ManuelFragment.EcouteurOrdre {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_planif);
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        EcranUtils.descendreSousBarreEtat(toolbar);
        setTitle(R.string.titre_planifier);
        // Flèche retour dans la Toolbar (gérée par onSupportNavigateUp)
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        String[] titreOnglet = {
                getString(R.string.onglet_manuel),
                getString(R.string.onglet_optimise)
        };

        ViewPager2 gestionnairePagination = findViewById(R.id.pagination);
        TabLayout gestionnaireOnglet = findViewById(R.id.onglets);
        gestionnairePagination.setAdapter(new AdaptateurOngletsPlanif(this));
        new TabLayoutMediator(gestionnaireOnglet, gestionnairePagination,
                (tab, position) -> tab.setText(titreOnglet[position])
        ).attach();

        // Sur tablette : la carte part de l'ordre initial de l'onglet Manuel, sans encart
        CarteFragment carte = getCarte();
        if (carte != null) {
            carte.masquerEncart();
            ordreModifie(BouchonDonnees.chargerTournee().getClients());
        }
    }

    /**
     * Appelée par l'onglet Manuel à chaque changement d'ordre.
     * Si la carte existe (tablette), elle redessine la boucle dans le nouvel ordre.
     */
    @Override
    public void ordreModifie(List<Client> ordre) {
        CarteFragment carte = getCarte();
        if (carte != null) {
            List<String> noms = new ArrayList<>();
            for (Client client : ordre) {
                noms.add(client.getNom());
            }
            carte.afficherOrdre(noms);
        }
    }

    /** Le fragment carte n'existe que dans layout-sw600dp : null sur téléphone. */
    private CarteFragment getCarte() {
        return (CarteFragment) getSupportFragmentManager().findFragmentById(R.id.carte);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
