package com.android.livreo;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.RadioGroup;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.android.livreo.utils.EcranUtils;

/**
 * Écran 13 : bon de livraison.
 * Vue seule pour l'instant : le contenu est en dur dans le layout,
 * et le bon n'est ni enregistré ni envoyé.
 */
public class BonLivraisonActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bon);
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        EcranUtils.descendreSousBarreEtat(toolbar);
        setTitle(R.string.titre_bon);
        // Flèche retour dans la Toolbar (gérée par onSupportNavigateUp)
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        // La zone "Réserves du client" n'apparaît que si "Avec réserves" est coché
        View zoneReserves = findViewById(R.id.zoneReserves);
        RadioGroup groupeReception = findViewById(R.id.groupeReception);
        groupeReception.setOnCheckedChangeListener((groupe, idCoche) ->
                zoneReserves.setVisibility(idCoche == R.id.radioReserves ? View.VISIBLE : View.GONE));

        // Bouchon : on passe directement à la fin de tournée (comme sur la maquette),
        // sans enchaîner les étapes suivantes
        findViewById(R.id.boutonValider).setOnClickListener(v ->
                startActivity(new Intent(this, FinTourneeActivity.class)));
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
