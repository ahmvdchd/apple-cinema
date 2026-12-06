package com.firetv.applecinema

import android.graphics.Color
import android.graphics.drawable.Drawable

data class Media(val id: String, val title: String, val meta: String, val desc: String, val color: Int)
data class AppEntry(val pkg: String, val label: String, val icon: Drawable, val isBanner: Boolean)
data class Tag(val section: String, val id: String)

/**
 * Catalogue local (hors ligne). Titres fictifs d'exemple : remplacez-les par les vôtres.
 * Pour des affiches réelles : ajoutez res/drawable-nodpi/poster_<id>.jpg
 * (et optionnellement backdrop_<id>.jpg, 16:9, pour le bandeau principal).
 */
object Catalog {
    val films = listOf(
        Media("horizon_rouge", "Horizon Rouge", "2024 · Science-fiction", "Une pilote d'exploration découvre un signal venu d'au-delà du système solaire.", Color.parseColor("#8B1E2D")),
        Media("nuit_blanche", "Nuit Blanche", "2023 · Thriller", "Une nuit, une ville, et un secret que personne ne devait connaître.", Color.parseColor("#2C3E6B")),
        Media("la_derniere_vague", "La Dernière Vague", "2022 · Aventure", "Un surfeur retourne sur l'île où tout a commencé pour affronter la tempête du siècle.", Color.parseColor("#0F6E7A")),
        Media("cendres", "Cendres", "2024 · Drame", "Trois générations se retrouvent autour d'un héritage que chacun voudrait oublier.", Color.parseColor("#6B4A2C")),
        Media("echo", "Écho", "2021 · Mystère", "Une ingénieure du son entend une voix qui n'aurait jamais dû être enregistrée.", Color.parseColor("#4A2C6B")),
        Media("terre_promise", "Terre Promise", "2023 · Western", "Un convoi traverse le désert, poursuivi par son propre passé.", Color.parseColor("#8A5A1E"))
    )

    val series = listOf(
        Media("la_station", "La Station", "2024 · 2 saisons · Science-fiction", "Huit chercheurs, une base polaire, et une anomalie qui grandit.", Color.parseColor("#1E5F8B")),
        Media("maison_blanche", "Maison Blanche", "2023 · 3 saisons · Drame", "Une famille d'architectes face à la chute de son empire.", Color.parseColor("#5A5A5E")),
        Media("brume", "Brume", "2022 · 1 saison · Policier", "Dans un port du nord, chaque disparition cache la suivante.", Color.parseColor("#2E6B4A")),
        Media("les_heritiers", "Les Héritiers", "2024 · 2 saisons · Comédie", "Quatre cousins, un testament absurde, zéro scrupule.", Color.parseColor("#8B3A6B")),
        Media("signal_perdu", "Signal Perdu", "2021 · 4 saisons · Suspense", "Chaque épisode, une radio pirate prédit un événement de plus.", Color.parseColor("#7A2E2E")),
        Media("l_atelier", "L'Atelier", "2023 · 1 saison · Documentaire", "Dans les coulisses d'un atelier d'horlogerie de haute précision.", Color.parseColor("#6B6B2C"))
    )
}
