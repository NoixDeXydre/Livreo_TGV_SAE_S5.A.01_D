package com.android.livreo.resultat;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.android.livreo.R;

import org.osmdroid.config.Configuration;
import org.osmdroid.util.BoundingBox;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.CopyrightOverlay;
import org.osmdroid.views.overlay.Marker;
import org.osmdroid.views.overlay.Overlay;
import org.osmdroid.views.overlay.Polyline;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Carte OpenStreetMap de la boucle (bibliothèque osmdroid, hors cours).
 * Marqueurs : pastille A = départ, pastilles 1 à 5 = arrêts ; la ligne bleue relie les arrêts
 * dans l'ordre.
 *
 * Fragment utilisé :
 * - sur téléphone, comme onglet Carte du résultat (ViewPager2) ;
 * - sur tablette, comme volet de droite (fragment statique) de la planification,
 *   du résultat et de l'étape en cours.
 * Les activités le règlent avec afficherOrdre, masquerEncart et marquerEtapeEnCours.
 */
public class CarteFragment extends Fragment {

    /** Bouchon : positions inventées autour de Rodez (les adresses du bouchon sont fictives). */
    private static final GeoPoint ATELIER = new GeoPoint(44.3500, 2.5750);
    private static final String[] NOMS = {
            "Serres Maury", "Garage Fabre", "Métallerie Dupuy",
            "Chaudronnerie Bastide", "Scierie Combes"
    };
    private static final GeoPoint[] POSITIONS = {
            new GeoPoint(44.4310, 2.6758),   // Serres Maury
            new GeoPoint(44.3860, 2.8270),   // Garage Fabre
            new GeoPoint(44.2420, 2.8018),   // Métallerie Dupuy
            new GeoPoint(44.2060, 2.6506),   // Chaudronnerie Bastide
            new GeoPoint(44.2780, 2.4994)    // Scierie Combes
    };

    /*
     * Réglages demandés par l'activité. Ils sont mémorisés ici, car l'activité peut les
     * donner avant que la vue de la carte existe : ils sont appliqués dans onCreateView.
     */
    /** Ordre de passage affiché ; par défaut celui de la boucle proposée. */
    private List<String> ordre = new ArrayList<>(Arrays.asList(NOMS));
    private boolean encartVisible = true;
    /** Numéro de l'étape en cours (pastille brique), 0 = aucune. */
    private int etapeEnCours = 0;

    private MapView carte;
    private Polyline boucle;
    /** Ligne et marqueurs dessinés, pour pouvoir les effacer avant de redessiner. */
    private final List<Overlay> dessins = new ArrayList<>();

    public static CarteFragment newInstance() {
        return new CarteFragment();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // osmdroid doit être configuré avant de créer la carte : l'identifiant de l'appli
        // est exigé par les serveurs de tuiles OpenStreetMap
        Context contexte = requireContext();
        Configuration.getInstance().load(contexte,
                contexte.getSharedPreferences("osmdroid", Context.MODE_PRIVATE));
        Configuration.getInstance().setUserAgentValue(contexte.getPackageName());

        View vue = inflater.inflate(R.layout.fragment_carte, container, false);
        carte = vue.findViewById(R.id.carte);
        // Le ViewPager2 détache et rattache la vue de l'onglet. Par défaut, osmdroid arrête
        // le chargement des tuiles au détachement et ne le relance pas (carte grise) :
        // on désactive cet arrêt automatique et on libère la carte dans onDestroyView.
        carte.setDestroyMode(false);
        carte.setMultiTouchControls(true);   // zoom avec 2 doigts
        // Position de départ, avant le cadrage sur la boucle
        carte.getController().setZoom(11.0);
        carte.getController().setCenter(ATELIER);

        vue.findViewById(R.id.encartCarte).setVisibility(encartVisible ? View.VISIBLE : View.GONE);
        dessinerBoucle();
        carte.getOverlays().add(new CopyrightOverlay(contexte));

        // Cadrer la boucle une fois la carte mesurée, puis à chaque clic sur Recentrer
        carte.addOnFirstLayoutListener((v, gauche, haut, droite, bas) -> recentrer(false));
        vue.findViewById(R.id.boutonRecentrer).setOnClickListener(v -> recentrer(true));
        return vue;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        carte.onDetach();
        carte = null;
    }

    /** Affiche les arrêts dans l'ordre donné (noms des clients). */
    public void afficherOrdre(List<String> nouvelOrdre) {
        ordre = new ArrayList<>(nouvelOrdre);
        redessiner();
    }

    /** Cache l'encart de résumé du haut (inutile hors de l'écran Résultat). */
    public void masquerEncart() {
        encartVisible = false;
        if (getView() != null) {
            getView().findViewById(R.id.encartCarte).setVisibility(View.GONE);
        }
    }

    /** Met en évidence l'étape en cours (pastille brique au lieu de bleue). */
    public void marquerEtapeEnCours(int numero) {
        etapeEnCours = numero;
        redessiner();
    }

    /** Redessine la boucle si la carte existe déjà (sinon onCreateView s'en chargera). */
    private void redessiner() {
        if (carte != null) {
            dessinerBoucle();
            carte.invalidate();
        }
    }

    /** Ligne bleue A → 1 → … → 5 → A, puis un marqueur par point. */
    private void dessinerBoucle() {
        carte.getOverlays().removeAll(dessins);
        dessins.clear();

        List<GeoPoint> points = new ArrayList<>();
        points.add(ATELIER);
        for (String nom : ordre) {
            points.add(positionDe(nom));
        }
        points.add(ATELIER);

        boucle = new Polyline(carte);
        boucle.setPoints(points);
        boucle.getOutlinePaint().setColor(ContextCompat.getColor(requireContext(), R.color.bleu));
        boucle.getOutlinePaint().setStrokeWidth(10f);
        dessins.add(boucle);

        String depart = getResources().getStringArray(R.array.bouchon_boucle_etapes)[0];
        dessins.add(creerMarqueur(ATELIER, depart, creerPastille("A", R.color.texte, true)));
        for (int i = 0; i < ordre.size(); i++) {
            int numero = i + 1;
            int couleur = numero == etapeEnCours ? R.color.brique : R.color.bleu;
            dessins.add(creerMarqueur(positionDe(ordre.get(i)), numero + ". " + ordre.get(i),
                    creerPastille(String.valueOf(numero), couleur, false)));
        }
        // index 0 : sous la mention © OpenStreetMap, ajoutée en dernier
        carte.getOverlays().addAll(0, dessins);
    }

    private GeoPoint positionDe(String nom) {
        for (int i = 0; i < NOMS.length; i++) {
            if (NOMS[i].equals(nom)) {
                return POSITIONS[i];
            }
        }
        return ATELIER;
    }

    /** Un toucher sur le marqueur affiche son titre (le nom du client). */
    private Marker creerMarqueur(GeoPoint position, String titre, Drawable icone) {
        Marker marqueur = new Marker(carte);
        marqueur.setPosition(position);
        marqueur.setTitle(titre);
        marqueur.setIcon(icone);
        // La pastille est centrée sur le point (pas de pointe comme l'icône par défaut)
        marqueur.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER);
        return marqueur;
    }

    /**
     * Dessine une pastille comme sur la maquette : carré arrondi pour le départ,
     * rond pour un arrêt, contour blanc et texte blanc en gras au centre.
     */
    private Drawable creerPastille(String texte, int couleurFond, boolean carre) {
        float densite = getResources().getDisplayMetrics().density;   // dp → pixels
        int taille = Math.round(32 * densite);
        float contour = 2.5f * densite;

        Bitmap image = Bitmap.createBitmap(taille, taille, Bitmap.Config.ARGB_8888);
        Canvas toile = new Canvas(image);
        Paint pinceau = new Paint(Paint.ANTI_ALIAS_FLAG);

        // Fond blanc (le contour) puis forme colorée un peu plus petite par-dessus
        RectF exterieur = new RectF(0, 0, taille, taille);
        RectF interieur = new RectF(contour, contour, taille - contour, taille - contour);
        pinceau.setColor(Color.WHITE);
        dessinerForme(toile, exterieur, carre, 7 * densite, pinceau);
        pinceau.setColor(ContextCompat.getColor(requireContext(), couleurFond));
        dessinerForme(toile, interieur, carre, 6 * densite, pinceau);

        // Texte centré horizontalement et verticalement
        pinceau.setColor(Color.WHITE);
        pinceau.setTextSize(14 * densite);
        pinceau.setTypeface(Typeface.DEFAULT_BOLD);
        pinceau.setTextAlign(Paint.Align.CENTER);
        float y = taille / 2f - (pinceau.descent() + pinceau.ascent()) / 2f;
        toile.drawText(texte, taille / 2f, y, pinceau);

        return new BitmapDrawable(getResources(), image);
    }

    /** Carré arrondi (départ) ou rond (arrêt). */
    private void dessinerForme(Canvas toile, RectF zone, boolean carre, float arrondi, Paint pinceau) {
        if (carre) {
            toile.drawRoundRect(zone, arrondi, arrondi, pinceau);
        } else {
            toile.drawOval(zone, pinceau);
        }
    }

    /**
     * Cadre la boucle. La zone est agrandie vers le nord (moitié de sa hauteur)
     * pour que l'encart du haut ne cache aucun repère.
     */
    private void recentrer(boolean anime) {
        BoundingBox zone = boucle.getBounds();
        double hauteur = zone.getLatNorth() - zone.getLatSouth();
        BoundingBox zoneAvecMarge = new BoundingBox(zone.getLatNorth() + hauteur / 2,
                zone.getLonEast(), zone.getLatSouth(), zone.getLonWest());
        carte.zoomToBoundingBox(zoneAvecMarge, anime, 80);
    }

    // La carte suit le cycle de vie du fragment (obligatoire avec osmdroid)
    @Override
    public void onResume() {
        super.onResume();
        carte.onResume();
    }

    @Override
    public void onPause() {
        super.onPause();
        carte.onPause();
    }
}
