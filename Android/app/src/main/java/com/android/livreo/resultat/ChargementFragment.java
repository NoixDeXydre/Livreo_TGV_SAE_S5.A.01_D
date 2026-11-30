package com.android.livreo.resultat;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TableLayout;
import android.widget.TextView;

import androidx.fragment.app.Fragment;

import com.android.livreo.R;
import com.android.livreo.donnees.BouchonDonnees;
import com.android.livreo.modele.Colis;
import com.android.livreo.modele.Tournee;

import java.util.List;
import java.util.Locale;

/**
 * Onglet Chargement : les colis du bouchon, dans l'ordre de chargement (poids décroissant).
 */
public class ChargementFragment extends Fragment {

    public static ChargementFragment newInstance() {
        return new ChargementFragment();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View vue = inflater.inflate(R.layout.fragment_chargement, container, false);
        TableLayout table = vue.findViewById(R.id.tableChargement);

        Tournee tournee = BouchonDonnees.chargerTournee();
        List<Colis> colis = tournee.getColis();
        for (int i = 0; i < colis.size(); i++) {
            Colis unColis = colis.get(i);
            // Le dernier client chargé est le premier livré : la boucle du bouchon
            // passe chez les clients dans l'ordre inverse de la liste des clients.
            int arret = tournee.getNbClients() - tournee.getClients().indexOf(unColis.getClient());

            View ligne = inflater.inflate(R.layout.ligne_chargement, table, false);
            ((TextView) ligne.findViewById(R.id.texteNumero)).setText(String.valueOf(i + 1));
            ((TextView) ligne.findViewById(R.id.texteCode)).setText(unColis.getCode());
            ((TextView) ligne.findViewById(R.id.texteClient)).setText(unColis.getClient().getNom());
            ((TextView) ligne.findViewById(R.id.textePoids)).setText(getString(R.string.poids_kg,
                    String.format(Locale.FRANCE, "%,d", unColis.getPoidsKg())));
            ((TextView) ligne.findViewById(R.id.texteArret)).setText(String.valueOf(arret));
            table.addView(ligne);
        }
        return vue;
    }
}
