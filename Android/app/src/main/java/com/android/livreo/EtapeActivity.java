package com.android.livreo;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.android.livreo.resultat.CarteFragment;
import com.android.livreo.utils.EcranUtils;

/**
 * Écran 12 : étape en cours de la tournée.
 * Vue seule pour l'instant : le contenu (3e arrêt) est en dur dans le layout.
 * Pas de flèche retour : pendant la tournée, on avance d'étape en étape.
 * Sur tablette (maquette T13) : progression de la tournée et carte à droite.
 */
public class EtapeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_etape);
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        EcranUtils.descendreSousBarreEtat(toolbar);
        setTitle(R.string.bouchon_etape_titre);

        findViewById(R.id.boutonItineraire).setOnClickListener(
                v -> ouvrirItineraire(getString(R.string.bouchon_etape_adresse)));
        findViewById(R.id.boutonArrive).setOnClickListener(v ->
                startActivity(new Intent(this, BonLivraisonActivity.class)));

        // Vues qui n'existent que sur tablette (layout-sw600dp) : null sur téléphone
        ListView listeProgression = findViewById(R.id.listeProgression);
        if (listeProgression != null) {
            listeProgression.setAdapter(new ArrayAdapter<>(this,
                    android.R.layout.simple_list_item_1,
                    getResources().getStringArray(R.array.bouchon_etape_progression)));
        }
        CarteFragment carte =
                (CarteFragment) getSupportFragmentManager().findFragmentById(R.id.carte);
        if (carte != null) {
            carte.masquerEncart();
            carte.marquerEtapeEnCours(3);   // bouchon : 3e arrêt, comme le titre
        }
    }

    /** Intention implicite : l'appli de cartes du téléphone affiche l'adresse. */
    private void ouvrirItineraire(String adresse) {
        Intent intention = new Intent(Intent.ACTION_VIEW,
                Uri.parse("geo:0,0?q=" + Uri.encode(adresse)));
        try {
            startActivity(intention);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, R.string.aucune_appli_carte, Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_etape, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_parametres) {
            startActivity(new Intent(this, ParametresActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
