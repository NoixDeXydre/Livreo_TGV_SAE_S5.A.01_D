package com.android.livreo.resultat;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

/**
 * Fait le lien entre le ViewPager2 de ResultatActivity et ses onglets :
 * position 0 = Chargement, 1 = Boucle, 2 = Carte.
 * Sur tablette, il n'y a que 2 onglets : la carte est affichée à droite, hors des onglets.
 */
public class AdaptateurOngletsResultat extends FragmentStateAdapter {

    /** Nombre de fragments gérés : 3 sur téléphone, 2 sur tablette. */
    private final int nbFragment;

    public AdaptateurOngletsResultat(FragmentActivity activite, int nbFragment) {
        super(activite);
        this.nbFragment = nbFragment;
    }

    @Override
    public Fragment createFragment(int position) {
        switch (position) {
            case 1:
                return BoucleFragment.newInstance();
            case 2:
                return CarteFragment.newInstance();
            default:
                return ChargementFragment.newInstance();
        }
    }

    @Override
    public int getItemCount() {
        return nbFragment;
    }
}
