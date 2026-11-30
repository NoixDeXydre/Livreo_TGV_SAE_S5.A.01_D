package com.android.livreo.resultat;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

/**
 * Fait le lien entre le ViewPager2 de ResultatActivity et ses 3 onglets :
 * position 0 = Chargement, 1 = Boucle, 2 = Carte.
 */
public class AdaptateurOngletsResultat extends FragmentStateAdapter {

    private static final int NB_FRAGMENT = 3;

    public AdaptateurOngletsResultat(FragmentActivity activite) {
        super(activite);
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
        return NB_FRAGMENT;
    }
}
