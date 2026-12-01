package com.android.livreo.colis;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.fragment.app.Fragment;

import com.android.livreo.R;

/**
 * Fragment du détail d'un colis (contenu en dur : colis C-06).
 * Fragment statique, déclaré dans les layouts avec FragmentContainerView :
 * - sur téléphone, dans DetailColisActivity ;
 * - sur tablette, à droite de la liste des colis dans ColisActivity.
 */
public class DetailColisFragment extends Fragment {

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // On récupère la vue (le layout) associée au fragment et on la renvoie
        return inflater.inflate(R.layout.fragment_detail_colis, container, false);
    }
}
