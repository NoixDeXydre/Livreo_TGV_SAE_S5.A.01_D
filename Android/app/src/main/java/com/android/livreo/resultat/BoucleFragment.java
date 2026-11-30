package com.android.livreo.resultat;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;

import androidx.fragment.app.Fragment;

import com.android.livreo.R;

/**
 * Onglet Boucle : les étapes de la tournée, dans une ListView à 2 lignes par item
 * (android.R.layout.simple_list_item_2). Contenu en dur (tableaux "bouchon_boucle_...").
 */
public class BoucleFragment extends Fragment {

    public static BoucleFragment newInstance() {
        return new BoucleFragment();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View vue = inflater.inflate(R.layout.fragment_boucle, container, false);

        String[] etapes = getResources().getStringArray(R.array.bouchon_boucle_etapes);
        String[] details = getResources().getStringArray(R.array.bouchon_boucle_details);

        // ArrayAdapter remplit seulement la 1re ligne (text1) : on complète la 2e (text2)
        ArrayAdapter<String> adaptateur = new ArrayAdapter<String>(requireContext(),
                android.R.layout.simple_list_item_2, android.R.id.text1, etapes) {
            @Override
            public View getView(int position, View uneVue, ViewGroup parent) {
                View item = super.getView(position, uneVue, parent);
                ((TextView) item.findViewById(android.R.id.text2)).setText(details[position]);
                return item;
            }
        };
        ((ListView) vue.findViewById(R.id.listeBoucle)).setAdapter(adaptateur);
        return vue;
    }
}
