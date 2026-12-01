package com.android.livreo.planif;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.livreo.R;
import com.android.livreo.ResultatActivity;
import com.android.livreo.donnees.BouchonDonnees;
import com.android.livreo.modele.Client;

import java.util.List;

/**
 * Onglet Manuel : le chauffeur choisit l'ordre de passage chez les clients.
 * La distance affichée est celle de l'ordre initial (bouchon), elle n'est pas recalculée.
 *
 * À chaque changement d'ordre, le fragment prévient son activité (l'écouteur) :
 * sur tablette, l'activité transmet le nouvel ordre à la carte affichée à droite.
 */
public class ManuelFragment extends Fragment {

    /** Écouteur de l'événement "l'ordre de passage a changé" (l'activité parente). */
    public interface EcouteurOrdre {
        void ordreModifie(List<Client> ordre);
    }

    private EcouteurOrdre activiteQuiMEcoute;

    public static ManuelFragment newInstance() {
        return new ManuelFragment();
    }

    @Override
    public void onAttach(Context contexte) {
        super.onAttach(contexte);
        // contexte est l'activité parente du fragment, donc PlanifActivity
        activiteQuiMEcoute = (EcouteurOrdre) contexte;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View vue = inflater.inflate(R.layout.fragment_manuel, container, false);

        RecyclerView liste = vue.findViewById(R.id.listeArrets);
        liste.setLayoutManager(new LinearLayoutManager(getContext()));
        liste.setAdapter(new ArretAdapter(BouchonDonnees.chargerTournee(), activiteQuiMEcoute));

        vue.findViewById(R.id.boutonValider).setOnClickListener(v ->
                startActivity(new Intent(requireContext(), ResultatActivity.class)));

        return vue;
    }
}
