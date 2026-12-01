package com.android.livreo;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.android.livreo.utils.EcranUtils;

/**
 * Écran 05 : détail d'un colis.
 * Vue seule pour l'instant : le contenu (colis C-06) est en dur dans le layout.
 */
public class DetailColisActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail_colis);
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        EcranUtils.descendreSousBarreEtat(toolbar);
        setTitle(R.string.titre_detail_colis);
        // Flèche retour dans la Toolbar (gérée par onSupportNavigateUp)
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
