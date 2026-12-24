#!/usr/bin/env python3
"""
Textos de Repisa en todos los idiomas. Ejecuta este archivo para regenerar
app/src/main/res/values*/strings.xml:

    python3 tools/i18n/strings.py

Cada entrada: clave, {idioma: texto}. Idiomas base: en, es, fr, de, it, pt (Brasil).
Variantes (es419, enGB, ptPT) solo cuando difieren; si no, se usa la base.
Para añadir un idioma: añade su columna aquí y su carpeta en LOCALES.
"""
import os
import re

LOCALES = {
    "en": "values",            # inglés (EE. UU.): también es el idioma por defecto
    "enGB": "values-en-rGB",
    "es": "values-es",         # español (España)
    "es419": "values-b+es+419",  # español (Latinoamérica)
    "fr": "values-fr",
    "de": "values-de",
    "it": "values-it",
    "pt": "values-pt-rBR",
    "ptPT": "values-pt-rPT",
}
FALLBACK = {"enGB": "en", "es419": "es", "ptPT": "pt"}

S = {}


def s(key, en, es, fr, de, it, pt, **variants):
    S[key] = dict(en=en, es=es, fr=fr, de=de, it=it, pt=pt, **variants)


# ------------------------------------------------------------------ General
s("back", "Back", "Volver", "Retour", "Zurück", "Indietro", "Voltar")
s("close", "Close", "Cerrar", "Fermer", "Schließen", "Chiudi", "Fechar")
s("cancel", "Cancel", "Cancelar", "Annuler", "Abbrechen", "Annulla", "Cancelar")
s("save", "Save", "Guardar", "Enregistrer", "Speichern", "Salva", "Salvar", ptPT="Guardar")
s("search", "Search", "Buscar", "Rechercher", "Suchen", "Cerca", "Buscar", ptPT="Pesquisar")
s("settings", "Settings", "Ajustes", "Paramètres", "Einstellungen", "Impostazioni", "Configurações",
  es419="Configuración", ptPT="Definições")
s("sync", "Sync", "Sincronizar", "Synchroniser", "Synchronisieren", "Sincronizza", "Sincronizar")
s("sync_all", "Sync all", "Sincronizar todo", "Tout synchroniser", "Alles synchronisieren", "Sincronizza tutto",
  "Sincronizar tudo")
s("remove", "Remove", "Quitar", "Retirer", "Entfernen", "Rimuovi", "Remover")
s("done", "Done", "Listo", "Terminé", "Fertig", "Fatto", "Pronto", ptPT="Concluído")

# ------------------------------------------------------------------ Repisa / barra superior
s("games_count_one", "%1$d game", "%1$d juego", "%1$d jeu", "%1$d Spiel", "%1$d gioco", "%1$d jogo")
s("games_count_other", "%1$d games", "%1$d juegos", "%1$d jeux", "%1$d Spiele", "%1$d giochi", "%1$d jogos")
s("hours_played", "%1$d h played", "%1$d h jugadas", "%1$d h jouées", "%1$d Std. gespielt", "%1$d h giocate",
  "%1$d h jogadas")
s("search_hint", "Search title, genre, studio…", "Buscar título, género, estudio…", "Titre, genre, studio…",
  "Titel, Genre, Studio suchen…", "Cerca titolo, genere, studio…", "Buscar título, gênero, estúdio…",
  ptPT="Pesquisar título, género, estúdio…")
s("close_search", "Close search", "Cerrar búsqueda", "Fermer la recherche", "Suche schließen", "Chiudi ricerca",
  "Fechar busca", ptPT="Fechar pesquisa")
s("my_ratings", "My ratings", "Mis calificaciones", "Mes notes", "Meine Bewertungen", "Le mie valutazioni",
  "Minhas avaliações", ptPT="As minhas avaliações")
s("filter_all", "All", "Todo", "Tout", "Alle", "Tutto", "Tudo")
s("sort_label", "Sort", "Ordenar", "Trier", "Sortieren", "Ordina", "Ordenar")
s("group_label", "Shelves by", "Repisas por", "Étagères par", "Regale nach", "Scaffali per", "Prateleiras por")
s("hint_controls", "Tap a box or use the controller · A: view · X: play · Y: favorite · Select: change shelves",
  "Toca una caja o muévete con el mando · A: ver · X: jugar · Y: favorito · Select: cambiar repisas",
  "Touchez une boîte ou utilisez la manette · A : voir · X : jouer · Y : favori · Select : changer d’étagères",
  "Box antippen oder Controller nutzen · A: ansehen · X: spielen · Y: Favorit · Select: Regale wechseln",
  "Tocca una scatola o usa il controller · A: vedi · X: gioca · Y: preferito · Select: cambia scaffali",
  "Toque numa caixa ou use o controle · A: ver · X: jogar · Y: favorito · Select: trocar prateleiras",
  enGB="Tap a box or use the controller · A: view · X: play · Y: favourite · Select: change shelves",
  es419="Toca una caja o muévete con el control · A: ver · X: jugar · Y: favorito · Select: cambiar repisas",
  ptPT="Toque numa caixa ou use o comando · A: ver · X: jogar · Y: favorito · Select: mudar prateleiras")
s("empty_filtered", "No box matches the filter", "Ninguna caja coincide con el filtro",
  "Aucune boîte ne correspond au filtre", "Keine Box passt zum Filter", "Nessuna scatola corrisponde al filtro",
  "Nenhuma caixa corresponde ao filtro")
s("empty_title", "Your shelf is empty", "Tu repisa está vacía", "Votre étagère est vide", "Dein Regal ist leer",
  "Il tuo scaffale è vuoto", "Sua prateleira está vazia", ptPT="A sua prateleira está vazia")
s("empty_body", "Connect Steam, Epic Games or choose your ROM, ES-DE or RetroArch folders to fill it.",
  "Conecta Steam, Epic Games o elige tus carpetas de ROMs, ES-DE o RetroArch para llenarla.",
  "Connectez Steam, Epic Games ou choisissez vos dossiers de ROM, ES-DE ou RetroArch pour la remplir.",
  "Verbinde Steam, Epic Games oder wähle deine ROM-, ES-DE- oder RetroArch-Ordner, um es zu füllen.",
  "Collega Steam, Epic Games o scegli le cartelle di ROM, ES-DE o RetroArch per riempirlo.",
  "Conecte a Steam, a Epic Games ou escolha suas pastas de ROMs, ES-DE ou RetroArch para enchê-la.",
  ptPT="Ligue a Steam, a Epic Games ou escolha as suas pastas de ROMs, ES-DE ou RetroArch para a encher.")
s("open_settings", "Open settings", "Abrir ajustes", "Ouvrir les paramètres", "Einstellungen öffnen",
  "Apri impostazioni", "Abrir configurações", es419="Abrir configuración", ptPT="Abrir definições")
s("msg_group_changed", "Shelves by: %1$s", "Repisas por: %1$s", "Étagères par : %1$s", "Regale nach: %1$s",
  "Scaffali per: %1$s", "Prateleiras por: %1$s")

# Orden y agrupación
s("sort_alpha", "A – Z", "A – Z", "A – Z", "A – Z", "A – Z", "A – Z")
s("sort_playtime", "Playtime", "Tiempo de juego", "Temps de jeu", "Spielzeit", "Tempo di gioco", "Tempo de jogo")
s("sort_recent", "Recently played", "Jugado recientemente", "Joué récemment", "Zuletzt gespielt",
  "Giocati di recente", "Jogados recentemente")
s("sort_year", "Year", "Año", "Année", "Jahr", "Anno", "Ano")
s("sort_console", "Console", "Consola", "Console", "Konsole", "Console", "Console", ptPT="Consola")
s("sort_rating", "My rating", "Mi nota", "Ma note", "Meine Wertung", "Il mio voto", "Minha nota", ptPT="A minha nota")
s("sort_metacritic", "Metacritic", "Metacritic", "Metacritic", "Metacritic", "Metacritic", "Metacritic")
s("group_none", "All together", "Todo junto", "Tout ensemble", "Alles zusammen", "Tutto insieme", "Tudo junto")
s("group_genre", "Genre", "Género", "Genre", "Genre", "Genere", "Gênero", ptPT="Género")
s("group_console", "Console", "Consola", "Console", "Konsole", "Console", "Console", ptPT="Consola")
s("group_developer", "Studio", "Estudio", "Studio", "Studio", "Studio", "Estúdio")
s("group_source", "Platform", "Plataforma", "Plateforme", "Plattform", "Piattaforma", "Plataforma")
s("group_decade", "Decade", "Década", "Décennie", "Jahrzehnt", "Decennio", "Década")
s("group_favorites", "Favorites", "Favoritos", "Favoris", "Favoriten", "Preferiti", "Favoritos",
  enGB="Favourites")
s("shelf_my_collection", "My collection", "Mi colección", "Ma collection", "Meine Sammlung", "La mia collezione",
  "Minha coleção", ptPT="A minha coleção")
s("shelf_no_genre", "No genre", "Sin género", "Sans genre", "Ohne Genre", "Senza genere", "Sem gênero",
  ptPT="Sem género")
s("shelf_unknown_studio", "Unknown studio", "Estudio desconocido", "Studio inconnu", "Unbekanntes Studio",
  "Studio sconosciuto", "Estúdio desconhecido")
s("shelf_unknown_year", "Unknown year", "Año desconocido", "Année inconnue", "Unbekanntes Jahr", "Anno sconosciuto",
  "Ano desconhecido")
s("shelf_decade", "The %1$ds", "Años %1$d", "Années %1$d", "%1$der", "Anni %1$d", "Anos %1$d")
s("shelf_favorites", "★ Favorites", "★ Favoritos", "★ Favoris", "★ Favoriten", "★ Preferiti", "★ Favoritos",
  enGB="★ Favourites")
s("shelf_rest", "Everything else", "El resto", "Le reste", "Der Rest", "Il resto", "O resto")
s("source_steam", "Steam", "Steam", "Steam", "Steam", "Steam", "Steam")
s("source_epic", "Epic Games", "Epic Games", "Epic Games", "Epic Games", "Epic Games", "Epic Games")
s("source_emulators", "Emulators", "Emuladores", "Émulateurs", "Emulatoren", "Emulatori", "Emuladores")
s("console_other", "Other", "Otros", "Autres", "Andere", "Altro", "Outros")

# Tiempo
s("time_none", "Not played", "Sin jugar", "Jamais joué", "Nicht gespielt", "Mai giocato", "Não jogado")
s("time_min", "%1$d min", "%1$d min", "%1$d min", "%1$d Min.", "%1$d min", "%1$d min")
s("time_h", "%1$d h", "%1$d h", "%1$d h", "%1$d Std.", "%1$d h", "%1$d h")
s("time_h_min", "%1$d h %2$d min", "%1$d h %2$d min", "%1$d h %2$d min", "%1$d Std. %2$d Min.", "%1$d h %2$d min",
  "%1$d h %2$d min")

# ------------------------------------------------------------------ Ficha del juego
s("rate", "Rate", "Calificar", "Noter", "Bewerten", "Valuta", "Avaliar")
s("tag_family", "Steam Family", "Familia Steam", "Famille Steam", "Steam-Familie", "Famiglia Steam", "Família Steam")
s("stat_playtime", "Playtime", "Tiempo de juego", "Temps de jeu", "Spielzeit", "Tempo di gioco", "Tempo de jogo")
s("stat_tracked", "(%1$s measured by Repisa)", "(%1$s medidos por Repisa)", "(%1$s mesurés par Repisa)",
  "(%1$s von Repisa gemessen)", "(%1$s misurati da Repisa)", "(%1$s medidos pelo Repisa)")
s("stat_last_played", "Last played", "Última partida", "Dernière partie", "Zuletzt gespielt", "Ultima partita",
  "Última partida")
s("stat_studio", "Studio", "Estudio", "Studio", "Studio", "Studio", "Estúdio")
s("stat_publisher", "Publisher", "Editora", "Éditeur", "Publisher", "Editore", "Editora")
s("stat_year", "Year", "Año", "Année", "Jahr", "Anno", "Ano")
s("stat_file", "File", "Archivo", "Fichier", "Datei", "File", "Arquivo", ptPT="Ficheiro")
s("stat_genre", "Genre", "Género", "Genre", "Genre", "Genere", "Gênero", ptPT="Género")
s("play", "Play", "Jugar", "Jouer", "Spielen", "Gioca", "Jogar")
s("view_steam", "View on Steam", "Ver en Steam", "Voir sur Steam", "Auf Steam ansehen", "Vedi su Steam", "Ver na Steam")
s("view_store", "View in store", "Ver en la tienda", "Voir dans la boutique", "Im Store ansehen", "Vedi nello store",
  "Ver na loja")
s("favorite", "Favorite", "Favorito", "Favori", "Favorit", "Preferito", "Favorito", enGB="Favourite")
s("mark_favorite", "Mark as favorite", "Marcar favorito", "Ajouter aux favoris", "Als Favorit markieren",
  "Aggiungi ai preferiti", "Marcar como favorito", enGB="Mark as favourite")
s("search_cover", "Find cover", "Buscar carátula", "Chercher une jaquette", "Cover suchen", "Cerca copertina",
  "Buscar capa", es419="Buscar portada", ptPT="Procurar capa")
s("edit_data", "Edit details", "Editar datos", "Modifier les infos", "Daten bearbeiten", "Modifica dati",
  "Editar dados")
s("edit_title", "Edit %1$s", "Editar %1$s", "Modifier %1$s", "%1$s bearbeiten", "Modifica %1$s", "Editar %1$s")
s("field_title", "Title", "Título", "Titre", "Titel", "Titolo", "Título")
s("field_genres", "Genres (comma separated)", "Géneros (separados por comas)", "Genres (séparés par des virgules)",
  "Genres (durch Kommas getrennt)", "Generi (separati da virgole)", "Gêneros (separados por vírgulas)",
  ptPT="Géneros (separados por vírgulas)")
s("field_cover_url", "Cover URL", "URL de la carátula", "URL de la jaquette", "Cover-URL", "URL della copertina",
  "URL da capa", es419="URL de la portada")
s("my_score", "My rating", "Mi nota", "Ma note", "Meine Wertung", "Il mio voto", "Minha nota", ptPT="A minha nota")
s("rate_action", "Rate ★", "Calificar ★", "Noter ★", "Bewerten ★", "Valuta ★", "Avaliar ★")
s("not_available", "Not available", "No disponible", "Indisponible", "Nicht verfügbar", "Non disponibile", "Não disponível")
s("press", "critics", "prensa", "presse", "Presse", "stampa", "crítica")
s("users", "users", "usuarios", "joueurs", "Nutzer", "utenti", "usuários", ptPT="utilizadores")
s("hltb_main", "Story", "Historia", "Histoire", "Story", "Storia", "História")
s("hltb_extra", "+ Extras", "+ Extras", "+ Extras", "+ Extras", "+ Extra", "+ Extras")
s("hltb_complete", "100%", "100 %", "100 %", "100 %", "100%", "100%")

# ------------------------------------------------------------------ Calificaciones
s("what_you_rate", "What you rate", "Qué calificas", "Ce que vous notez", "Was du bewertest", "Cosa valuti",
  "O que você avalia", ptPT="O que avalia")
s("weight_pct", "Weight %", "Peso %", "Poids %", "Gewicht %", "Peso %", "Peso %")
s("score_of", "Score /%1$d", "Nota /%1$d", "Note /%1$d", "Note /%1$d", "Voto /%1$d", "Nota /%1$d")
s("pct_of_score", "%1$s%% of the score", "%1$s %% de la nota", "%1$s %% de la note", "%1$s %% der Wertung",
  "%1$s%% del voto", "%1$s%% da nota")
s("new_aspect", "New aspect", "Nuevo aspecto", "Nouvel aspect", "Neuer Aspekt", "Nuovo aspetto", "Novo aspecto")
s("add_aspect", "Add something to rate", "Añadir algo que calificar", "Ajouter quelque chose à noter",
  "Etwas zum Bewerten hinzufügen", "Aggiungi qualcosa da valutare", "Adicionar algo para avaliar")
s("weights_sum",
  "Weights add up to %1$s%%: they're applied proportionally, so they don't need to add up to 100.",
  "Los pesos suman %1$s %%: se reparten en proporción, así que no hace falta que sumen 100.",
  "Les poids totalisent %1$s %% : ils sont répartis proportionnellement, pas besoin d’arriver à 100.",
  "Die Gewichte ergeben %1$s %%: Sie werden anteilig verteilt und müssen nicht 100 ergeben.",
  "I pesi sommano %1$s%%: vengono ripartiti in proporzione, non serve che facciano 100.",
  "Os pesos somam %1$s%%: são distribuídos proporcionalmente, não precisam somar 100.")
s("comment_optional", "Comment (optional)", "Comentario (opcional)", "Commentaire (facultatif)",
  "Kommentar (optional)", "Commento (facoltativo)", "Comentário (opcional)")
s("delete_rating", "Delete rating", "Borrar calificación", "Supprimer la note", "Bewertung löschen",
  "Elimina valutazione", "Apagar avaliação")
s("use_template", "Use template", "Usar plantilla", "Utiliser le modèle", "Vorlage verwenden", "Usa modello",
  "Usar modelo")
s("rated_empty", "You haven't rated any game yet. Open one and tap the star next to the X.",
  "Todavía no has calificado ningún juego. Abre uno y pulsa la estrella que hay junto a la X.",
  "Vous n’avez encore noté aucun jeu. Ouvrez-en un et touchez l’étoile à côté du X.",
  "Du hast noch kein Spiel bewertet. Öffne eines und tippe auf den Stern neben dem X.",
  "Non hai ancora valutato nessun gioco. Aprine uno e tocca la stella accanto alla X.",
  "Você ainda não avaliou nenhum jogo. Abra um e toque na estrela ao lado do X.",
  ptPT="Ainda não avaliou nenhum jogo. Abra um e toque na estrela ao lado do X.")
s("rated_subtitle", "%1$s · scale %2$s", "%1$s · escala %2$s", "%1$s · échelle %2$s", "%1$s · Skala %2$s",
  "%1$s · scala %2$s", "%1$s · escala %2$s")
s("rating_settings", "Rating settings", "Ajustes de calificación", "Réglages des notes", "Bewertungseinstellungen",
  "Impostazioni valutazioni", "Ajustes de avaliação", es419="Configuración de calificación",
  ptPT="Definições de avaliação")
s("scale_title", "Scale", "Escala", "Échelle", "Skala", "Scala", "Escala")
s("scale_hint", "Scale used to enter and show scores. You can change it anytime: existing scores convert automatically.",
  "Escala con la que pones y ves las notas. Puedes cambiarla cuando quieras: las notas ya puestas se convierten solas.",
  "Échelle pour saisir et afficher les notes. Modifiable à tout moment : les notes existantes sont converties.",
  "Skala zum Eingeben und Anzeigen. Jederzeit änderbar: vorhandene Wertungen werden umgerechnet.",
  "Scala per inserire e mostrare i voti. Puoi cambiarla quando vuoi: i voti esistenti si convertono da soli.",
  "Escala para dar e ver as notas. Pode mudar quando quiser: as notas já dadas são convertidas.")
s("template_general", "General", "General", "Général", "Allgemein", "Generale", "Geral")
s("templates_title", "Templates", "Plantillas", "Modèles", "Vorlagen", "Modelli", "Modelos")
s("templates_hint", "Make as many as you like (Action, Gacha, RPG...), each with its own criteria and weights. When you rate a game, pick the one you want (you can also save a new one from there).",
  "Crea todas las que quieras (Acción, Gacha, Rol...), cada una con sus criterios y porcentajes. Al calificar un juego eliges la que quieras (y también puedes guardar una nueva desde ahí).",
  "Créez-en autant que vous voulez (Action, Gacha, RPG...), chacun avec ses critères et ses poids. En notant un jeu, choisissez celui que vous voulez (ou enregistrez-en un nouveau depuis là).",
  "Erstelle so viele du willst (Action, Gacha, Rollenspiel …), jede mit eigenen Kriterien und Gewichtungen. Beim Bewerten wählst du die passende (oder speicherst dort eine neue).",
  "Creane quanti vuoi (Azione, Gacha, GDR...), ognuno con i suoi criteri e pesi. Quando voti un gioco scegli quello che vuoi (o ne salvi uno nuovo da lì).",
  "Crie quantos quiser (Ação, Gacha, RPG...), cada um com seus critérios e porcentagens. Ao avaliar um jogo, escolha o que quiser (ou salve um novo dali).",
  ptPT="Crie quantos quiser (Ação, Gacha, RPG...), cada um com os seus critérios e percentagens. Ao avaliar um jogo, escolha o que quiser (ou guarde um novo a partir daí).")
s("template_new", "New template", "Nueva plantilla", "Nouveau modèle", "Neue Vorlage", "Nuovo modello", "Novo modelo")
s("template_name", "Template name", "Nombre de la plantilla", "Nom du modèle", "Name der Vorlage", "Nome del modello", "Nome do modelo")
s("template_save_as", "Save as template", "Guardar como plantilla", "Enregistrer comme modèle", "Als Vorlage speichern",
  "Salva come modello", "Salvar como modelo", ptPT="Guardar como modelo")
s("template_delete", "Delete template", "Borrar plantilla", "Supprimer le modèle", "Vorlage löschen", "Elimina modello", "Apagar modelo")
s("template_pick", "Template:", "Plantilla:", "Modèle :", "Vorlage:", "Modello:", "Modelo:")
s("template_title", "Template", "Plantilla", "Modèle", "Vorlage", "Modello", "Modelo")
s("template_hint",
  "What gets rated by default in each new game and how much each part weighs. In each game you can add, remove or rename anything.",
  "Lo que se califica por defecto en cada juego nuevo y cuánto pesa cada cosa. En cada juego puedes añadir, quitar o renombrar lo que quieras.",
  "Ce qui est noté par défaut pour chaque jeu et le poids de chaque partie. Dans chaque jeu, vous pouvez ajouter, retirer ou renommer.",
  "Was standardmäßig bei jedem Spiel bewertet wird und wie viel es zählt. In jedem Spiel kannst du alles hinzufügen, entfernen oder umbenennen.",
  "Cosa si valuta di default in ogni gioco e quanto pesa ogni parte. In ogni gioco puoi aggiungere, togliere o rinominare.",
  "O que é avaliado por padrão em cada jogo novo e quanto pesa cada parte. Em cada jogo pode adicionar, remover ou renomear.",
  ptPT="O que é avaliado por omissão em cada jogo novo e quanto pesa cada parte. Em cada jogo pode adicionar, remover ou mudar o nome.")
s("save_template", "Save template", "Guardar plantilla", "Enregistrer le modèle", "Vorlage speichern",
  "Salva modello", "Salvar modelo", ptPT="Guardar modelo")
s("restore_template", "Restore default", "Restaurar la original", "Rétablir l’original", "Original wiederherstellen",
  "Ripristina originale", "Restaurar o original")
s("scale_5", "0 to 5", "Del 0 al 5", "De 0 à 5", "0 bis 5", "Da 0 a 5", "De 0 a 5")
s("scale_10", "0 to 10", "Del 0 al 10", "De 0 à 10", "0 bis 10", "Da 0 a 10", "De 0 a 10")
s("scale_100", "0 to 100", "Del 0 al 100", "De 0 à 100", "0 bis 100", "Da 0 a 100", "De 0 a 100")
s("crit_gameplay", "Gameplay", "Jugabilidad", "Gameplay", "Gameplay", "Giocabilità", "Jogabilidade")
s("crit_story", "Story", "Historia", "Histoire", "Story", "Trama", "História")
s("crit_graphics", "Graphics & art", "Gráficos y arte", "Graphismes et direction artistique", "Grafik & Stil",
  "Grafica e arte", "Gráficos e arte")
s("crit_music", "Music & sound", "Música y sonido", "Musique et son", "Musik & Sound", "Musica e sonoro",
  "Música e som")
s("crit_length", "Length & replay value", "Duración y rejugabilidad", "Durée et rejouabilité",
  "Umfang & Wiederspielwert", "Durata e rigiocabilità", "Duração e rejogabilidade")

# ------------------------------------------------------------------ Buscador de carátulas
s("cover_search_title", "Find cover · %1$s", "Buscar carátula · %1$s", "Chercher une jaquette · %1$s",
  "Cover suchen · %1$s", "Cerca copertina · %1$s", "Buscar capa · %1$s", es419="Buscar portada · %1$s",
  ptPT="Procurar capa · %1$s")
s("game_name", "Game name", "Nombre del juego", "Nom du jeu", "Spielname", "Nome del gioco", "Nome do jogo")
s("sgdb_tip", "Tip: add your free SteamGridDB key in Settings → Covers & data for many more covers.",
  "Consejo: añade tu clave gratuita de SteamGridDB en Ajustes → Carátulas y datos para tener muchas más carátulas.",
  "Astuce : ajoutez votre clé SteamGridDB gratuite dans Paramètres → Jaquettes et données pour bien plus de jaquettes.",
  "Tipp: Füge deinen kostenlosen SteamGridDB-Schlüssel unter Einstellungen → Cover & Daten hinzu.",
  "Consiglio: aggiungi la tua chiave gratuita di SteamGridDB in Impostazioni → Copertine e dati.",
  "Dica: adicione sua chave gratuita do SteamGridDB em Configurações → Capas e dados para ter muito mais capas.",
  es419="Consejo: agrega tu clave gratuita de SteamGridDB en Configuración → Portadas y datos para tener muchas más portadas.",
  ptPT="Dica: adicione a sua chave gratuita do SteamGridDB em Definições → Capas e dados para ter muitas mais capas.")
s("cover_conn_failed", "Couldn't connect to: %1$s. Check your internet connection.",
  "No se pudo conectar con: %1$s. Revisa la conexión a internet.",
  "Connexion impossible à : %1$s. Vérifiez votre connexion internet.",
  "Keine Verbindung zu: %1$s. Prüfe deine Internetverbindung.",
  "Impossibile connettersi a: %1$s. Controlla la connessione.",
  "Não foi possível conectar a: %1$s. Verifique sua conexão.", ptPT="Não foi possível ligar a: %1$s. Verifique a ligação à internet.")
s("cover_none", "Nothing found. Try fewer words or the English name.",
  "No se encontró nada. Prueba con menos palabras o con el nombre en inglés.",
  "Rien trouvé. Essayez avec moins de mots ou le nom anglais.",
  "Nichts gefunden. Versuche weniger Wörter oder den englischen Namen.",
  "Nessun risultato. Prova con meno parole o con il nome inglese.",
  "Nada encontrado. Tente menos palavras ou o nome em inglês.")
s("all_sources", "all", "todos", "tous", "alle", "tutti", "todos")

# ------------------------------------------------------------------ Segunda pantalla
s("most_played", "Most played", "Los más jugados", "Les plus joués", "Am meisten gespielt", "I più giocati",
  "Os mais jogados")

# ------------------------------------------------------------------ Ajustes: cuentas
s("steam_linked", "Account linked: %1$s", "Cuenta vinculada: %1$s", "Compte lié : %1$s", "Konto verknüpft: %1$s",
  "Account collegato: %1$s", "Conta vinculada: %1$s", ptPT="Conta associada: %1$s")
s("steam_linked_key", "Linked with an API key", "Vinculada con clave de API", "Lié avec une clé API",
  "Mit API-Schlüssel verknüpft", "Collegato con chiave API", "Vinculada com chave de API", ptPT="Associada com chave de API")
s("steam_link_hint",
  "Sign in on Steam's official page (username or the Steam app QR code). Repisa only reads your games and hours; your password never goes through the app.",
  "Inicia sesión en la página oficial de Steam (con tu usuario o el QR de la app de Steam). Repisa solo lee tus juegos y horas; tu contraseña no pasa por la app.",
  "Connectez-vous sur la page officielle de Steam (identifiant ou QR de l’app Steam). Repisa ne lit que vos jeux et vos heures ; votre mot de passe ne passe pas par l’app.",
  "Melde dich auf der offiziellen Steam-Seite an (Benutzername oder QR der Steam-App). Repisa liest nur deine Spiele und Stunden; dein Passwort geht nicht durch die App.",
  "Accedi alla pagina ufficiale di Steam (utente o QR dell’app Steam). Repisa legge solo giochi e ore; la password non passa dall’app.",
  "Entre na página oficial da Steam (usuário ou QR do app da Steam). O Repisa só lê seus jogos e horas; sua senha não passa pelo app.",
  ptPT="Inicie sessão na página oficial da Steam (utilizador ou QR da app Steam). O Repisa só lê os seus jogos e horas; a palavra-passe não passa pela app.")
s("steam_link", "Link Steam account", "Vincular cuenta de Steam", "Lier le compte Steam", "Steam-Konto verknüpfen",
  "Collega account Steam", "Vincular conta da Steam", ptPT="Associar conta Steam")
s("unlink", "Unlink", "Desvincular", "Délier", "Trennen", "Scollega", "Desvincular", ptPT="Desassociar")
s("steam_advanced_show", "Advanced: use an API key instead", "Avanzado: usar una clave de API",
  "Avancé : utiliser une clé API", "Erweitert: API-Schlüssel verwenden", "Avanzato: usa una chiave API",
  "Avançado: usar uma chave de API")
s("steam_advanced_hide", "Hide advanced option", "Ocultar opción avanzada", "Masquer l’option avancée",
  "Erweiterte Option ausblenden", "Nascondi opzione avanzata", "Ocultar opção avançada")
s("steam_key_hint", "Steam Web API key and your SteamID64 or profile URL. 'Game details' must be Public.",
  "Clave de la Steam Web API y tu SteamID64 o URL de perfil. 'Detalles de juegos' debe estar en Público.",
  "Clé Steam Web API et votre SteamID64 ou URL de profil. « Détails des jeux » doit être public.",
  "Steam-Web-API-Schlüssel und deine SteamID64 oder Profil-URL. „Spieldetails“ muss öffentlich sein.",
  "Chiave Steam Web API e il tuo SteamID64 o URL del profilo. «Dettagli dei giochi» deve essere pubblico.",
  "Chave da Steam Web API e seu SteamID64 ou URL do perfil. 'Detalhes de jogos' deve estar público.")
s("steam_get_key", "Get a key at steamcommunity.com/dev/apikey", "Conseguir clave en steamcommunity.com/dev/apikey",
  "Obtenir une clé sur steamcommunity.com/dev/apikey", "Schlüssel auf steamcommunity.com/dev/apikey holen",
  "Ottieni una chiave su steamcommunity.com/dev/apikey", "Obter chave em steamcommunity.com/dev/apikey")
s("steam_key", "Steam API key", "Clave de API de Steam", "Clé API Steam", "Steam-API-Schlüssel", "Chiave API Steam",
  "Chave de API da Steam")
s("steam_user", "SteamID64 / profile", "SteamID64 / perfil", "SteamID64 / profil", "SteamID64 / Profil",
  "SteamID64 / profilo", "SteamID64 / perfil")
s("save_and_sync", "Save and sync", "Guardar y sincronizar", "Enregistrer et synchroniser", "Speichern und synchronisieren",
  "Salva e sincronizza", "Salvar e sincronizar", ptPT="Guardar e sincronizar")
s("epic_connected", "Connected as %1$s", "Conectado como %1$s", "Connecté en tant que %1$s", "Verbunden als %1$s",
  "Connesso come %1$s", "Conectado como %1$s", ptPT="Ligado como %1$s")
s("epic_connected_plain", "Connected", "Conectado", "Connecté", "Verbunden", "Connesso", "Conectado", ptPT="Ligado")
s("sign_out", "Sign out", "Cerrar sesión", "Se déconnecter", "Abmelden", "Esci", "Sair", ptPT="Terminar sessão")
s("epic_link_hint",
  "Sign in on Epic's official page inside the app with your email and password. Repisa only reads your library and playtime.",
  "Inicia sesión en la página oficial de Epic dentro de la app con tu correo y contraseña. Repisa solo lee tu biblioteca y tu tiempo de juego.",
  "Connectez-vous sur la page officielle d’Epic dans l’app avec votre e-mail et mot de passe. Repisa ne lit que votre bibliothèque et votre temps de jeu.",
  "Melde dich in der App auf der offiziellen Epic-Seite mit E-Mail und Passwort an. Repisa liest nur deine Bibliothek und Spielzeit.",
  "Accedi alla pagina ufficiale di Epic nell’app con email e password. Repisa legge solo la libreria e il tempo di gioco.",
  "Entre na página oficial da Epic dentro do app com e-mail e senha. O Repisa só lê sua biblioteca e tempo de jogo.",
  ptPT="Inicie sessão na página oficial da Epic dentro da app com e-mail e palavra-passe. O Repisa só lê a biblioteca e o tempo de jogo.")
s("epic_link", "Link Epic Games account", "Vincular cuenta de Epic Games", "Lier le compte Epic Games",
  "Epic-Games-Konto verknüpfen", "Collega account Epic Games", "Vincular conta da Epic Games",
  ptPT="Associar conta Epic Games")
s("other_methods_show", "Other sign-in methods", "Otros métodos de inicio de sesión", "Autres méthodes de connexion",
  "Andere Anmeldemethoden", "Altri metodi di accesso", "Outros métodos de login", ptPT="Outros métodos de início de sessão")
s("other_methods_hide", "Hide other methods", "Ocultar otros métodos", "Masquer les autres méthodes",
  "Andere Methoden ausblenden", "Nascondi altri metodi", "Ocultar outros métodos")
s("epic_code_hint",
  "With a code (if you sign in with Google, Xbox, PlayStation or Steam): the app shows a code and a QR for epicgames.com/activate.",
  "Con código (si entras con Google, Xbox, PlayStation o Steam): la app muestra un código y un QR para epicgames.com/activate.",
  "Avec un code (si vous vous connectez via Google, Xbox, PlayStation ou Steam) : l’app affiche un code et un QR pour epicgames.com/activate.",
  "Mit Code (bei Anmeldung über Google, Xbox, PlayStation oder Steam): Die App zeigt einen Code und QR für epicgames.com/activate.",
  "Con codice (se accedi con Google, Xbox, PlayStation o Steam): l’app mostra un codice e un QR per epicgames.com/activate.",
  "Com código (se entra com Google, Xbox, PlayStation ou Steam): o app mostra um código e um QR para epicgames.com/activate.",
  ptPT="Com código (se entra com Google, Xbox, PlayStation ou Steam): a app mostra um código e um QR para epicgames.com/activate.")
s("epic_link_code", "Link with a code", "Vincular con código", "Lier avec un code", "Mit Code verknüpfen",
  "Collega con codice", "Vincular com código", ptPT="Associar com código")
s("epic_browser_hint", "Or open it in the browser, sign in and paste the \"authorizationCode\" value here:",
  "O ábrelo en el navegador, inicia sesión y pega aquí el valor de \"authorizationCode\":",
  "Ou ouvrez-le dans le navigateur, connectez-vous et collez ici la valeur \"authorizationCode\" :",
  "Oder öffne es im Browser, melde dich an und füge hier den Wert \"authorizationCode\" ein:",
  "Oppure aprilo nel browser, accedi e incolla qui il valore \"authorizationCode\":",
  "Ou abra no navegador, entre e cole aqui o valor de \"authorizationCode\":")
s("epic_open_browser", "Open Epic login in the browser", "Abrir el login de Epic en el navegador",
  "Ouvrir la connexion Epic dans le navigateur", "Epic-Anmeldung im Browser öffnen", "Apri il login di Epic nel browser",
  "Abrir o login da Epic no navegador")
s("epic_auth_code", "Authorization code", "Código de autorización", "Code d’autorisation", "Autorisierungscode",
  "Codice di autorizzazione", "Código de autorização")
s("use_code", "Use code", "Usar código", "Utiliser le code", "Code verwenden", "Usa codice", "Usar código")
s("epic_requesting", "Requesting a code from Epic…", "Pidiendo un código a Epic…", "Demande d’un code à Epic…",
  "Code wird bei Epic angefordert…", "Richiesta di un codice a Epic…", "Pedindo um código à Epic…")
s("epic_step1", "1. Open epicgames.com/activate (or scan the QR with your phone)",
  "1. Abre epicgames.com/activate (o escanea el QR con el móvil)",
  "1. Ouvrez epicgames.com/activate (ou scannez le QR avec votre téléphone)",
  "1. Öffne epicgames.com/activate (oder scanne den QR mit dem Handy)",
  "1. Apri epicgames.com/activate (o scansiona il QR col telefono)",
  "1. Abra epicgames.com/activate (ou escaneie o QR com o celular)",
  es419="1. Abre epicgames.com/activate (o escanea el QR con el celular)",
  ptPT="1. Abra epicgames.com/activate (ou leia o QR com o telemóvel)")
s("epic_step2", "2. Sign in and enter this code:", "2. Inicia sesión y escribe este código:",
  "2. Connectez-vous et saisissez ce code :", "2. Melde dich an und gib diesen Code ein:",
  "2. Accedi e inserisci questo codice:", "2. Entre e digite este código:", ptPT="2. Inicie sessão e escreva este código:")
s("epic_waiting", "Waiting for you to accept on the web…", "Esperando a que aceptes en la web…",
  "En attente de votre validation sur le web…", "Warte auf deine Bestätigung im Web…",
  "In attesa che accetti sul web…", "Aguardando você aceitar na web…", ptPT="À espera que aceite na web…")
s("epic_failed", "Couldn't link: %1$s", "No se pudo vincular: %1$s", "Échec de la liaison : %1$s",
  "Verknüpfung fehlgeschlagen: %1$s", "Impossibile collegare: %1$s", "Não foi possível vincular: %1$s",
  ptPT="Não foi possível associar: %1$s")
s("epic_failed_hint", "If it keeps happening, try \"Other sign-in methods\".",
  "Si se repite, prueba con \"Otros métodos de inicio de sesión\".",
  "Si cela se reproduit, essayez « Autres méthodes de connexion ».",
  "Wenn es wieder passiert, versuche „Andere Anmeldemethoden“.",
  "Se succede ancora, prova «Altri metodi di accesso».",
  "Se acontecer de novo, tente \"Outros métodos de login\".")
s("epic_done", "Account linked! Loading your library…", "¡Cuenta vinculada! Cargando tu biblioteca…",
  "Compte lié ! Chargement de votre bibliothèque…", "Konto verknüpft! Bibliothek wird geladen…",
  "Account collegato! Caricamento della libreria…", "Conta vinculada! Carregando sua biblioteca…",
  ptPT="Conta associada! A carregar a sua biblioteca…")
s("open_here", "Open here", "Abrir aquí", "Ouvrir ici", "Hier öffnen", "Apri qui", "Abrir aqui")
s("new_code", "Get another code", "Pedir otro código", "Demander un autre code", "Neuen Code anfordern",
  "Chiedi un altro codice", "Pedir outro código")

# ------------------------------------------------------------------ Ajustes: menú y submenús
s("menu_emulators", "Emulators", "Emuladores", "Émulateurs", "Emulatoren", "Emulatori", "Emuladores")
s("menu_emulators_sub", "ROM folders, ES-DE, RetroArch, Cocoon and emulator per system",
  "Carpetas de ROMs, ES-DE, RetroArch, Cocoon y emulador por sistema",
  "Dossiers de ROM, ES-DE, RetroArch, Cocoon et émulateur par système",
  "ROM-Ordner, ES-DE, RetroArch, Cocoon und Emulator pro System",
  "Cartelle ROM, ES-DE, RetroArch, Cocoon ed emulatore per sistema",
  "Pastas de ROMs, ES-DE, RetroArch, Cocoon e emulador por sistema")
s("menu_covers", "Covers & data", "Carátulas y datos", "Jaquettes et données", "Cover & Daten", "Copertine e dati",
  "Capas e dados", es419="Portadas y datos")
s("menu_covers_sub", "SteamGridDB and missing covers", "SteamGridDB y carátulas que faltan",
  "SteamGridDB et jaquettes manquantes", "SteamGridDB und fehlende Cover", "SteamGridDB e copertine mancanti",
  "SteamGridDB e capas que faltam", es419="SteamGridDB y portadas que faltan")
s("menu_playtime", "Playtime", "Tiempo de juego", "Temps de jeu", "Spielzeit", "Tempo di gioco", "Tempo de jogo")
s("menu_playtime_sub", "Automatic sync and Usage access", "Sincronización automática y Acceso a datos de uso",
  "Synchro automatique et accès aux données d’utilisation", "Automatische Synchronisierung und Nutzungszugriff",
  "Sincronizzazione automatica e accesso ai dati di utilizzo", "Sincronização automática e acesso a dados de uso",
  ptPT="Sincronização automática e acesso aos dados de utilização")
s("menu_display", "Display", "Pantalla", "Affichage", "Anzeige", "Schermo", "Tela", ptPT="Ecrã")
s("menu_display_sub", "Second screen and box size", "Segunda pantalla y tamaño de las cajas",
  "Second écran et taille des boîtes", "Zweiter Bildschirm und Boxgröße", "Secondo schermo e dimensione delle scatole",
  "Segunda tela e tamanho das caixas", ptPT="Segundo ecrã e tamanho das caixas")
s("menu_language", "Language", "Idioma", "Langue", "Sprache", "Lingua", "Idioma")
s("folder_deep_hint",
  "Tip: just choose the main folder (for example \"RetroArch\", \"Cocoon\" or \"ROMs\"). Repisa searches all its subfolders until it finds what it needs.",
  "Consejo: basta con elegir la carpeta principal (por ejemplo «RetroArch», «Cocoon» o «ROMs»). Repisa busca en todas sus subcarpetas hasta encontrar lo que necesita.",
  "Astuce : choisissez simplement le dossier principal (par ex. « RetroArch », « Cocoon » ou « ROMs »). Repisa cherche dans tous ses sous-dossiers.",
  "Tipp: Wähle einfach den Hauptordner (z. B. „RetroArch“, „Cocoon“ oder „ROMs“). Repisa durchsucht alle Unterordner.",
  "Consiglio: basta scegliere la cartella principale (ad es. «RetroArch», «Cocoon» o «ROMs»). Repisa cerca in tutte le sottocartelle.",
  "Dica: basta escolher a pasta principal (por exemplo \"RetroArch\", \"Cocoon\" ou \"ROMs\"). O Repisa procura em todas as subpastas até encontrar o que precisa.")
s("rom_hint",
  "Choose the folder where you keep your ROMs (one subfolder per system: snes, psx, ps2, gba, switch…, like ES-DE). You can add several.",
  "Elige la carpeta donde guardas los ROMs (una subcarpeta por sistema: snes, psx, ps2, gba, switch…, como ES-DE). Puedes añadir varias.",
  "Choisissez le dossier de vos ROM (un sous-dossier par système : snes, psx, ps2, gba, switch…, comme ES-DE). Vous pouvez en ajouter plusieurs.",
  "Wähle den Ordner mit deinen ROMs (ein Unterordner pro System: snes, psx, ps2, gba, switch…, wie ES-DE). Du kannst mehrere hinzufügen.",
  "Scegli la cartella delle ROM (una sottocartella per sistema: snes, psx, ps2, gba, switch…, come ES-DE). Puoi aggiungerne più di una.",
  "Escolha a pasta onde guarda as ROMs (uma subpasta por sistema: snes, psx, ps2, gba, switch…, como o ES-DE). Pode adicionar várias.")
s("add_rom_folder", "Add ROM folder", "Añadir carpeta de ROMs", "Ajouter un dossier de ROM", "ROM-Ordner hinzufügen",
  "Aggiungi cartella ROM", "Adicionar pasta de ROMs", es419="Agregar carpeta de ROMs")
s("esde_hint", "Optional: ES-DE folder (uses its covers, genres, studios and dates).",
  "Opcional: carpeta ES-DE (usa sus carátulas, géneros, estudios y fechas).",
  "Facultatif : dossier ES-DE (utilise ses jaquettes, genres, studios et dates).",
  "Optional: ES-DE-Ordner (nutzt Cover, Genres, Studios und Daten).",
  "Facoltativo: cartella ES-DE (usa copertine, generi, studi e date).",
  "Opcional: pasta do ES-DE (usa capas, gêneros, estúdios e datas).", ptPT="Opcional: pasta do ES-DE (usa capas, géneros, estúdios e datas).")
s("choose_esde", "Choose ES-DE folder", "Elegir carpeta ES-DE", "Choisir le dossier ES-DE", "ES-DE-Ordner wählen",
  "Scegli cartella ES-DE", "Escolher pasta do ES-DE")
s("ra_hint", "Optional: RetroArch folder (reads playlists and playtime). In RetroArch enable Settings → Saving → 'Save runtime logs'.",
  "Opcional: carpeta RetroArch (lee las playlists y el tiempo de juego). Activa en RetroArch Ajustes → Guardado → 'Guardar registros de tiempo de juego'.",
  "Facultatif : dossier RetroArch (lit les playlists et le temps de jeu). Dans RetroArch, activez Réglages → Sauvegarde → « Journaux de temps de jeu ».",
  "Optional: RetroArch-Ordner (liest Playlists und Spielzeit). In RetroArch Einstellungen → Speichern → „Laufzeit-Logs speichern“ aktivieren.",
  "Facoltativo: cartella RetroArch (legge playlist e tempo di gioco). In RetroArch attiva Impostazioni → Salvataggio → «Salva registro tempo di gioco».",
  "Opcional: pasta do RetroArch (lê playlists e tempo de jogo). No RetroArch ative Configurações → Salvamento → 'Salvar registros de tempo de jogo'.")
s("choose_ra", "Choose RetroArch folder", "Elegir carpeta RetroArch", "Choisir le dossier RetroArch",
  "RetroArch-Ordner wählen", "Scegli cartella RetroArch", "Escolher pasta do RetroArch")
s("cocoon_hint",
  "Cocoon (optional) — how to:\n1. In Cocoon: Settings → Library & Data → Export Metadata. If it asks for a folder, pick or create one (e.g. \"Cocoon export\") and remember it.\n2. Optional, for playtime: in Cocoon create a backup (Backup & Restore); it is saved in Cocoon's data folder.\n3. Here, tap \"Choose Cocoon folder\" and pick that folder (the export folder or Cocoon's data folder; Repisa looks inside subfolders).\n4. Repisa reads it right away and shows below what it found. Also works with ES-DE, Batocera and RetroBat.",
  "Cocoon (opcional) — cómo hacerlo:\n1. En Cocoon: Ajustes → Library & Data → Export Metadata. Si te pide una carpeta, elige o crea una (p. ej. «Cocoon export») y recuérdala.\n2. Opcional, para el tiempo de juego: en Cocoon crea una copia de seguridad (Backup & Restore); se guarda en la carpeta de datos de Cocoon.\n3. Aquí, pulsa «Elegir carpeta de Cocoon» y elige esa carpeta (la de la exportación o la carpeta de datos de Cocoon; Repisa busca también dentro de las subcarpetas).\n4. Repisa la lee al momento y te muestra abajo lo que encontró. Sirve también para ES-DE, Batocera y RetroBat.",
  "Cocoon (facultatif) — mode d’emploi :\n1. Dans Cocoon : Settings → Library & Data → Export Metadata. S’il demande un dossier, choisissez-en ou créez-en un (ex. « Cocoon export »).\n2. Facultatif, pour le temps de jeu : créez une sauvegarde dans Cocoon (Backup & Restore) ; elle est enregistrée dans le dossier de données de Cocoon.\n3. Ici, touchez « Choisir le dossier Cocoon » et choisissez ce dossier (export ou dossier de données ; Repisa cherche aussi dans les sous-dossiers).\n4. Repisa le lit aussitôt et affiche ci-dessous ce qu’il a trouvé. Fonctionne aussi avec ES-DE, Batocera et RetroBat.",
  "Cocoon (optional) – so geht’s:\n1. In Cocoon: Settings → Library & Data → Export Metadata. Wenn ein Ordner verlangt wird, einen wählen oder anlegen (z. B. „Cocoon export“).\n2. Optional, für die Spielzeit: in Cocoon ein Backup erstellen (Backup & Restore); es liegt im Cocoon-Datenordner.\n3. Hier „Cocoon-Ordner wählen“ tippen und diesen Ordner wählen (Export- oder Datenordner; Repisa sucht auch in Unterordnern).\n4. Repisa liest ihn sofort und zeigt unten, was gefunden wurde. Funktioniert auch mit ES-DE, Batocera und RetroBat.",
  "Cocoon (facoltativo) — come fare:\n1. In Cocoon: Settings → Library & Data → Export Metadata. Se chiede una cartella, scegline o creane una (es. «Cocoon export»).\n2. Facoltativo, per il tempo di gioco: crea un backup in Cocoon (Backup & Restore); viene salvato nella cartella dati di Cocoon.\n3. Qui, tocca «Scegli cartella Cocoon» e scegli quella cartella (export o cartella dati; Repisa cerca anche nelle sottocartelle).\n4. Repisa la legge subito e mostra qui sotto cosa ha trovato. Funziona anche con ES-DE, Batocera e RetroBat.",
  "Cocoon (opcional) — como fazer:\n1. No Cocoon: Settings → Library & Data → Export Metadata. Se pedir uma pasta, escolha ou crie uma (ex. \"Cocoon export\").\n2. Opcional, para o tempo de jogo: crie um backup no Cocoon (Backup & Restore); ele fica na pasta de dados do Cocoon.\n3. Aqui, toque em \"Escolher pasta do Cocoon\" e escolha essa pasta (a da exportação ou a de dados; o Repisa procura também nas subpastas).\n4. O Repisa lê na hora e mostra abaixo o que encontrou. Também funciona com ES-DE, Batocera e RetroBat.",
  es419="Cocoon (opcional) — cómo hacerlo:\n1. En Cocoon: Ajustes → Library & Data → Export Metadata. Si te pide una carpeta, elige o crea una (p. ej. «Cocoon export») y recuérdala.\n2. Opcional, para el tiempo de juego: en Cocoon crea una copia de seguridad (Backup & Restore); se guarda en la carpeta de datos de Cocoon.\n3. Aquí, toca «Elegir carpeta de Cocoon» y elige esa carpeta (la de la exportación o la carpeta de datos de Cocoon; Repisa busca también dentro de las subcarpetas).\n4. Repisa la lee al momento y te muestra abajo lo que encontró. Sirve también para ES-DE, Batocera y RetroBat.",
  ptPT="Cocoon (opcional) — como fazer:\n1. No Cocoon: Settings → Library & Data → Export Metadata. Se pedir uma pasta, escolha ou crie uma (ex. \"Cocoon export\").\n2. Opcional, para o tempo de jogo: crie uma cópia de segurança no Cocoon (Backup & Restore); fica na pasta de dados do Cocoon.\n3. Aqui, toque em \"Escolher pasta do Cocoon\" e escolha essa pasta (a da exportação ou a de dados; o Repisa procura também nas subpastas).\n4. O Repisa lê de imediato e mostra abaixo o que encontrou. Também funciona com ES-DE, Batocera e RetroBat.")
s("frontend_report",
  "Last read: %1$d game lists (%2$s) · %3$d games · %4$d with genre · %5$d with playtime · %6$d matched to your library (%7$d with playtime).",
  "Última lectura: %1$d listas de juegos (%2$s) · %3$d juegos · %4$d con género · %5$d con tiempo de juego · %6$d emparejados con tu biblioteca (%7$d con tiempo).",
  "Dernière lecture : %1$d listes (%2$s) · %3$d jeux · %4$d avec genre · %5$d avec temps de jeu · %6$d associés à votre bibliothèque (%7$d avec temps).",
  "Zuletzt gelesen: %1$d Spielelisten (%2$s) · %3$d Spiele · %4$d mit Genre · %5$d mit Spielzeit · %6$d deiner Bibliothek zugeordnet (%7$d mit Spielzeit).",
  "Ultima lettura: %1$d elenchi (%2$s) · %3$d giochi · %4$d con genere · %5$d con tempo di gioco · %6$d abbinati alla tua libreria (%7$d con tempo).",
  "Última leitura: %1$d listas de jogos (%2$s) · %3$d jogos · %4$d com gênero · %5$d com tempo de jogo · %6$d ligados à sua biblioteca (%7$d com tempo).",
  ptPT="Última leitura: %1$d listas de jogos (%2$s) · %3$d jogos · %4$d com género · %5$d com tempo de jogo · %6$d ligados à sua biblioteca (%7$d com tempo).")
s("frontend_report_backup",
  "Backups: %1$d files, %2$d games with playtime.",
  "Copias de seguridad: %1$d archivos, %2$d juegos con tiempo de juego.",
  "Sauvegardes : %1$d fichiers, %2$d jeux avec temps de jeu.",
  "Backups: %1$d Dateien, %2$d Spiele mit Spielzeit.",
  "Backup: %1$d file, %2$d giochi con tempo di gioco.",
  "Backups: %1$d arquivos, %2$d jogos com tempo de jogo.",
  ptPT="Cópias de segurança: %1$d ficheiros, %2$d jogos com tempo de jogo.")
s("frontend_report_empty",
  "⚠ No gamelist.xml or backup was found in this folder. Choose the folder where Cocoon exported the metadata (or its data folder).",
  "⚠ No se encontró ningún gamelist.xml ni copia de seguridad en esta carpeta. Elige la carpeta donde Cocoon exportó los metadatos (o su carpeta de datos).",
  "⚠ Aucun gamelist.xml ni sauvegarde dans ce dossier. Choisissez le dossier où Cocoon a exporté les métadonnées (ou son dossier de données).",
  "⚠ In diesem Ordner wurde keine gamelist.xml und kein Backup gefunden. Wähle den Ordner, in den Cocoon die Metadaten exportiert hat (oder seinen Datenordner).",
  "⚠ Nessun gamelist.xml né backup in questa cartella. Scegli la cartella in cui Cocoon ha esportato i metadati (o la sua cartella dati).",
  "⚠ Nenhum gamelist.xml nem backup nesta pasta. Escolha a pasta onde o Cocoon exportou os metadados (ou a pasta de dados dele).")
s("frontend_report_no_time",
  "The exported lists have no playtime (ES-DE's format has no field for it). For Cocoon's playtime, create a backup in Cocoon and choose its data folder too, or open your games from Repisa with Usage access enabled.",
  "Las listas exportadas no traen tiempo de juego (el formato de ES-DE no tiene ese dato). Para el tiempo de Cocoon, crea una copia de seguridad en Cocoon y elige su carpeta de datos, o abre los juegos desde Repisa con el Acceso a datos de uso activado.",
  "Les listes exportées ne contiennent pas de temps de jeu (le format ES-DE n’a pas ce champ). Pour celui de Cocoon, créez une sauvegarde et choisissez son dossier de données, ou lancez vos jeux depuis Repisa avec l’accès aux données d’utilisation.",
  "Die exportierten Listen enthalten keine Spielzeit (das ES-DE-Format hat dafür kein Feld). Für Cocoons Spielzeit ein Backup erstellen und den Datenordner wählen oder Spiele aus Repisa mit Nutzungsdatenzugriff starten.",
  "Gli elenchi esportati non hanno il tempo di gioco (il formato ES-DE non lo prevede). Per quello di Cocoon crea un backup e scegli la sua cartella dati, oppure avvia i giochi da Repisa con l’accesso ai dati di utilizzo.",
  "As listas exportadas não trazem tempo de jogo (o formato do ES-DE não tem esse campo). Para o tempo do Cocoon, crie um backup e escolha a pasta de dados dele, ou abra os jogos pelo Repisa com o Acesso ao uso ativado.",
  ptPT="As listas exportadas não trazem tempo de jogo (o formato do ES-DE não tem esse campo). Para o tempo do Cocoon, crie uma cópia de segurança e escolha a pasta de dados, ou abra os jogos pelo Repisa com o acesso a dados de utilização ativado.")
s("frontend_report_no_match",
  "None of these games matched your library. Make sure your ROM folders are added above.",
  "Ninguno de estos juegos coincidió con tu biblioteca. Comprueba que tus carpetas de ROMs estén añadidas arriba.",
  "Aucun de ces jeux ne correspond à votre bibliothèque. Vérifiez que vos dossiers de ROM sont ajoutés ci-dessus.",
  "Keines dieser Spiele passt zu deiner Bibliothek. Prüfe, ob deine ROM-Ordner oben hinzugefügt sind.",
  "Nessuno di questi giochi corrisponde alla tua libreria. Controlla che le cartelle ROM siano aggiunte qui sopra.",
  "Nenhum destes jogos corresponde à sua biblioteca. Verifique se as pastas de ROMs estão adicionadas acima.")
s("hide_game", "Remove from shelf", "Quitar de la repisa", "Retirer de l’étagère", "Aus dem Regal entfernen",
  "Togli dallo scaffale", "Tirar da estante", ptPT="Retirar da estante")
s("hide_game_confirm", "“%1$s” will no longer appear, even after syncing. You can bring it back in Settings → Display.",
  "«%1$s» dejará de aparecer, también al sincronizar. Puedes volver a mostrarlo en Ajustes → Pantalla.",
  "« %1$s » n’apparaîtra plus, même après synchronisation. Vous pouvez le rétablir dans Paramètres → Affichage.",
  "„%1$s“ wird nicht mehr angezeigt, auch nach dem Synchronisieren. Wiederherstellen unter Einstellungen → Anzeige.",
  "«%1$s» non apparirà più, anche dopo la sincronizzazione. Puoi ripristinarlo in Impostazioni → Schermo.",
  "\"%1$s\" não vai mais aparecer, mesmo ao sincronizar. Você pode mostrá-lo de novo em Ajustes → Tela.",
  ptPT="\"%1$s\" deixa de aparecer, mesmo ao sincronizar. Pode mostrá-lo de novo em Definições → Ecrã.")
s("msg_hidden", "Removed from the shelf: %1$s", "Quitado de la repisa: %1$s", "Retiré de l’étagère : %1$s",
  "Aus dem Regal entfernt: %1$s", "Tolto dallo scaffale: %1$s", "Tirado da estante: %1$s", ptPT="Retirado da estante: %1$s")
s("hidden_count", "Games removed from the shelf: %1$d", "Juegos quitados de la repisa: %1$d", "Jeux retirés de l’étagère : %1$d",
  "Aus dem Regal entfernte Spiele: %1$d", "Giochi tolti dallo scaffale: %1$d", "Jogos tirados da estante: %1$d",
  ptPT="Jogos retirados da estante: %1$d")
s("unhide_all", "Show them again", "Volver a mostrarlos", "Les réafficher", "Wieder anzeigen", "Mostrali di nuovo", "Mostrar de novo")
s("field_hours", "Hours", "Horas", "Heures", "Stunden", "Ore", "Horas")
s("field_minutes", "Minutes", "Minutos", "Minutes", "Minuten", "Minuti", "Minutos")
s("field_extra_time", "Time played outside Repisa (added to what Repisa and your platforms record)",
  "Tiempo jugado fuera de Repisa (se suma a lo que registran Repisa y tus plataformas)",
  "Temps joué hors de Repisa (s’ajoute à ce qu’enregistrent Repisa et vos plateformes)",
  "Außerhalb von Repisa gespielte Zeit (wird zu dem addiert, was Repisa und deine Plattformen erfassen)",
  "Tempo giocato fuori da Repisa (si somma a quello registrato da Repisa e dalle piattaforme)",
  "Tempo jogado fora do Repisa (soma-se ao que o Repisa e suas plataformas registram)")
s("field_total_time", "Total time played (replaces the current total)", "Tiempo total jugado (reemplaza el total actual)",
  "Temps de jeu total (remplace le total actuel)", "Gesamte Spielzeit (ersetzt die aktuelle Summe)",
  "Tempo di gioco totale (sostituisce il totale attuale)", "Tempo total jogado (substitui o total atual)")
s("manual_time_mode", "When you type a game's time by hand (Edit data):", "Al escribir el tiempo de un juego a mano (Editar datos):",
  "Quand vous saisissez le temps d’un jeu à la main (Modifier) :", "Wenn du die Zeit eines Spiels von Hand eingibst (Bearbeiten):",
  "Quando scrivi a mano il tempo di un gioco (Modifica dati):", "Ao digitar o tempo de um jogo à mão (Editar dados):",
  ptPT="Ao escrever o tempo de um jogo à mão (Editar dados):")
s("manual_time_add", "Add it to the recorded time", "Sumarlo al tiempo registrado", "L’ajouter au temps enregistré",
  "Zur erfassten Zeit addieren", "Sommarlo al tempo registrato", "Somar ao tempo registrado")
s("manual_time_total", "Use it as the game's total time", "Usarlo como tiempo total del juego", "L’utiliser comme temps total du jeu",
  "Als Gesamtspielzeit verwenden", "Usarlo come tempo totale del gioco", "Usar como tempo total do jogo")
s("reset_time", "Reset time", "Reiniciar tiempo", "Remettre le temps à zéro", "Zeit zurücksetzen", "Azzera tempo", "Zerar tempo",
  ptPT="Repor tempo")
s("reset_time_confirm", "The time played of “%1$s” will be set to 0. From now on, new play time is added again.",
  "El tiempo jugado de «%1$s» se pondrá en 0. Desde ahora se vuelve a sumar lo que juegues.",
  "Le temps de jeu de « %1$s » passera à 0. Le temps joué ensuite s’ajoutera à nouveau.",
  "Die Spielzeit von „%1$s“ wird auf 0 gesetzt. Ab jetzt wird neue Spielzeit wieder addiert.",
  "Il tempo di gioco di «%1$s» verrà azzerato. Da ora in poi il nuovo tempo si somma di nuovo.",
  "O tempo jogado de \"%1$s\" vai para 0. A partir de agora, o que você jogar volta a ser somado.",
  ptPT="O tempo jogado de \"%1$s\" passa a 0. A partir de agora, o que jogar volta a ser somado.")
s("stat_origin", "Comes from", "Origen", "Provenance", "Herkunft", "Origine", "Origem")
s("origin_rom_folder", "your ROM folder", "tu carpeta de ROMs", "votre dossier de ROM", "deinem ROM-Ordner", "la tua cartella ROM",
  "sua pasta de ROMs", ptPT="a sua pasta de ROMs")
s("origin_retroarch", "a RetroArch playlist", "una playlist de RetroArch", "une playlist RetroArch", "einer RetroArch-Playlist",
  "una playlist di RetroArch", "uma playlist do RetroArch")
s("origin_frontend", "ES-DE / Cocoon (no file)", "ES-DE / Cocoon (sin archivo)", "ES-DE / Cocoon (sans fichier)",
  "ES-DE / Cocoon (ohne Datei)", "ES-DE / Cocoon (senza file)", "ES-DE / Cocoon (sem arquivo)", ptPT="ES-DE / Cocoon (sem ficheiro)")
s("menu_data", "Backup and updates", "Copia de seguridad y versión", "Sauvegarde et mises à jour", "Sicherung und Updates",
  "Backup e aggiornamenti", "Backup e atualizações", ptPT="Cópia de segurança e atualizações")
s("menu_data_sub", "Export or import your data, new versions", "Exportar o importar tus datos, versiones nuevas",
  "Exporter ou importer vos données, nouvelles versions", "Daten exportieren oder importieren, neue Versionen",
  "Esporta o importa i tuoi dati, nuove versioni", "Exportar ou importar seus dados, novas versões",
  ptPT="Exportar ou importar os seus dados, novas versões")
s("backup_title", "Backup", "Copia de seguridad", "Sauvegarde", "Sicherung", "Backup", "Backup", ptPT="Cópia de segurança")
s("backup_hint",
  "Saves a file with your ratings, manual time, favourites, removed games, preferred copies, chosen covers, edited data and settings. Steam/Epic sessions, keys and folders are not included: after importing, link your accounts and choose your folders again.",
  "Guarda un archivo con tus calificaciones, tiempo a mano, favoritos, juegos quitados, copias preferentes, carátulas elegidas, datos editados y ajustes. No incluye las sesiones de Steam/Epic, las claves ni las carpetas: tras importar, vuelve a vincular tus cuentas y a elegir tus carpetas.",
  "Enregistre un fichier avec vos notes, temps manuel, favoris, jeux retirés, copies préférées, jaquettes choisies, données modifiées et réglages. Les sessions Steam/Epic, clés et dossiers ne sont pas inclus : après l’import, reliez vos comptes et choisissez vos dossiers.",
  "Speichert eine Datei mit Bewertungen, manueller Zeit, Favoriten, entfernten Spielen, bevorzugten Kopien, gewählten Covern, bearbeiteten Daten und Einstellungen. Steam/Epic-Sitzungen, Schlüssel und Ordner sind nicht enthalten: Nach dem Import Konten neu verknüpfen und Ordner wählen.",
  "Salva un file con valutazioni, tempo manuale, preferiti, giochi tolti, copie preferite, copertine scelte, dati modificati e impostazioni. Sessioni Steam/Epic, chiavi e cartelle non sono incluse: dopo l’importazione ricollega gli account e scegli le cartelle.",
  "Salva um arquivo com suas notas, tempo manual, favoritos, jogos tirados, cópias preferidas, capas escolhidas, dados editados e ajustes. Não inclui as sessões do Steam/Epic, chaves nem pastas: depois de importar, vincule suas contas e escolha suas pastas de novo.",
  ptPT="Guarda um ficheiro com as suas notas, tempo manual, favoritos, jogos retirados, cópias preferidas, capas escolhidas, dados editados e definições. Não inclui as sessões do Steam/Epic, chaves nem pastas: depois de importar, volte a ligar as contas e a escolher as pastas.")
s("backup_export", "Export my data", "Exportar mis datos", "Exporter mes données", "Meine Daten exportieren", "Esporta i miei dati",
  "Exportar meus dados", ptPT="Exportar os meus dados")
s("backup_import", "Import a backup", "Importar una copia", "Importer une sauvegarde", "Sicherung importieren", "Importa un backup",
  "Importar um backup", ptPT="Importar uma cópia")
s("backup_saved", "Backup saved (%1$d games).", "Copia guardada (%1$d juegos).", "Sauvegarde enregistrée (%1$d jeux).",
  "Sicherung gespeichert (%1$d Spiele).", "Backup salvato (%1$d giochi).", "Backup salvo (%1$d jogos).", ptPT="Cópia guardada (%1$d jogos).")
s("backup_restored", "Backup imported (%1$d games). Link Steam/Epic and choose your folders if needed.",
  "Copia importada (%1$d juegos). Vincula Steam/Epic y elige tus carpetas si hace falta.",
  "Sauvegarde importée (%1$d jeux). Reliez Steam/Epic et choisissez vos dossiers si besoin.",
  "Sicherung importiert (%1$d Spiele). Verknüpfe Steam/Epic und wähle deine Ordner, falls nötig.",
  "Backup importato (%1$d giochi). Collega Steam/Epic e scegli le cartelle se serve.",
  "Backup importado (%1$d jogos). Vincule Steam/Epic e escolha suas pastas se precisar.",
  ptPT="Cópia importada (%1$d jogos). Ligue o Steam/Epic e escolha as pastas se for preciso.")
s("backup_failed", "Couldn't complete the backup: %1$s", "No se pudo completar la copia: %1$s", "Échec de la sauvegarde : %1$s",
  "Sicherung fehlgeschlagen: %1$s", "Backup non riuscito: %1$s", "Não foi possível concluir o backup: %1$s",
  ptPT="Não foi possível concluir a cópia: %1$s")
s("updates_title", "Version", "Versión", "Version", "Version", "Versione", "Versão")
s("updates_hint", "Repisa looks at the project's releases on GitHub and, if there is a newer one, shows its patch notes. “Update now” installs it over this one; “Later” shows the notice again next time you open Repisa; “Skip this version” doesn't show it again for that version (the next one will). “Check now” always shows it.",
  "Repisa mira las releases del proyecto en GitHub y, si hay una más nueva, te muestra sus notas del parche. «Actualizar ahora» la instala encima de esta; «Más tarde» vuelve a enseñar el aviso la próxima vez que abras Repisa; «Omitir esta versión» no lo vuelve a enseñar para esa versión (la siguiente sí avisa). «Buscar ahora» lo enseña siempre.",
  "Repisa consulte les versions du projet sur GitHub et, s’il y en a une plus récente, affiche ses notes. « Mettre à jour » l’installe par-dessus ; « Plus tard » réaffiche l’avis à la prochaine ouverture de Repisa ; « Ignorer cette version » ne le réaffiche plus pour cette version (la suivante, si). « Vérifier maintenant » l’affiche toujours.",
  "Repisa prüft die Releases des Projekts auf GitHub und zeigt bei einer neueren die Patchnotes. „Jetzt aktualisieren“ installiert sie darüber; „Später“ zeigt den Hinweis beim nächsten Öffnen von Repisa erneut; „Diese Version überspringen“ zeigt ihn für diese Version nicht mehr (für die nächste schon). „Jetzt prüfen“ zeigt ihn immer.",
  "Repisa controlla le release del progetto su GitHub e, se ce n’è una più nuova, mostra le note. «Aggiorna ora» la installa sopra questa; «Più tardi» rimostra l’avviso la prossima volta che apri Repisa; «Salta questa versione» non lo rimostra per quella versione (per la successiva sì). «Controlla ora» lo mostra sempre.",
  "O Repisa verifica as releases do projeto no GitHub e, se houver uma mais nova, mostra as notas. «Atualizar agora» instala por cima desta; «Mais tarde» mostra o aviso de novo na próxima vez que abrir o Repisa; «Pular esta versão» não o mostra mais para essa versão (a seguinte avisa). «Verificar agora» mostra sempre.",
  ptPT="O Repisa verifica as releases do projeto no GitHub e, se houver uma mais recente, mostra as notas. «Atualizar agora» instala por cima desta; «Mais tarde» mostra o aviso de novo da próxima vez que abrir o Repisa; «Ignorar esta versão» não o volta a mostrar para essa versão (a seguinte avisa). «Verificar agora» mostra sempre.")
s("updates_check_now", "Check now", "Buscar ahora", "Vérifier maintenant", "Jetzt prüfen", "Controlla ora", "Verificar agora")
s("update_none", "You have the latest version (%1$s).", "Tienes la última versión (%1$s).", "Vous avez la dernière version (%1$s).",
  "Du hast die neueste Version (%1$s).", "Hai l’ultima versione (%1$s).", "Você tem a versão mais recente (%1$s).",
  ptPT="Tem a versão mais recente (%1$s).")
s("update_private", "GitHub doesn't show the new versions: the Repisa project is private. Make it public (GitHub → Settings → Change visibility) so the app can update itself.",
  "GitHub no deja ver las versiones nuevas: el proyecto Repisa es privado. Hazlo público (GitHub → Settings → Change visibility) para que la app se actualice sola.",
  "GitHub ne montre pas les nouvelles versions : le projet Repisa est privé. Rendez-le public pour que l'app se mette à jour.",
  "GitHub zeigt die neuen Versionen nicht: das Projekt Repisa ist privat. Mach es öffentlich, damit sich die App aktualisiert.",
  "GitHub non mostra le nuove versioni: il progetto Repisa è privato. Rendilo pubblico perché l'app si aggiorni.",
  "O GitHub não mostra as versões novas: o projeto Repisa é privado. Torne-o público para o app se atualizar.")
s("update_check_failed", "Couldn't check for new versions (no connection, or the project isn't public).",
  "No se pudo buscar versiones nuevas (sin conexión o el proyecto no es público).",
  "Impossible de vérifier (pas de connexion, ou le projet n’est pas public).",
  "Prüfung nicht möglich (keine Verbindung oder das Projekt ist nicht öffentlich).",
  "Impossibile controllare (nessuna connessione o il progetto non è pubblico).",
  "Não foi possível verificar (sem conexão ou o projeto não é público).")
s("update_title", "Repisa %1$s is available", "Repisa %1$s está disponible", "Repisa %1$s est disponible", "Repisa %1$s ist verfügbar",
  "Repisa %1$s è disponibile", "Repisa %1$s está disponível")
s("update_required", "This update fixes something important: it has to be installed to keep using Repisa (your library and settings stay as they are).",
  "Esta actualización arregla algo importante: hay que instalarla para seguir usando Repisa (tu biblioteca y tus ajustes se quedan como están).",
  "Cette mise à jour corrige un problème important : il faut l'installer pour continuer à utiliser Repisa (votre bibliothèque et vos réglages restent tels quels).",
  "Dieses Update behebt etwas Wichtiges: Es muss installiert werden, um Repisa weiter zu nutzen (Bibliothek und Einstellungen bleiben, wie sie sind).",
  "Questo aggiornamento corregge un problema importante: va installato per continuare a usare Repisa (libreria e impostazioni restano come sono).",
  "Esta atualização corrige algo importante: é preciso instalá-la para continuar usando o Repisa (sua biblioteca e suas configurações ficam como estão).",
  ptPT="Esta atualização corrige algo importante: é preciso instalá-la para continuar a usar o Repisa (a sua biblioteca e as suas definições ficam como estão).")
s("update_current", "You have %1$s.", "Tienes la %1$s.", "Vous avez la %1$s.", "Du hast %1$s.", "Hai la %1$s.", "Você tem a %1$s.", ptPT="Tem a %1$s.")
s("update_later", "Later", "Más tarde", "Plus tard", "Später", "Più tardi", "Mais tarde")
s("update_skip", "Skip this version", "Omitir esta versión", "Ignorer cette version", "Diese Version überspringen", "Salta questa versione",
  "Pular esta versão", ptPT="Ignorar esta versão")
s("update_skipped_msg", "You won't be told about %1$s again. You can still install it from Settings → Check now.",
  "No volverás a ver el aviso de la %1$s. Puedes instalarla cuando quieras desde Ajustes → Buscar ahora.",
  "Vous ne verrez plus l'avis de la %1$s. Vous pouvez toujours l'installer depuis Paramètres → Vérifier maintenant.",
  "Du wirst nicht mehr auf %1$s hingewiesen. Installieren kannst du sie weiterhin unter Einstellungen → Jetzt prüfen.",
  "Non vedrai più l'avviso della %1$s. Puoi comunque installarla da Impostazioni → Controlla ora.",
  "Você não verá mais o aviso da %1$s. Pode instalá-la quando quiser em Configurações → Verificar agora.",
  ptPT="Não voltará a ver o aviso da %1$s. Pode instalá-la quando quiser em Definições → Verificar agora.")
s("update_skipped_setting", "You skipped version %1$s.", "Omitiste la versión %1$s.", "Vous avez ignoré la version %1$s.",
  "Du hast Version %1$s übersprungen.", "Hai saltato la versione %1$s.", "Você pulou a versão %1$s.", ptPT="Ignorou a versão %1$s.")
s("update_unskip", "Remind me again", "Volver a avisarme", "Me le rappeler", "Wieder erinnern", "Avvisami di nuovo", "Avisar de novo")
s("update_no_notes", "No patch notes.", "Sin notas del parche.", "Pas de notes.", "Keine Patchnotes.", "Nessuna nota.", "Sem notas.")
s("update_now", "Update now", "Actualizar ahora", "Mettre à jour", "Jetzt aktualisieren", "Aggiorna ora", "Atualizar agora")
s("update_downloading", "Downloading… %1$d%%", "Descargando… %1$d%%", "Téléchargement… %1$d%%", "Wird heruntergeladen… %1$d%%",
  "Download… %1$d%%", "Baixando… %1$d%%", ptPT="A transferir… %1$d%%")
s("update_allow_install", "Allow Repisa to install apps (Android opens the setting) and come back: the update continues by itself.",
  "Permite que Repisa instale apps (Android abre el ajuste) y vuelve: la actualización sigue sola.",
  "Autorisez Repisa à installer des apps (Android ouvre le réglage) puis revenez : la mise à jour continue seule.",
  "Erlaube Repisa, Apps zu installieren (Android öffnet die Einstellung), und kehre zurück: das Update läuft weiter.",
  "Consenti a Repisa di installare app (Android apre l’impostazione) e torna: l’aggiornamento continua da solo.",
  "Permita que o Repisa instale apps (o Android abre o ajuste) e volte: a atualização continua sozinha.")
s("update_failed", "Couldn't download the update: %1$s", "No se pudo descargar la actualización: %1$s",
  "Échec du téléchargement : %1$s", "Download fehlgeschlagen: %1$s", "Download non riuscito: %1$s",
  "Não foi possível baixar a atualização: %1$s", ptPT="Não foi possível transferir a atualização: %1$s")
s("license_hint", "Repisa is free software under the GNU GPL v3 licence: you can use, study, share and modify it; modified versions must also be shared under the same licence.",
  "Repisa es software libre con licencia GNU GPL v3: puedes usarla, estudiarla, compartirla y modificarla; las versiones modificadas también deben compartirse con la misma licencia.",
  "Repisa est un logiciel libre sous licence GNU GPL v3 : vous pouvez l’utiliser, l’étudier, le partager et le modifier ; les versions modifiées doivent rester sous la même licence.",
  "Repisa ist freie Software unter der GNU GPL v3: Du darfst sie nutzen, untersuchen, teilen und ändern; geänderte Versionen müssen unter derselben Lizenz geteilt werden.",
  "Repisa è software libero con licenza GNU GPL v3: puoi usarlo, studiarlo, condividerlo e modificarlo; le versioni modificate vanno condivise con la stessa licenza.",
  "O Repisa é software livre sob a licença GNU GPL v3: você pode usar, estudar, compartilhar e modificar; versões modificadas também devem ser compartilhadas com a mesma licença.",
  ptPT="O Repisa é software livre com a licença GNU GPL v3: pode usá-lo, estudá-lo, partilhá-lo e modificá-lo; as versões modificadas também têm de ser partilhadas com a mesma licença.")
s("companion_session", "this session", "esta sesión", "cette session", "diese Sitzung", "questa sessione", "esta sessão")
s("companion_close", "Close panel", "Cerrar panel", "Fermer le panneau", "Panel schließen", "Chiudi pannello", "Fechar painel")
s("notes", "Notes", "Notas", "Notes", "Notizen", "Note", "Notas")
s("notes_empty", "No notes yet. Write where you left off, tips, anything.", "Sin notas. Apunta dónde lo dejaste, pistas, lo que quieras.",
  "Pas encore de notes. Notez où vous en êtes, des astuces…", "Noch keine Notizen. Notiere, wo du aufgehört hast, Tipps…",
  "Nessuna nota. Scrivi dove eri rimasto, consigli, quello che vuoi.", "Sem notas. Anote onde parou, dicas, o que quiser.")
s("notes_hint", "Where you left off, what to do next, tips…", "Dónde lo dejaste, qué hacer después, pistas…",
  "Où vous en êtes, la suite, des astuces…", "Wo du aufgehört hast, was als Nächstes kommt, Tipps…",
  "Dove eri rimasto, cosa fare dopo, consigli…", "Onde parou, o que fazer depois, dicas…")
s("companion_setting", "Game panel on the bottom screen while playing", "Panel del juego en la pantalla de abajo al jugar",
  "Panneau du jeu sur l’écran du bas pendant la partie", "Spiel-Panel auf dem unteren Bildschirm beim Spielen",
  "Pannello del gioco sullo schermo inferiore mentre giochi", "Painel do jogo na tela de baixo ao jogar",
  ptPT="Painel do jogo no ecrã de baixo ao jogar")
s("companion_setting_hint",
  "When you press Play, the game opens on the top screen and the bottom one keeps Repisa with the session timer, clock, battery, temperature, status, favourite and achievements, plus buttons to float the panel and to close the game. Not for DS and 3DS (they use both screens).",
  "Al pulsar Jugar, el juego se abre arriba y abajo se queda Repisa con el tiempo de la sesión, la hora, la batería, la temperatura, el estado, favorito y logros, y botones para hacerlo flotante y para cerrar el juego. No en DS ni 3DS (usan las dos pantallas).",
  "Avec Jouer, le jeu s’ouvre en haut et l’écran du bas garde Repisa avec le chrono, l’heure, la batterie, la température, le statut, favori et succès, et des boutons pour le rendre flottant et fermer le jeu. Pas pour DS et 3DS (deux écrans).",
  "Bei Spielen öffnet sich das Spiel oben, unten bleibt Repisa mit Sitzungszeit, Uhr, Akku, Temperatur, Status, Favorit und Erfolgen sowie Tasten zum Schweben und zum Beenden des Spiels. Nicht bei DS und 3DS (beide Bildschirme).",
  "Con Gioca il gioco si apre sopra e sotto resta Repisa con tempo della sessione, ora, batteria, temperatura, stato, preferito e obiettivi, e pulsanti per renderlo fluttuante e chiudere il gioco. Non per DS e 3DS (usano entrambi gli schermi).",
  "Ao tocar em Jogar, o jogo abre em cima e embaixo fica o Repisa com o tempo da sessão, a hora, a bateria, a temperatura, o estado, favorito e conquistas, e botões para deixá-lo flutuante e fechar o jogo. Não no DS nem no 3DS (usam as duas telas).",
  ptPT="Ao tocar em Jogar, o jogo abre em cima e em baixo fica o Repisa com o tempo da sessão, a hora, a bateria, a temperatura, o estado, favorito e conquistas, e botões para o pôr a flutuar e fechar o jogo. Não no DS nem no 3DS (usam os dois ecrãs).",
  enGB="When you press Play, the game opens on the top screen and the bottom one keeps Repisa with the session timer, clock, battery, temperature, status, favourite and achievements, plus buttons to float the panel and to close the game. Not for DS and 3DS (they use both screens).")
s("status_backlog", "Backlog", "Pendiente", "À faire", "Ausstehend", "Da giocare", "Pendente")
s("status_playing", "Playing", "Jugando", "En cours", "Spiele gerade", "In corso", "Jogando", ptPT="A jogar")
s("status_finished", "Finished", "Terminado", "Terminé", "Beendet", "Finito", "Zerado", ptPT="Terminado")
s("status_completed", "100%", "100 %", "100 %", "100 %", "100%", "100%")
s("status_abandoned", "Dropped", "Abandonado", "Abandonné", "Abgebrochen", "Abbandonato", "Abandonado")
s("group_status", "Status", "Estado", "Statut", "Status", "Stato", "Status", ptPT="Estado")
s("shelf_no_status", "No status", "Sin estado", "Sans statut", "Ohne Status", "Senza stato", "Sem status", ptPT="Sem estado")
s("shelf_continue", "Continue playing", "Seguir jugando", "Continuer", "Weiterspielen", "Continua a giocare", "Continuar jogando",
  ptPT="Continuar a jogar")
s("shelf_continue_sub", "Played recently", "Jugados hace poco", "Joués récemment", "Kürzlich gespielt", "Giocati di recente",
  "Jogados recentemente")
s("remaining_main", "About %1$s h left to finish it (HowLongToBeat, story)", "Te faltan unas %1$s h para terminarlo (HowLongToBeat, historia)",
  "Il reste environ %1$s h pour le finir (HowLongToBeat, histoire)", "Noch etwa %1$s Std. bis zum Ende (HowLongToBeat, Story)",
  "Mancano circa %1$s h per finirlo (HowLongToBeat, storia)", "Faltam cerca de %1$s h para terminar (HowLongToBeat, história)")
s("remaining_complete", "About %1$s h left for 100%% (HowLongToBeat)", "Te faltan unas %1$s h para el 100 %% (HowLongToBeat)",
  "Il reste environ %1$s h pour le 100 %% (HowLongToBeat)", "Noch etwa %1$s Std. bis 100 %% (HowLongToBeat)",
  "Mancano circa %1$s h per il 100%% (HowLongToBeat)", "Faltam cerca de %1$s h para os 100%% (HowLongToBeat)")
s("setting_continue_shelf", "“Continue playing” shelf at the top", "Repisa «Seguir jugando» arriba", "Étagère « Continuer » en haut",
  "Regal „Weiterspielen“ oben", "Scaffale «Continua a giocare» in alto", "Estante \"Continuar jogando\" no topo",
  ptPT="Estante \"Continuar a jogar\" no topo")
s("setting_status_boxes", "Status ribbon on the boxes", "Cinta de estado en las cajas", "Ruban de statut sur les boîtes",
  "Statusband auf den Hüllen", "Nastro di stato sulle scatole", "Fita de status nas caixas", ptPT="Fita de estado nas caixas")
s("random_title", "What should I play?", "¿A qué juego?", "À quoi je joue ?", "Was soll ich spielen?", "A cosa gioco?", "O que eu jogo?",
  ptPT="O que vou jogar?")
s("random_count", "%1$d possible games", "%1$d juegos posibles", "%1$d jeux possibles", "%1$d mögliche Spiele", "%1$d giochi possibili",
  "%1$d jogos possíveis")
s("random_only_backlog", "Only backlog", "Solo pendientes", "Seulement à faire", "Nur ausstehende", "Solo da giocare", "Só pendentes")
s("random_max_hours", "≤ %1$d h", "≤ %1$d h", "≤ %1$d h", "≤ %1$d Std.", "≤ %1$d h", "≤ %1$d h")
s("random_by_taste", "My taste", "Según mis gustos", "Selon mes goûts", "Nach meinem Geschmack", "Secondo i miei gusti", "Pelo meu gosto",
  ptPT="Segundo os meus gostos")
s("random_none", "No game matches these filters.", "Ningún juego cumple estos filtros.", "Aucun jeu ne correspond.",
  "Kein Spiel passt zu diesen Filtern.", "Nessun gioco corrisponde ai filtri.", "Nenhum jogo corresponde aos filtros.")
s("random_hint", "Press the dice and let fate decide.", "Pulsa el dado y que decida la suerte.", "Lancez le dé et laissez faire le hasard.",
  "Würfle und lass das Glück entscheiden.", "Tira il dado e lascia decidere la sorte.", "Toque no dado e deixe a sorte decidir.",
  ptPT="Toque no dado e deixe a sorte decidir.")
s("random_roll", "Roll", "Tirar", "Lancer", "Würfeln", "Tira", "Rolar", ptPT="Lançar")
s("random_again", "Again", "Otra vez", "Encore", "Nochmal", "Ancora", "De novo")
s("random_open", "See details", "Ver ficha", "Voir la fiche", "Details", "Scheda", "Ver ficha")
s("random_hltb", "~%1$s h to finish", "~%1$s h para terminarlo", "~%1$s h pour le finir", "~%1$s Std. bis zum Ende", "~%1$s h per finirlo",
  "~%1$s h para terminar")
s("stats_title", "Statistics", "Estadísticas", "Statistiques", "Statistiken", "Statistiche", "Estatísticas")
s("stats_in_library", "in your library", "en tu biblioteca", "dans votre bibliothèque", "in deiner Bibliothek", "nella tua libreria",
  "na sua biblioteca")
s("stats_played", "played in total", "jugadas en total", "jouées au total", "insgesamt gespielt", "giocate in totale", "jogadas no total")
s("stats_done", "finished or 100%", "terminados o al 100 %", "terminés ou à 100 %", "beendet oder 100 %", "finiti o al 100%",
  "zerados ou 100%", ptPT="terminados ou a 100%")
s("stats_backlog_left", "in backlog (~%1$s h)", "pendientes (~%1$s h)", "à faire (~%1$s h)", "ausstehend (~%1$s Std.)", "da giocare (~%1$s h)",
  "pendentes (~%1$s h)")
s("stats_avg_rating", "average of %1$d rated", "nota media de %1$d calificados", "note moyenne de %1$d jeux", "Schnitt aus %1$d bewerteten",
  "media di %1$d valutati", "média de %1$d avaliados")
s("stats_by_status", "By status", "Por estado", "Par statut", "Nach Status", "Per stato", "Por status", ptPT="Por estado")
s("stats_no_status", "%1$d without status", "%1$d sin estado", "%1$d sans statut", "%1$d ohne Status", "%1$d senza stato",
  "%1$d sem status", ptPT="%1$d sem estado")
s("stats_hours_system", "Hours by system", "Horas por sistema", "Heures par système", "Stunden pro System", "Ore per sistema", "Horas por sistema")
s("stats_hours_genre", "Hours by genre", "Horas por género", "Heures par genre", "Stunden pro Genre", "Ore per genere", "Horas por gênero",
  ptPT="Horas por género")
s("stats_by_decade", "Games by release decade", "Juegos por década de salida", "Jeux par décennie", "Spiele nach Jahrzehnt",
  "Giochi per decennio", "Jogos por década de lançamento")
s("stats_most_played", "Most played", "Los más jugados", "Les plus joués", "Am meisten gespielt", "I più giocati", "Os mais jogados")
s("stats_other", "Others", "Otros", "Autres", "Andere", "Altri", "Outros")
s("cover_from_gallery", "From gallery", "Desde la galería", "Depuis la galerie", "Aus der Galerie", "Dalla galleria", "Da galeria")
s("crop_title", "Frame the cover (%1$s box)", "Encuadra la carátula (caja de %1$s)", "Cadrez la jaquette (boîte %1$s)",
  "Cover zuschneiden (%1$s-Hülle)", "Inquadra la copertina (scatola %1$s)", "Enquadre a capa (caixa de %1$s)")
s("crop_hint", "Drag to move and pinch (or − / +) to zoom. The frame has the real proportions of the box.",
  "Arrastra para mover y pellizca (o − / +) para ampliar. El marco tiene la proporción real de la caja.",
  "Glissez pour déplacer et pincez (ou − / +) pour zoomer. Le cadre a les proportions réelles de la boîte.",
  "Ziehen zum Verschieben, zwei Finger (oder − / +) zum Zoomen. Der Rahmen hat das echte Hüllenformat.",
  "Trascina per spostare e pizzica (o − / +) per ingrandire. La cornice ha le proporzioni reali della scatola.",
  "Arraste para mover e pince (ou − / +) para ampliar. O quadro tem a proporção real da caixa.")
s("crop_reset", "Reset", "Restablecer", "Réinitialiser", "Zurücksetzen", "Ripristina", "Redefinir")
s("achievements", "Achievements", "Logros", "Succès", "Erfolge", "Obiettivi", "Conquistas")
s("ach_source_steam", "Steam (your progress)", "Steam (tu progreso)", "Steam (votre progression)", "Steam (dein Fortschritt)",
  "Steam (i tuoi progressi)", "Steam (seu progresso)", ptPT="Steam (o seu progresso)")
s("ach_source_steam_list", "Steam list (mark them yourself)", "Lista de Steam (márcalos tú)", "Liste Steam (à cocher vous-même)",
  "Steam-Liste (selbst abhaken)", "Elenco Steam (segnali tu)", "Lista do Steam (marque você)", ptPT="Lista do Steam (marque-as)")
s("ach_source_ra", "RetroAchievements", "RetroAchievements", "RetroAchievements", "RetroAchievements", "RetroAchievements", "RetroAchievements")
s("ach_progress", "%1$d of %2$d (%3$d%%)", "%1$d de %2$d (%3$d %%)", "%1$d sur %2$d (%3$d %%)", "%1$d von %2$d (%3$d %%)",
  "%1$d di %2$d (%3$d%%)", "%1$d de %2$d (%3$d%%)")
s("ach_unlocked", "Unlocked (%1$d)", "Conseguidos (%1$d)", "Débloqués (%1$d)", "Freigeschaltet (%1$d)", "Sbloccati (%1$d)",
  "Desbloqueadas (%1$d)")
s("ach_locked", "To get (%1$d) · %% of players who have it", "Por conseguir (%1$d) · %% de jugadores que lo tienen",
  "À obtenir (%1$d) · %% de joueurs qui l’ont", "Noch offen (%1$d) · %% der Spieler mit diesem Erfolg",
  "Da ottenere (%1$d) · %% di giocatori che lo hanno", "A conseguir (%1$d) · %% de jogadores que têm")
s("open_web", "Open web", "Abrir web", "Ouvrir le site", "Webseite öffnen", "Apri sito", "Abrir site")
s("ach_repisa", "Repisa achievements (for every game)", "Logros de Repisa (para todos los juegos)", "Succès Repisa (pour tous les jeux)",
  "Repisa-Erfolge (für alle Spiele)", "Obiettivi Repisa (per tutti i giochi)", "Conquistas do Repisa (para todos os jogos)")
s("ach_hidden", "Hidden achievement", "Logro oculto", "Succès caché", "Versteckter Erfolg", "Obiettivo nascosto", "Conquista oculta")
s("ach_manual", "marked by you", "marcado a mano", "coché par vous", "selbst abgehakt", "segnato da te", "marcada por você",
  ptPT="marcada por si")
s("ach_loading", "Looking for achievements…", "Buscando logros…", "Recherche des succès…", "Suche Erfolge…", "Cerco gli obiettivi…",
  "Procurando conquistas…", ptPT="A procurar conquistas…")
s("ach_retry", "Reload", "Recargar", "Recharger", "Neu laden", "Ricarica", "Recarregar")
s("ach_error", "Couldn't reach the achievements service (it may be busy). Tap “Reload” in a moment.",
  "No se pudieron consultar los logros (el servicio puede estar saturado). Pulsa «Recargar» en un momento.",
  "Impossible de consulter les succès (service peut-être saturé). Touchez « Recharger » dans un instant.",
  "Erfolge konnten nicht abgerufen werden (Dienst evtl. überlastet). Gleich „Neu laden“ antippen.",
  "Impossibile leggere gli obiettivi (servizio forse sovraccarico). Tocca «Ricarica» tra poco.",
  "Não foi possível consultar as conquistas (serviço talvez ocupado). Toque em \"Recarregar\" daqui a pouco.")
s("ach_none", "No achievements found for this game.", "No se encontraron logros para este juego.", "Aucun succès trouvé pour ce jeu.",
  "Keine Erfolge für dieses Spiel gefunden.", "Nessun obiettivo trovato per questo gioco.", "Nenhuma conquista encontrada para este jogo.")
s("ach_no_ra_system", "%1$s has no achievements on RetroAchievements. You have the Repisa achievements below.",
  "%1$s no tiene logros en RetroAchievements. Tienes los logros de Repisa aquí abajo.",
  "%1$s n’a pas de succès sur RetroAchievements. Vous avez les succès Repisa ci-dessous.",
  "%1$s hat keine Erfolge bei RetroAchievements. Unten findest du die Repisa-Erfolge.",
  "%1$s non ha obiettivi su RetroAchievements. Qui sotto hai gli obiettivi di Repisa.",
  "%1$s não tem conquistas no RetroAchievements. As conquistas do Repisa estão abaixo.")
s("ach_link_ra", "Link RetroAchievements in Settings to see this game's achievements.",
  "Vincula RetroAchievements en Ajustes para ver los logros de este juego.",
  "Reliez RetroAchievements dans Paramètres pour voir les succès de ce jeu.",
  "Verknüpfe RetroAchievements in den Einstellungen, um die Erfolge zu sehen.",
  "Collega RetroAchievements nelle Impostazioni per vedere gli obiettivi.",
  "Vincule o RetroAchievements em Ajustes para ver as conquistas deste jogo.", ptPT="Ligue o RetroAchievements nas Definições para ver as conquistas.")
s("ach_note_epic", "These are the achievements of the Steam version. Epic doesn't let Repisa see yours, so tick the ones you get: the date and time are saved.",
  "Son los logros de la versión de Steam. Epic no deja que Repisa vea los tuyos, así que marca los que consigas: se guarda la fecha y la hora.",
  "Ce sont les succès de la version Steam. Epic ne laisse pas Repisa voir les vôtres : cochez ceux que vous obtenez (date et heure enregistrées).",
  "Das sind die Erfolge der Steam-Version. Epic zeigt Repisa deine nicht, also hake die erreichten ab: Datum und Uhrzeit werden gespeichert.",
  "Sono gli obiettivi della versione Steam. Epic non permette a Repisa di vedere i tuoi: segna quelli che ottieni (data e ora salvate).",
  "São as conquistas da versão Steam. A Epic não deixa o Repisa ver as suas: marque as que conseguir (data e hora ficam salvas).")
s("ach_note_private", "Steam isn't showing your achievements (your game details are private). In Steam: Profile → Edit profile → Privacy settings → Game details: Public. Or add your Steam API key in Settings → Steam → Advanced. Meanwhile you can tick them yourself.",
  "Steam no deja ver tus logros (los detalles de juego de tu perfil son privados). En Steam: Perfil → Editar perfil → Configuración de privacidad → Detalles de juego: Público. O pon tu clave de API de Steam en Ajustes → Steam → Avanzado. Mientras, puedes marcarlos a mano.",
  "Steam ne montre pas vos succès (détails de jeu privés). Dans Steam : Profil → Modifier → Confidentialité → Détails des jeux : Public. Ou ajoutez votre clé API Steam. En attendant, cochez-les vous-même.",
  "Steam zeigt deine Erfolge nicht (Spieldetails privat). In Steam: Profil → Profil bearbeiten → Privatsphäre → Spieldetails: Öffentlich. Oder Steam-API-Schlüssel eintragen. Bis dahin selbst abhaken.",
  "Steam non mostra i tuoi obiettivi (dettagli di gioco privati). In Steam: Profilo → Modifica → Privacy → Dettagli di gioco: Pubblico. Oppure aggiungi la chiave API di Steam. Intanto puoi segnarli tu.",
  "O Steam não mostra suas conquistas (detalhes de jogo privados). No Steam: Perfil → Editar perfil → Privacidade → Detalhes de jogo: Público. Ou coloque sua chave de API do Steam. Enquanto isso, marque-as você.")
s("ra_hint", "Achievements for emulated games (GB, GBA, DS, N64, SNES, PS1, PS2, PSP, GameCube…). Your Web API key is at retroachievements.org → Settings → Keys.",
  "Logros de juegos emulados (GB, GBA, DS, N64, SNES, PS1, PS2, PSP, GameCube…). Tu clave «Web API Key» está en retroachievements.org → Settings → Keys.",
  "Succès des jeux émulés (GB, GBA, DS, N64, SNES, PS1, PS2, PSP, GameCube…). Votre « Web API Key » est sur retroachievements.org → Settings → Keys.",
  "Erfolge für emulierte Spiele (GB, GBA, DS, N64, SNES, PS1, PS2, PSP, GameCube…). Deinen Web-API-Schlüssel findest du auf retroachievements.org → Settings → Keys.",
  "Obiettivi dei giochi emulati (GB, GBA, DS, N64, SNES, PS1, PS2, PSP, GameCube…). La «Web API Key» è su retroachievements.org → Settings → Keys.",
  "Conquistas de jogos emulados (GB, GBA, DS, N64, SNES, PS1, PS2, PSP, GameCube…). Sua \"Web API Key\" está em retroachievements.org → Settings → Keys.")
s("ra_user", "RetroAchievements user", "Usuario de RetroAchievements", "Utilisateur RetroAchievements", "RetroAchievements-Benutzer",
  "Utente RetroAchievements", "Usuário do RetroAchievements", ptPT="Utilizador do RetroAchievements")
s("ra_key", "Web API Key", "Web API Key", "Web API Key", "Web-API-Schlüssel", "Web API Key", "Web API Key")
s("ra_ok", "RetroAchievements linked. Looking for your achievements…", "RetroAchievements vinculado. Buscando tus logros…",
  "RetroAchievements relié. Recherche de vos succès…", "RetroAchievements verknüpft. Suche deine Erfolge…",
  "RetroAchievements collegato. Cerco i tuoi obiettivi…", "RetroAchievements vinculado. Procurando suas conquistas…",
  ptPT="RetroAchievements ligado. A procurar as suas conquistas…")
s("ra_failed", "RetroAchievements didn't accept that user and key.", "RetroAchievements no aceptó ese usuario y clave.",
  "RetroAchievements n’a pas accepté cet utilisateur et cette clé.", "RetroAchievements hat Benutzer und Schlüssel nicht akzeptiert.",
  "RetroAchievements non ha accettato utente e chiave.", "O RetroAchievements não aceitou esse usuário e chave.")
s("sort_achievements", "Achievements %", "% de logros", "% de succès", "Erfolge in %", "% obiettivi", "% de conquistas")
s("rach_first", "First session", "Primera partida", "Première partie", "Erste Partie", "Prima partita", "Primeira partida")
s("rach_first_d", "Play it for the first time.", "Juégalo por primera vez.", "Jouez-y pour la première fois.", "Spiele es zum ersten Mal.",
  "Giocalo per la prima volta.", "Jogue pela primeira vez.")
s("rach_finished", "To the end", "Hasta el final", "Jusqu’au bout", "Bis zum Ende", "Fino alla fine", "Até o fim", ptPT="Até ao fim")
s("rach_finished_d", "Mark it as finished.", "Márcalo como terminado.", "Marquez-le comme terminé.", "Markiere es als beendet.",
  "Segnalo come finito.", "Marque como zerado.", ptPT="Marque-o como terminado.")
s("rach_completed", "Completionist", "Completista", "Complétionniste", "Komplettist", "Completista", "Completista")
s("rach_completed_d", "Mark it as 100%.", "Márcalo al 100 %.", "Marquez-le à 100 %.", "Markiere es mit 100 %.", "Segnalo al 100%.",
  "Marque como 100%.")
s("rach_rated", "Critic", "Crítico", "Critique", "Kritiker", "Critico", "Crítico")
s("rach_rated_d", "Rate it.", "Califícalo.", "Notez-le.", "Bewerte es.", "Valutalo.", "Avalie-o.")
s("rach_notes", "Logbook", "Cuaderno de bitácora", "Carnet de bord", "Logbuch", "Diario di bordo", "Diário de bordo")
s("rach_notes_d", "Write notes about it.", "Escribe notas sobre él.", "Écrivez des notes.", "Schreib Notizen dazu.", "Scrivi delle note.",
  "Escreva notas sobre ele.")
s("rach_favorite", "One of mine", "Uno de los míos", "Un des miens", "Einer von meinen", "Uno dei miei", "Um dos meus")
s("rach_favorite_d", "Mark it as favourite.", "Márcalo como favorito.", "Marquez-le en favori.", "Markiere es als Favorit.",
  "Segnalo come preferito.", "Marque como favorito.")
s("onb_welcome_title", "Welcome to Repisa", "Te damos la bienvenida a Repisa", "Bienvenue dans Repisa", "Willkommen bei Repisa",
  "Benvenuto in Repisa", "Boas-vindas ao Repisa")
s("onb_welcome_body", "Repisa puts all your games — Steam, Epic Games and emulators — on wooden shelves as real boxes, with their cover, playtime, scores, achievements and your own ratings. Let's set it up in a minute.",
  "Repisa pone todos tus juegos (Steam, Epic Games y emuladores) en repisas de madera como cajas de verdad, con su carátula, tiempo jugado, notas, logros y tus calificaciones. Vamos a dejarla lista en un minuto.",
  "Repisa range tous vos jeux (Steam, Epic Games et émulateurs) sur des étagères en bois, comme de vraies boîtes, avec jaquette, temps de jeu, notes, succès et vos avis. Configurons-la en une minute.",
  "Repisa stellt all deine Spiele (Steam, Epic Games und Emulatoren) als echte Hüllen in Holzregale, mit Cover, Spielzeit, Wertungen, Erfolgen und deinen Bewertungen. Richten wir sie in einer Minute ein.",
  "Repisa mette tutti i tuoi giochi (Steam, Epic Games ed emulatori) su scaffali di legno come vere scatole, con copertina, tempo di gioco, voti, obiettivi e le tue valutazioni. Configuriamola in un minuto.",
  "O Repisa coloca todos os seus jogos (Steam, Epic Games e emuladores) em estantes de madeira como caixas de verdade, com capa, tempo jogado, notas, conquistas e suas avaliações. Vamos configurar em um minuto.")
s("onb_backup_body", "Do you have a Repisa backup (for example, from another console or an older version)? Import it now and everything comes back.",
  "¿Tienes una copia de seguridad de Repisa (por ejemplo, de otra consola o de una versión anterior)? Impórtala ahora y vuelve todo.",
  "Vous avez une sauvegarde Repisa (autre console, ancienne version) ? Importez-la maintenant et tout revient.",
  "Hast du eine Repisa-Sicherung (z. B. von einer anderen Konsole oder Version)? Importiere sie jetzt und alles ist wieder da.",
  "Hai un backup di Repisa (da un’altra console o una versione precedente)? Importalo ora e torna tutto.",
  "Tem um backup do Repisa (de outro console ou de uma versão anterior)? Importe agora e tudo volta.")
s("onb_start", "Let's start", "Empezar", "Commencer", "Los geht’s", "Iniziamo", "Começar")
s("onb_import", "I have a backup: import it", "Tengo una copia: importarla", "J’ai une sauvegarde : l’importer",
  "Ich habe eine Sicherung: importieren", "Ho un backup: importalo", "Tenho um backup: importar", ptPT="Tenho uma cópia: importar")
s("onb_pc_title", "Your PC games", "Tus juegos de PC", "Vos jeux PC", "Deine PC-Spiele", "I tuoi giochi PC", "Seus jogos de PC",
  ptPT="Os seus jogos de PC")
s("onb_pc_body", "Link Steam (also your Family group) and Epic Games by signing in on their official pages. Repisa only reads your games and hours. They are at the top of Settings; when you come back, the guide continues.",
  "Vincula Steam (también tu grupo familiar) y Epic Games iniciando sesión en sus páginas oficiales. Repisa solo lee tus juegos y horas. Están arriba del todo en Ajustes; al volver, la guía sigue.",
  "Reliez Steam (et votre groupe familial) et Epic Games en vous connectant sur leurs pages officielles. Repisa lit seulement vos jeux et heures. C’est en haut des Paramètres ; au retour, le guide continue.",
  "Verknüpfe Steam (auch deine Familiengruppe) und Epic Games über ihre offiziellen Anmeldeseiten. Repisa liest nur Spiele und Stunden. Ganz oben in den Einstellungen; danach geht die Anleitung weiter.",
  "Collega Steam (anche il gruppo famiglia) ed Epic Games accedendo alle loro pagine ufficiali. Repisa legge solo giochi e ore. Sono in cima alle Impostazioni; al ritorno la guida continua.",
  "Vincule o Steam (também o grupo familiar) e a Epic Games entrando nas páginas oficiais. O Repisa só lê seus jogos e horas. Ficam no topo de Ajustes; ao voltar, o guia continua.")
s("onb_pc_link", "Link Steam / Epic", "Vincular Steam / Epic", "Relier Steam / Epic", "Steam / Epic verknüpfen", "Collega Steam / Epic",
  "Vincular Steam / Epic", ptPT="Ligar Steam / Epic")
s("onb_skip_step", "Not now", "Ahora no", "Pas maintenant", "Jetzt nicht", "Non ora", "Agora não")
s("onb_next", "Next", "Siguiente", "Suivant", "Weiter", "Avanti", "Próximo", ptPT="Seguinte")
s("onb_emu_title", "Your emulators", "Tus emuladores", "Vos émulateurs", "Deine Emulatoren", "I tuoi emulatori", "Seus emuladores",
  ptPT="Os seus emuladores")
s("onb_emu_body", "Choose the folder where you keep your ROMs (just the main one: Repisa looks inside for switch/, gba/, ps2/…). Repisa will detect your installed emulators and open each game directly. Cocoon, ES-DE and RetroArch are in Settings → Emulators.",
  "Elige la carpeta donde tienes tus ROMs (basta la principal: Repisa busca dentro switch/, gba/, ps2/…). Repisa detectará tus emuladores instalados y abrirá cada juego directamente. Cocoon, ES-DE y RetroArch están en Ajustes → Emuladores.",
  "Choisissez le dossier de vos ROM (le principal suffit : Repisa cherche switch/, gba/, ps2/…). Repisa détectera vos émulateurs et ouvrira chaque jeu directement. Cocoon, ES-DE et RetroArch sont dans Paramètres → Émulateurs.",
  "Wähle den Ordner mit deinen ROMs (der Hauptordner reicht: Repisa sucht switch/, gba/, ps2/…). Repisa erkennt deine Emulatoren und öffnet jedes Spiel direkt. Cocoon, ES-DE und RetroArch unter Einstellungen → Emulatoren.",
  "Scegli la cartella delle ROM (basta la principale: Repisa cerca switch/, gba/, ps2/…). Repisa rileverà gli emulatori e aprirà ogni gioco direttamente. Cocoon, ES-DE e RetroArch sono in Impostazioni → Emulatori.",
  "Escolha a pasta das suas ROMs (basta a principal: o Repisa procura switch/, gba/, ps2/…). O Repisa detecta seus emuladores e abre cada jogo direto. Cocoon, ES-DE e RetroArch ficam em Ajustes → Emuladores.")
s("onb_emu_added", "%1$d folder(s) added", "%1$d carpeta(s) añadida(s)", "%1$d dossier(s) ajouté(s)", "%1$d Ordner hinzugefügt",
  "%1$d cartella/e aggiunta/e", "%1$d pasta(s) adicionada(s)")
s("onb_time_title", "Playtime", "Tiempo de juego", "Temps de jeu", "Spielzeit", "Tempo di gioco", "Tempo de jogo")
s("onb_time_body", "Allow “Usage access” so Repisa can measure exactly how long you play the games you open from here (only the time the emulator is on screen). Android will open the setting: find Repisa and turn it on.",
  "Permite el «Acceso a datos de uso» para que Repisa mida exactamente cuánto juegas a lo que abres desde aquí (solo el tiempo con el emulador en pantalla). Android abrirá el ajuste: busca Repisa y actívalo.",
  "Autorisez « Accès aux données d’utilisation » pour que Repisa mesure le temps de jeu exact de ce que vous lancez d’ici. Android ouvre le réglage : trouvez Repisa et activez-le.",
  "Erlaube den „Nutzungsdatenzugriff“, damit Repisa genau misst, wie lange du hier gestartete Spiele spielst. Android öffnet die Einstellung: Repisa suchen und aktivieren.",
  "Consenti l’«Accesso ai dati di utilizzo» così Repisa misura con precisione quanto giochi a ciò che avvii da qui. Android apre l’impostazione: trova Repisa e attivalo.",
  "Permita o \"Acesso ao uso\" para o Repisa medir exatamente quanto você joga o que abre daqui. O Android abre o ajuste: encontre o Repisa e ative.")
s("onb_done_title", "All set!", "¡Todo listo!", "C’est prêt !", "Alles bereit!", "Tutto pronto!", "Tudo pronto!")
s("onb_finish", "Let's play!", "¡A jugar!", "À vous de jouer !", "Los, spielen!", "Si gioca!", "Bora jogar!", ptPT="Vamos jogar!")
s("onb_skip_all", "Skip the guide", "Saltar la guía", "Passer le guide", "Anleitung überspringen", "Salta la guida", "Pular o guia",
  ptPT="Saltar o guia")
s("onb_again", "Show the start guide again", "Ver la guía de inicio otra vez", "Revoir le guide de démarrage", "Startanleitung erneut zeigen",
  "Rivedi la guida iniziale", "Ver o guia inicial de novo")
s("achov_unlocked", "achievements unlocked", "logros conseguidos", "succès débloqués", "Erfolge freigeschaltet", "obiettivi sbloccati",
  "conquistas desbloqueadas")
s("achov_games", "games with achievements", "juegos con logros", "jeux avec succès", "Spiele mit Erfolgen", "giochi con obiettivi",
  "jogos com conquistas")
s("achov_perfect", "games with every achievement", "juegos con todos los logros", "jeux à 100 % des succès", "Spiele mit allen Erfolgen",
  "giochi con tutti gli obiettivi", "jogos com todas as conquistas")
s("achov_repisa", "Repisa achievements", "logros de Repisa", "succès Repisa", "Repisa-Erfolge", "obiettivi Repisa", "conquistas do Repisa")
s("achov_recent", "Latest achievements", "Últimos logros", "Derniers succès", "Neueste Erfolge", "Ultimi obiettivi", "Últimas conquistas")
s("achov_by_game", "Progress by game", "Progreso por juego", "Progression par jeu", "Fortschritt pro Spiel", "Progressi per gioco",
  "Progresso por jogo")
s("achov_none", "No achievements loaded yet. They appear as Repisa checks your Steam games and RetroAchievements, or when you open a game's achievements.",
  "Aún no hay logros cargados. Aparecen a medida que Repisa revisa tus juegos de Steam y RetroAchievements, o al abrir los logros de un juego.",
  "Aucun succès chargé pour l’instant. Ils apparaissent quand Repisa vérifie vos jeux Steam et RetroAchievements, ou en ouvrant les succès d’un jeu.",
  "Noch keine Erfolge geladen. Sie erscheinen, während Repisa deine Steam- und RetroAchievements-Spiele prüft oder wenn du die Erfolge eines Spiels öffnest.",
  "Ancora nessun obiettivo. Compaiono mentre Repisa controlla i giochi Steam e RetroAchievements, o quando apri gli obiettivi di un gioco.",
  "Ainda não há conquistas carregadas. Elas aparecem conforme o Repisa verifica seus jogos do Steam e RetroAchievements, ou ao abrir as conquistas de um jogo.")
s("status_paused", "Paused", "Pausado", "En pause", "Pausiert", "In pausa", "Pausado")
s("exclude_button", "Leave out of…", "Dejar fuera de…", "Exclure de…", "Herausnehmen aus …", "Escludi da…", "Deixar de fora de…")
s("exclude_hint", "%1$s stays on its shelf with its status, hours and rating; it just stops counting where you choose. Finished, 100%%, dropped and “Doesn't apply” games are left out of the dice by default: untick it to get them back.",
  "%1$s sigue en su repisa con su estado, sus horas y su nota; solo deja de contar donde elijas. Los terminados, al 100 %%, abandonados y en «No aplica» quedan fuera del dado de serie: desmárcalo para que vuelva a salir.",
  "%1$s reste sur son étagère avec son statut, ses heures et sa note ; il ne compte simplement plus là où vous choisissez. Les jeux terminés, à 100 %%, abandonnés ou « Sans objet » sont exclus du dé par défaut : décochez pour qu’ils reviennent.",
  "%1$s bleibt mit Status, Stunden und Bewertung im Regal; es zählt nur dort nicht mehr, wo du es auswählst. Beendete, 100-%%-, abgebrochene und „Nicht zutreffend“-Spiele sind standardmäßig nicht im Würfel: Haken entfernen, damit sie wieder kommen.",
  "%1$s resta sulla sua mensola con stato, ore e voto; smette solo di contare dove scegli. I giochi finiti, al 100%%, abbandonati o «Non applicabile» sono esclusi dal dado di serie: togli la spunta per farli tornare.",
  "%1$s continua na prateleira com seu status, horas e nota; só deixa de contar onde você escolher. Jogos terminados, 100%%, abandonados ou «Não se aplica» ficam fora do dado por padrão: desmarque para voltarem.",
  ptPT="%1$s continua na prateleira com o seu estado, horas e nota; só deixa de contar onde escolher. Os jogos terminados, a 100%%, abandonados ou «Não se aplica» ficam fora do dado de origem: desmarque para voltarem.")
s("exclude_summary", "Left out of: %1$s", "Fuera de: %1$s", "Exclu de : %1$s", "Nicht in: %1$s", "Escluso da: %1$s", "Fora de: %1$s")
s("exclude_stats", "Statistics", "Estadísticas", "Statistiques", "Statistiken", "Statistiche", "Estatísticas")
s("exclude_stats_hint", "It doesn't appear in Statistics or in the summary on the bottom screen.",
  "No sale en Estadísticas ni en el resumen de la pantalla de abajo.", "N'apparaît ni dans les statistiques ni dans le résumé de l'écran du bas.",
  "Erscheint nicht in den Statistiken und nicht in der Übersicht unten.", "Non compare nelle statistiche né nel riepilogo dello schermo in basso.",
  "Não aparece nas estatísticas nem no resumo da tela de baixo.", ptPT="Não aparece nas estatísticas nem no resumo do ecrã de baixo.")
s("exclude_hours", "Time played", "Tiempo jugado", "Temps de jeu", "Spielzeit", "Tempo di gioco", "Tempo jogado")
s("exclude_hours_hint", "Its hours don't add up to the total played (top, bottom screen and Statistics).",
  "Sus horas no suman en el total jugado (arriba, en la pantalla de abajo y en Estadísticas).",
  "Ses heures ne s'ajoutent pas au total (en haut, écran du bas et statistiques).",
  "Seine Stunden zählen nicht zur Gesamtspielzeit (oben, unterer Bildschirm und Statistiken).",
  "Le sue ore non si sommano al totale (in alto, schermo in basso e statistiche).",
  "As horas dele não somam no total jogado (em cima, na tela de baixo e nas estatísticas).",
  ptPT="As horas dele não somam no total jogado (em cima, no ecrã de baixo e nas estatísticas).")
s("exclude_wrapped", "Your year in Repisa", "Tu año en Repisa", "Votre année sur Repisa", "Dein Jahr in Repisa", "Il tuo anno su Repisa",
  "Seu ano no Repisa", ptPT="O seu ano no Repisa")
s("exclude_wrapped_hint", "Its sessions don't count in the summary of the year.", "Sus partidas no cuentan en el resumen del año.",
  "Ses sessions ne comptent pas dans le bilan de l'année.", "Seine Sitzungen zählen nicht im Jahresrückblick.",
  "Le sue sessioni non contano nel riepilogo dell'anno.", "As sessões dele não contam no resumo do ano.")
s("exclude_dice", "The dice", "El dado", "Le dé", "Der Würfel", "Il dado", "O dado")
s("exclude_dice_hint", "The dice never picks it.", "El dado no lo elige.", "Le dé ne le choisit jamais.", "Der Würfel wählt es nie.",
  "Il dado non lo sceglie mai.", "O dado nunca o escolhe.")
s("status_na", "Doesn't apply", "No aplica", "Sans objet", "Nicht zutreffend", "Non applicabile", "Não se aplica")
s("setting_auto_status", "Automatic status", "Estado automático", "Statut automatique", "Automatischer Status", "Stato automatico",
  "Status automático", ptPT="Estado automático")
s("setting_auto_status_hint", "Games you haven't marked: no playtime = Backlog, with playtime = Playing. A Backlog game you play (here, on PC, Steam or Epic) becomes Playing. Finished, 100%, Dropped and Doesn't apply are set by you.",
  "Juegos que no hayas marcado: sin tiempo jugado = Pendiente, con tiempo = Jugando. Un Pendiente que juegues (aquí, en el PC, Steam o Epic) pasa a Jugando. Terminado, 100 %, Abandonado y No aplica los pones tú.",
  "Jeux non marqués : sans temps de jeu = À faire, avec = En cours. Un jeu À faire que vous lancez (ici, sur PC, Steam ou Epic) passe En cours. Terminé, 100 %, Abandonné et Sans objet se marquent à la main.",
  "Nicht markierte Spiele: ohne Spielzeit = Ausstehend, mit Spielzeit = Spiele gerade. Ein ausstehendes Spiel, das du spielst (hier, am PC, Steam oder Epic), wechselt zu Spiele gerade. Beendet, 100 %, Abgebrochen und Nicht zutreffend setzt du selbst.",
  "Giochi non segnati: senza tempo = Da giocare, con tempo = In corso. Un gioco Da giocare che giochi (qui, su PC, Steam o Epic) passa a In corso. Finito, 100%, Abbandonato e Non applicabile li metti tu.",
  "Jogos que você não marcou: sem tempo jogado = Pendente, com tempo = Jogando. Um Pendente que você jogar (aqui, no PC, Steam ou Epic) passa a Jogando. Zerado, 100%, Abandonado e Não se aplica você marca.")
s("stats_most_played_hint", "Without the games marked “Doesn't apply” (Counter-Strike, Fortnite…).",
  "Sin los juegos marcados como «No aplica» (Counter-Strike, Fortnite…).",
  "Sans les jeux marqués « Sans objet » (Counter-Strike, Fortnite…).", "Ohne Spiele mit „Nicht zutreffend“ (Counter-Strike, Fortnite…).",
  "Senza i giochi segnati «Non applicabile» (Counter-Strike, Fortnite…).", "Sem os jogos marcados como \"Não se aplica\" (Counter-Strike, Fortnite…).")
s("msg_status_set", "%1$d game(s) → %2$s", "%1$d juego(s) → %2$s", "%1$d jeu(x) → %2$s", "%1$d Spiel(e) → %2$s", "%1$d gioco/i → %2$s",
  "%1$d jogo(s) → %2$s")
s("msg_added_collection", "%1$d game(s) added to “%2$s”", "%1$d juego(s) añadidos a «%2$s»", "%1$d jeu(x) ajouté(s) à « %2$s »",
  "%1$d Spiel(e) zu „%2$s“ hinzugefügt", "%1$d gioco/i aggiunti a «%2$s»", "%1$d jogo(s) adicionados a \"%2$s\"")
s("collection_default", "My collection", "Mi colección", "Ma collection", "Meine Sammlung", "La mia collezione", "Minha coleção",
  ptPT="A minha coleção")
s("collection", "Collection", "Colección", "Collection", "Sammlung", "Collezione", "Coleção")
s("collections", "Collections", "Colecciones", "Collections", "Sammlungen", "Collezioni", "Coleções")
s("collection_new", "New collection…", "Nueva colección…", "Nouvelle collection…", "Neue Sammlung…", "Nuova collezione…", "Nova coleção…")
s("collection_rename", "Rename", "Renombrar", "Renommer", "Umbenennen", "Rinomina", "Renomear", ptPT="Mudar o nome")
s("collection_hint", "e.g. Try out, Priority, With friends…", "p. ej. Probar, Prioridad, Con amigos…", "ex. À essayer, Priorité, Entre amis…",
  "z. B. Ausprobieren, Priorität, Mit Freunden…", "es. Da provare, Priorità, Con amici…", "ex. Experimentar, Prioridade, Com amigos…")
s("collections_empty", "You don't have collections yet. Create one: it appears as its own shelf at the top.",
  "Aún no tienes colecciones. Crea una: aparece como una repisa propia arriba del todo.",
  "Pas encore de collection. Créez-en une : elle apparaît comme une étagère en haut.",
  "Noch keine Sammlungen. Erstelle eine: Sie erscheint als eigenes Regal oben.",
  "Nessuna collezione. Creane una: appare come uno scaffale in alto.",
  "Você ainda não tem coleções. Crie uma: ela aparece como uma estante própria no topo.")
s("collections_hint", "Your own shelves (like Steam collections). Add games from a game's details (📂) or by selecting several. Deleting a collection doesn't delete its games.",
  "Tus propias repisas (como las colecciones de Steam). Añade juegos desde la ficha (📂) o seleccionando varios. Borrar una colección no borra sus juegos.",
  "Vos propres étagères (comme les collections Steam). Ajoutez des jeux depuis la fiche (📂) ou en en sélectionnant plusieurs. Supprimer une collection ne supprime pas ses jeux.",
  "Deine eigenen Regale (wie Steam-Sammlungen). Spiele über die Details (📂) oder per Mehrfachauswahl hinzufügen. Eine Sammlung löschen entfernt keine Spiele.",
  "I tuoi scaffali (come le collezioni di Steam). Aggiungi giochi dalla scheda (📂) o selezionandone diversi. Eliminare una collezione non elimina i giochi.",
  "Suas próprias estantes (como as coleções do Steam). Adicione jogos pela ficha (📂) ou selecionando vários. Apagar uma coleção não apaga os jogos.")
s("delete", "Delete", "Borrar", "Supprimer", "Löschen", "Elimina", "Apagar")
s("select_all", "Select all", "Seleccionar todo", "Tout sélectionner", "Alle auswählen", "Seleziona tutto", "Selecionar tudo")
s("selected_count", "%1$d selected · tap covers to add or remove", "%1$d seleccionados · toca carátulas para añadir o quitar",
  "%1$d sélectionnés · touchez les jaquettes", "%1$d ausgewählt · Cover antippen zum Hinzufügen/Entfernen",
  "%1$d selezionati · tocca le copertine", "%1$d selecionados · toque nas capas para adicionar ou tirar")
# Colecciones inteligentes
s("smart_new", "Smart collection", "Colección inteligente", "Collection intelligente", "Intelligente Sammlung", "Collezione intelligente",
  "Coleção inteligente")
s("smart_edit", "Edit smart collection", "Editar colección inteligente", "Modifier la collection intelligente",
  "Intelligente Sammlung bearbeiten", "Modifica collezione intelligente", "Editar coleção inteligente")
s("smart_edit_rules", "Edit rules", "Editar reglas", "Modifier les règles", "Regeln bearbeiten", "Modifica regole", "Editar regras")
s("smart_hint", "A smart collection fills itself: choose the rules (genre, status, duration, Metacritic...) and games come in and out on their own.",
  "Una colección inteligente se llena sola: eliges las reglas (género, estado, duración, Metacritic…) y los juegos entran y salen solos.",
  "Une collection intelligente se remplit toute seule : choisissez les règles (genre, statut, durée, Metacritic…) et les jeux entrent et sortent d'eux-mêmes.",
  "Eine intelligente Sammlung füllt sich selbst: Wähle die Regeln (Genre, Status, Dauer, Metacritic …) und Spiele kommen und gehen von allein.",
  "Una collezione intelligente si riempie da sola: scegli le regole (genere, stato, durata, Metacritic…) e i giochi entrano ed escono da soli.",
  "Uma coleção inteligente se preenche sozinha: escolha as regras (gênero, status, duração, Metacritic…) e os jogos entram e saem sozinhos.",
  ptPT="Uma coleção inteligente preenche-se sozinha: escolha as regras (género, estado, duração, Metacritic…) e os jogos entram e saem sozinhos.")
s("smart_meta", "Minimum Metacritic", "Metacritic mínimo", "Metacritic minimum", "Metacritic mindestens", "Metacritic minimo", "Metacritic mínimo")
s("smart_name", "Name", "Nombre", "Nom", "Name", "Nome", "Nome")
s("smart_name_hint", "Short RPGs, Nintendo 85+…", "RPG cortos, Nintendo de 85+…", "RPG courts, Nintendo 85+…", "Kurze RPGs, Nintendo 85+ …",
  "GDR brevi, Nintendo 85+…", "RPGs curtos, Nintendo 85+…")
s("smart_any", "Any", "Cualquiera", "Tous", "Alle", "Qualsiasi", "Qualquer")
s("smart_genres", "Genre", "Género", "Genre", "Genre", "Genere", "Gênero", ptPT="Género")
s("smart_statuses", "Status", "Estado", "Statut", "Status", "Stato", "Status", ptPT="Estado")
s("smart_makers", "Platform", "Plataforma", "Plateforme", "Plattform", "Piattaforma", "Plataforma")
s("smart_duration", "Maximum length (HowLongToBeat)", "Duración máxima (HowLongToBeat)", "Durée maximale (HowLongToBeat)",
  "Maximale Dauer (HowLongToBeat)", "Durata massima (HowLongToBeat)", "Duração máxima (HowLongToBeat)")
s("smart_hours_max", "up to %1$d h", "hasta %1$d h", "jusqu'à %1$d h", "bis %1$d Std.", "fino a %1$d h", "até %1$d h")
s("smart_no_limit", "no limit", "sin límite", "sans limite", "ohne Grenze", "senza limite", "sem limite")
s("smart_meta_min", "%1$d or more", "%1$d o más", "%1$d ou plus", "%1$d oder mehr", "%1$d o più", "%1$d ou mais")
s("smart_no_min", "no minimum", "sin mínimo", "sans minimum", "kein Minimum", "nessun minimo", "sem mínimo")
s("smart_idle", "Not played for", "Sin jugarlo desde hace", "Pas joué depuis", "Nicht gespielt seit", "Non giocato da", "Sem jogar há")
s("smart_idle_months", "%1$d+ months", "%1$d+ meses", "%1$d+ mois", "%1$d+ Monaten", "%1$d+ mesi", "%1$d+ meses")
s("smart_idle_short", "not played for %1$d+ months", "sin jugarlo hace %1$d+ meses", "pas joué depuis %1$d+ mois",
  "seit %1$d+ Monaten nicht gespielt", "non giocato da %1$d+ mesi", "sem jogar há %1$d+ meses")
s("smart_rules_hint", "All rules apply at once. Without HowLongToBeat or Metacritic data a game doesn't enter those rules; «Not played for» only counts games you have played.",
  "Se cumplen todas a la vez. Sin dato de HowLongToBeat o Metacritic, el juego no entra en esas reglas; «Sin jugarlo» solo cuenta los que jugaste alguna vez.",
  "Toutes les règles s'appliquent ensemble. Sans donnée HowLongToBeat ou Metacritic, le jeu n'entre pas dans ces règles ; « Pas joué depuis » ne compte que les jeux déjà joués.",
  "Alle Regeln gelten zugleich. Ohne HowLongToBeat- oder Metacritic-Daten fällt ein Spiel bei diesen Regeln heraus; „Nicht gespielt seit“ zählt nur gespielte Spiele.",
  "Valgono tutte insieme. Senza dati HowLongToBeat o Metacritic il gioco non entra in quelle regole; «Non giocato da» conta solo i giochi già giocati.",
  "Valem todas ao mesmo tempo. Sem dado do HowLongToBeat ou Metacritic, o jogo não entra nessas regras; «Sem jogar há» só conta jogos que você já jogou.",
  ptPT="Aplicam-se todas ao mesmo tempo. Sem dados do HowLongToBeat ou Metacritic, o jogo não entra nessas regras; «Sem jogar há» só conta jogos que já jogou.")
s("smart_preview", "Right now: %1$s", "Ahora mismo: %1$s", "En ce moment : %1$s", "Gerade: %1$s", "In questo momento: %1$s", "Agora: %1$s")
s("smart_no_games", "No game meets these rules right now.", "Ahora mismo ningún juego cumple estas reglas.",
  "Aucun jeu ne respecte ces règles pour l'instant.", "Gerade erfüllt kein Spiel diese Regeln.", "Al momento nessun gioco rispetta queste regole.",
  "Nenhum jogo cumpre estas regras agora.")
s("smart_more", "…and %1$d more (on its shelf)", "…y %1$d más (en su repisa)", "…et %1$d de plus (sur son étagère)",
  "… und %1$d weitere (in ihrem Regal)", "…e altri %1$d (sulla sua mensola)", "…e mais %1$d (na prateleira dela)")
# Almacenamiento (Ajustes → Almacenamiento)
# «Tengo tiempo para jugar» (en el dado)
s("ttp_title", "I have time to play", "Tengo tiempo para jugar", "J'ai le temps de jouer", "Ich habe Zeit zum Spielen", "Ho tempo per giocare",
  "Tenho tempo para jogar")
s("ttp_time", "How much time do you have?", "¿Cuánto tiempo tienes?", "Combien de temps avez-vous ?", "Wie viel Zeit hast du?",
  "Quanto tempo hai?", "Quanto tempo você tem?", ptPT="Quanto tempo tem?")
s("ttp_minutes", "%1$d min", "%1$d min", "%1$d min", "%1$d Min.", "%1$d min", "%1$d min")
s("ttp_hours", "%1$d h", "%1$d h", "%1$d h", "%1$d Std.", "%1$d h", "%1$d h")
s("ttp_no_limit", "No limit", "Sin límite", "Sans limite", "Unbegrenzt", "Senza limite", "Sem limite")
s("ttp_mood", "What do you feel like?", "¿Qué te apetece?", "Qu'avez-vous envie de faire ?", "Worauf hast du Lust?", "Cosa ti va?",
  "O que você está a fim?", es419="¿Qué se te antoja?", ptPT="O que lhe apetece?")
s("ttp_relax", "Something relaxing", "Algo relajante", "Quelque chose de reposant", "Etwas Entspannendes", "Qualcosa di rilassante", "Algo relaxante")
s("ttp_challenge", "A challenge", "Un desafío", "Un défi", "Eine Herausforderung", "Una sfida", "Um desafio")
s("ttp_story", "Move a story forward", "Avanzar en una historia", "Avancer dans une histoire", "In einer Geschichte weiterkommen",
  "Andare avanti in una storia", "Avançar numa história")
s("ttp_quick", "Quick matches", "Partidas rápidas", "Parties rapides", "Schnelle Runden", "Partite veloci", "Partidas rápidas")
s("ttp_surprise", "Surprise me", "Sorpréndeme", "Surprends-moi", "Überrasch mich", "Sorprendimi", "Me surpreenda", ptPT="Surpreenda-me")
s("ttp_hint", "Repisa decides on the console, without internet or AI: how long your sessions of each game usually last, your favorite genres and ratings, how long since you last played and its status.",
  "Repisa lo decide en la consola, sin internet ni IA: cuánto suelen durar tus partidas de cada juego, tus géneros favoritos y tus notas, cuánto hace que no lo juegas y su estado.",
  "Repisa décide sur la console, sans internet ni IA : durée habituelle de vos sessions, vos genres préférés et vos notes, le temps depuis la dernière partie et le statut.",
  "Repisa entscheidet auf der Konsole, ohne Internet oder KI: wie lange deine Sitzungen dauern, deine Lieblingsgenres und Bewertungen, wann du zuletzt gespielt hast und der Status.",
  "Repisa decide sulla console, senza internet né IA: quanto durano di solito le tue sessioni, i tuoi generi preferiti e i voti, da quanto non ci giochi e lo stato.",
  "O Repisa decide no console, sem internet nem IA: quanto costumam durar suas sessões de cada jogo, seus gêneros favoritos e notas, há quanto tempo não joga e o status.",
  ptPT="O Repisa decide na consola, sem internet nem IA: quanto costumam durar as suas sessões, os seus géneros favoritos e notas, há quanto tempo não joga e o estado.")
s("ttp_none", "No game fits that time and that mood. Try more time or «Surprise me».",
  "Ningún juego encaja con ese tiempo y lo que te apetece. Prueba con más tiempo o «Sorpréndeme».",
  "Aucun jeu ne correspond à ce temps et à cette envie. Essayez plus de temps ou « Surprends-moi ».",
  "Kein Spiel passt zu dieser Zeit und Lust. Versuche mehr Zeit oder „Überrasch mich“.",
  "Nessun gioco va bene per quel tempo e quella voglia. Prova con più tempo o «Sorprendimi».",
  "Nenhum jogo combina com esse tempo e essa vontade. Tente mais tempo ou «Me surpreenda».", ptPT="Nenhum jogo encaixa nesse tempo. Experimente mais tempo ou «Surpreenda-me».")
s("ttp_other", "Another suggestion", "Otra sugerencia", "Autre suggestion", "Anderer Vorschlag", "Altro suggerimento", "Outra sugestão")
s("ttp_also", "Also:", "También:", "Aussi :", "Außerdem:", "Anche:", "Também:")
s("ttp_why_session", "Your sessions usually last about %1$d min", "Tus partidas suelen durar unos %1$d min",
  "Vos sessions durent environ %1$d min", "Deine Sitzungen dauern meist etwa %1$d Min.", "Le tue sessioni durano circa %1$d min",
  "Suas sessões costumam durar uns %1$d min", ptPT="As suas sessões costumam durar uns %1$d min")
s("ttp_why_session_est", "A session usually takes about %1$d min", "Una partida suele llevar unos %1$d min",
  "Une session prend environ %1$d min", "Eine Sitzung dauert meist etwa %1$d Min.", "Una sessione dura circa %1$d min",
  "Uma sessão leva uns %1$d min")
s("ttp_why_genre", "%1$s: fits what you feel like", "%1$s: encaja con lo que te apetece", "%1$s : correspond à votre envie",
  "%1$s: passt zu deiner Lust", "%1$s: adatto a ciò che ti va", "%1$s: combina com sua vontade", ptPT="%1$s: encaixa no que lhe apetece")
s("ttp_why_favorite", "One of your favorite genres: %1$s", "Uno de tus géneros favoritos: %1$s", "Un de vos genres préférés : %1$s",
  "Eines deiner Lieblingsgenres: %1$s", "Uno dei tuoi generi preferiti: %1$s", "Um dos seus gêneros favoritos: %1$s", ptPT="Um dos seus géneros favoritos: %1$s")
s("ttp_why_half", "You have it half done (%1$s)", "Lo tienes a medias (%1$s)", "Vous l'avez entamé (%1$s)", "Du hast es angefangen (%1$s)",
  "Lo hai a metà (%1$s)", "Você está no meio dele (%1$s)", ptPT="Está a meio (%1$s)")
s("ttp_why_rated", "You gave it a %1$s", "Le diste un %1$s", "Vous lui avez donné %1$s", "Du hast ihm %1$s gegeben", "Gli hai dato %1$s",
  "Você deu %1$s", ptPT="Deu-lhe %1$s")
s("ttp_why_idle", "You haven't played it for %1$d days", "Hace %1$d días que no lo juegas", "Pas joué depuis %1$d jours",
  "Seit %1$d Tagen nicht gespielt", "Non ci giochi da %1$d giorni", "Faz %1$d dias que você não joga", ptPT="Há %1$d dias que não o joga")
s("ttp_why_unstarted", "Never started: a good time to begin", "Sin empezar: buen momento para estrenarlo", "Jamais commencé : bon moment pour s'y mettre",
  "Nie begonnen: guter Moment zum Anfangen", "Mai iniziato: buon momento per cominciare", "Nunca iniciado: boa hora para começar")
# Objetivos personales (pantalla de logros)
s('goals_title', 'My goals', 'Mis objetivos', 'Mes objectifs', 'Meine Ziele', 'I miei obiettivi', 'Minhas metas', ptPT='Os meus objetivos')
s('goals_empty', "Set yourself goals that aren't just playing more hours: finish games, get platinums, start your backlog, try new genres…", 'Ponte metas que no sean solo jugar más horas: terminar juegos, conseguir platinos, empezar pendientes, probar géneros…', 'Fixez-vous des objectifs qui ne soient pas juste jouer plus : finir des jeux, des platines, entamer votre liste, essayer des genres…', 'Setz dir Ziele, die nicht nur mehr Stunden sind: Spiele beenden, Platin holen, Backlog anfangen, Genres ausprobieren …', 'Fissa obiettivi che non siano solo giocare di più: finire giochi, platini, iniziare i pendenti, provare generi…', 'Crie metas que não sejam só jogar mais horas: terminar jogos, platinas, começar pendentes, experimentar gêneros…', ptPT='Defina objetivos que não sejam só jogar mais horas: terminar jogos, platinas, começar pendentes, experimentar géneros…')
s('goal_new_button', 'New goal', 'Nuevo objetivo', 'Nouvel objectif', 'Neues Ziel', 'Nuovo obiettivo', 'Nova meta', ptPT='Novo objetivo')
s('goal_custom', 'My own goal', 'Mi propio objetivo', 'Mon propre objectif', 'Eigenes Ziel', 'Obiettivo personale', 'Minha própria meta', ptPT='O meu objetivo')
s('goal_custom_hint', "Write whatever you want («Beat Persona 5», «Finish the Fire Emblems»). With games: it's done when they're Finished or 100%. Without games: you add up your progress from its card.", 'Escribe lo que quieras («Pasarme Persona 5», «Terminar los Fire Emblem»). Con juegos: se cumple al marcarlos como Terminado o 100 %. Sin juegos: vas sumando tú desde su tarjeta.', 'Écrivez ce que vous voulez (« Finir Persona 5 »). Avec des jeux : atteint quand ils sont Terminés ou à 100 %. Sans jeux : vous avancez vous-même depuis sa carte.', 'Schreib, was du willst („Persona 5 durchspielen“). Mit Spielen: erreicht, wenn sie Beendet oder 100 % sind. Ohne Spiele: Du zählst selbst auf der Karte hoch.', 'Scrivi ciò che vuoi («Finire Persona 5»). Con giochi: raggiunto quando sono Finiti o al 100%. Senza giochi: aggiorni tu dalla scheda.', 'Escreva o que quiser («Zerar Persona 5»). Com jogos: cumprida ao marcá-los como Terminado ou 100%. Sem jogos: você soma no cartão.', ptPT='Escreva o que quiser («Acabar Persona 5»). Com jogos: cumprido ao marcá-los como Terminado ou 100%. Sem jogos: vai somando no cartão.')
s('goal_title_label', 'Goal', 'Objetivo', 'Objectif', 'Ziel', 'Obiettivo', 'Meta', ptPT='Objetivo')
s('goal_title_optional', 'Name (optional)', 'Nombre (opcional)', 'Nom (facultatif)', 'Name (optional)', 'Nome (facoltativo)', 'Nome (opcional)')
s('goal_title_hint', 'Beat Persona 5 and Metaphor', 'Pasarme Persona 5 y Metaphor', 'Finir Persona 5 et Metaphor', 'Persona 5 und Metaphor durchspielen', 'Finire Persona 5 e Metaphor', 'Zerar Persona 5 e Metaphor', ptPT='Acabar Persona 5 e Metaphor')
s('goal_note_label', 'Why? (optional)', '¿Por qué? (opcional)', 'Pourquoi ? (facultatif)', 'Warum? (optional)', 'Perché? (facoltativo)', 'Por quê? (opcional)', ptPT='Porquê? (opcional)')
s('goal_games', 'Games (optional)', 'Juegos (opcional)', 'Jeux (facultatif)', 'Spiele (optional)', 'Giochi (facoltativo)', 'Jogos (opcional)')
s('goal_pick_games', 'Choose games', 'Elegir juegos', 'Choisir des jeux', 'Spiele wählen', 'Scegli giochi', 'Escolher jogos')
s('goal_picked', '%1$d games chosen', '%1$d juegos elegidos', '%1$d jeux choisis', '%1$d Spiele gewählt', '%1$d giochi scelti', '%1$d jogos escolhidos')
s('field_paid', 'What you paid (optional)', 'Lo que pagaste (opcional)', 'Prix payé (facultatif)', 'Bezahlt (optional)', 'Quanto hai pagato (facoltativo)', 'Quanto você pagou (opcional)', ptPT='Quanto pagou (opcional)')
s('field_paid_hint', 'For the cost per hour in Statistics.', 'Para el coste por hora en Estadísticas.', 'Pour le coût par heure dans les statistiques.', 'Für die Kosten pro Stunde in der Statistik.', 'Per il costo orario nelle statistiche.', 'Para o custo por hora nas estatísticas.', es419='Para el costo por hora en Estadísticas.')
s('stat_paid', 'Paid', 'Pagaste', 'Payé', 'Bezahlt', 'Pagato', 'Pago')
s('stat_per_hour', '%1$s per hour', '%1$s por hora', '%1$s par heure', '%1$s pro Stunde', '%1$s all’ora', '%1$s por hora')
s('ttp_why_loved', 'You rate %1$s above your average', 'A los de %1$s les pones mejores notas que a la media', 'Vous notez %1$s au-dessus de votre moyenne', '%1$s bewertest du über deinem Schnitt', 'Ai giochi %1$s dai voti sopra la tua media', 'Você dá notas acima da média para %1$s', ptPT='Dá notas acima da média a %1$s')
s('stats_tab_summary', 'Summary', 'Resumen', 'Résumé', 'Überblick', 'Riepilogo', 'Resumo')
s('stats_tab_habits', 'Habits', 'Hábitos', 'Habitudes', 'Gewohnheiten', 'Abitudini', 'Hábitos')
s('stats_tab_taste', 'Taste', 'Gustos', 'Goûts', 'Geschmack', 'Gusti', 'Gostos')
s('stats_tab_library', 'Library', 'Biblioteca', 'Bibliothèque', 'Bibliothek', 'Libreria', 'Biblioteca')
s('ins_completion', 'Completion rate', 'Tasa de finalización', 'Taux de complétion', 'Abschlussquote', 'Tasso di completamento', 'Taxa de conclusão')
s('ins_completion_sub', '%1$d of %2$d started finished', '%1$d de %2$d empezados, terminados', '%1$d sur %2$d commencés, terminés', '%1$d von %2$d begonnenen beendet', '%1$d su %2$d iniziati, finiti', '%1$d de %2$d iniciados, terminados')
s('ins_abandon', 'Drop rate', 'Tasa de abandono', 'Taux d’abandon', 'Abbruchquote', 'Tasso di abbandono', 'Taxa de abandono')
s('ins_abandon_sub', '%1$d of %2$d started dropped', '%1$d de %2$d empezados, abandonados', '%1$d sur %2$d commencés, abandonnés', '%1$d von %2$d begonnenen abgebrochen', '%1$d su %2$d iniziati, abbandonati', '%1$d de %2$d iniciados, abandonados')
s('ins_session', 'Average session', 'Partida media', 'Session moyenne', 'Durchschnittliche Sitzung', 'Sessione media', 'Sessão média')
s('ins_session_sub', '%1$d sessions measured', '%1$d partidas medidas', '%1$d sessions mesurées', '%1$d Sitzungen gemessen', '%1$d sessioni misurate', '%1$d sessões medidas')
s('ins_unplayed', 'Never started', 'Sin estrenar', 'Jamais lancés', 'Nie gestartet', 'Mai avviati', 'Nunca iniciados')
s('ins_unplayed_sub', '%1$s of your library', '%1$s de tu biblioteca', '%1$s de votre bibliothèque', '%1$s deiner Bibliothek', '%1$s della tua libreria', '%1$s da sua biblioteca')
s('ins_cost', 'Cost per hour', 'Coste por hora', 'Coût par heure', 'Kosten pro Stunde', 'Costo orario', 'Custo por hora', es419='Costo por hora')
s('ins_cost_sub', '%1$s spent on %2$d games', '%1$s gastados en %2$d juegos', '%1$s dépensés pour %2$d jeux', '%1$s für %2$d Spiele ausgegeben', '%1$s spesi in %2$d giochi', '%1$s gastos em %2$d jogos')
s('ins_ttf', 'Time to finish', 'Tiempo hasta terminar', 'Temps pour finir', 'Zeit bis zum Abschluss', 'Tempo per finire', 'Tempo até terminar')
s('ins_ttf_sub', 'median of %1$d games', 'mediana de %1$d juegos', 'médiane de %1$d jeux', 'Median aus %1$d Spielen', 'mediana di %1$d giochi', 'mediana de %1$d jogos')
s('ins_days', '%1$d days', '%1$d días', '%1$d jours', '%1$d Tage', '%1$d giorni', '%1$d dias')
s('ins_one_day', '1 day', '1 día', '1 jour', '1 Tag', '1 giorno', '1 dia')
s('ins_heatmap', 'Activity map %1$d', 'Mapa de actividad %1$d', 'Carte d’activité %1$d', 'Aktivitätskarte %1$d', 'Mappa di attività %1$d', 'Mapa de atividade %1$d')
s('ins_heatmap_sub', '%1$d days played · longest streak: %2$s', '%1$d días jugados · racha más larga: %2$s', '%1$d jours joués · plus longue série : %2$s', '%1$d Spieltage · längste Serie: %2$s', '%1$d giorni giocati · serie più lunga: %2$s', '%1$d dias jogados · maior sequência: %2$s')
s('ins_heatmap_best', 'Busiest day: %1$s (%2$s)', 'Día con más juego: %1$s (%2$s)', 'Jour le plus chargé : %1$s (%2$s)', 'Aktivster Tag: %1$s (%2$s)', 'Giorno più intenso: %1$s (%2$s)', 'Dia com mais jogo: %1$s (%2$s)')
s('ins_less', 'Less', 'Menos', 'Moins', 'Weniger', 'Meno', 'Menos')
s('ins_more', 'More', 'Más', 'Plus', 'Mehr', 'Più', 'Mais')
s('ins_sessions_title', 'Your sessions', 'Tus partidas', 'Vos sessions', 'Deine Sitzungen', 'Le tue sessioni', 'Suas sessões', ptPT='As suas sessões')
s('ins_avg_session', 'Average length', 'Duración media', 'Durée moyenne', 'Durchschnittliche Dauer', 'Durata media', 'Duração média')
s('ins_longest', 'Longest', 'La más larga', 'La plus longue', 'Längste', 'La più lunga', 'A mais longa')
s('ins_fav_day', 'Day you play most', 'Día que más juegas', 'Jour où vous jouez le plus', 'Tag, an dem du am meisten spielst', 'Giorno in cui giochi di più', 'Dia em que mais joga')
s('ins_fav_band', 'You mostly play', 'Juegas sobre todo', 'Vous jouez surtout', 'Du spielst meistens', 'Giochi soprattutto', 'Você joga sobretudo', ptPT='Joga sobretudo')
s('ins_band_night_late', 'late at night', 'de madrugada', 'tard dans la nuit', 'spät in der Nacht', 'a notte fonda', 'de madrugada')
s('ins_band_morning', 'in the morning', 'por la mañana', 'le matin', 'morgens', 'di mattina', 'de manhã')
s('ins_band_afternoon', 'in the afternoon', 'por la tarde', 'l’après-midi', 'nachmittags', 'di pomeriggio', 'à tarde')
s('ins_band_evening', 'in the evening', 'por la noche', 'le soir', 'abends', 'di sera', 'à noite')
s('ins_no_sessions', 'Repisa measures your sessions when you open games from here.', 'Repisa mide tus partidas cuando abres los juegos desde aquí.', 'Repisa mesure vos sessions quand vous lancez les jeux d’ici.', 'Repisa misst deine Sitzungen, wenn du Spiele von hier startest.', 'Repisa misura le sessioni quando avvii i giochi da qui.', 'A Repisa mede suas sessões quando você abre os jogos por aqui.', ptPT='A Repisa mede as suas sessões quando abre os jogos por aqui.')
s('ins_monthly', 'Month by month', 'Mes a mes', 'Mois par mois', 'Monat für Monat', 'Mese per mese', 'Mês a mês')
s('ins_col_hours', 'Hours', 'Horas', 'Heures', 'Stunden', 'Ore', 'Horas')
s('ins_col_finished', 'Finished', 'Terminados', 'Terminés', 'Beendet', 'Finiti', 'Terminados')
s('ins_col_rating', 'Avg. rating', 'Nota media', 'Note moyenne', 'Ø Wertung', 'Voto medio', 'Nota média')
s('ins_ttf_hint', 'From your first session until you marked it finished.', 'Desde la primera partida hasta que lo marcaste como terminado.', 'De la première session jusqu’à ce que vous l’ayez marqué terminé.', 'Von der ersten Sitzung bis du es als beendet markiert hast.', 'Dalla prima sessione a quando l’hai segnato come finito.', 'Da primeira sessão até marcá-lo como terminado.')
s('ins_ttf_none', 'It appears when you finish games you played from Repisa.', 'Aparece cuando terminas juegos que jugaste desde Repisa.', 'Apparaît quand vous finissez des jeux lancés depuis Repisa.', 'Erscheint, wenn du Spiele beendest, die du über Repisa gespielt hast.', 'Compare quando finisci giochi avviati da Repisa.', 'Aparece quando você termina jogos jogados pela Repisa.')
s('ins_fastest', 'Fastest', 'Más rápidos', 'Les plus rapides', 'Am schnellsten', 'Più rapidi', 'Mais rápidos')
s('ins_slowest', 'Took longest', 'Más lentos', 'Les plus longs', 'Am längsten', 'Più lenti', 'Mais lentos')
s('ins_genre_rating', 'Rating by genre', 'Calificación por género', 'Note par genre', 'Wertung nach Genre', 'Voto per genere', 'Nota por gênero', ptPT='Nota por género')
s('ins_genre_rating_hint', 'By your ratings, not your hours: a 6-hour game you gave a 10 says more about your taste than a 200-hour one you gave a 7. «I have time to play» uses this too.', 'Según tus notas, no tus horas: un juego de 6 h al que le pusiste un 10 dice más de tus gustos que uno de 200 h con un 7. «Tengo tiempo para jugar» también lo usa.', 'Selon vos notes, pas vos heures : un jeu de 6 h noté 10 en dit plus sur vos goûts qu’un jeu de 200 h noté 7. « J’ai le temps de jouer » l’utilise aussi.', 'Nach deinen Wertungen, nicht Stunden: ein 6-Stunden-Spiel mit einer 10 sagt mehr über deinen Geschmack als eins mit 200 Stunden und einer 7. „Ich habe Zeit zum Spielen“ nutzt das auch.', 'Secondo i tuoi voti, non le ore: un gioco di 6 ore con un 10 dice di più dei tuoi gusti di uno di 200 ore con un 7. Anche «Ho tempo per giocare» lo usa.', 'Pelas suas notas, não pelas horas: um jogo de 6 h com nota 10 diz mais do seu gosto que um de 200 h com nota 7. «Tenho tempo para jogar» também usa isso.')
s('ins_need_ratings', 'Rate some games to see this.', 'Califica algunos juegos para ver esto.', 'Notez quelques jeux pour voir ceci.', 'Bewerte ein paar Spiele, um das zu sehen.', 'Valuta qualche gioco per vederlo.', 'Avalie alguns jogos para ver isto.')
s('ins_studio_rating', 'Best-rated studios', 'Estudios mejor calificados', 'Studios les mieux notés', 'Am besten bewertete Studios', 'Studi con i voti migliori', 'Estúdios mais bem avaliados')
s('ins_critic', 'You vs the critics', 'Tú contra la crítica', 'Vous contre la critique', 'Du gegen die Kritik', 'Tu contro la critica', 'Você contra a crítica', ptPT='Tu contra a crítica')
s('ins_critic_more', 'You liked them more than the press', 'Te gustaron más que a la prensa', 'Vous les avez plus aimés que la presse', 'Dir gefielen sie besser als der Presse', 'Ti sono piaciuti più che alla stampa', 'Você gostou mais que a imprensa', ptPT='Gostou mais do que a imprensa')
s('ins_critic_less', 'You liked them less', 'Te gustaron menos', 'Vous les avez moins aimés', 'Dir gefielen sie weniger', 'Ti sono piaciuti meno', 'Você gostou menos', ptPT='Gostou menos')
s('ins_critic_row', 'You %1$s · Press %2$d', 'Tú %1$s · Prensa %2$d', 'Vous %1$s · Presse %2$d', 'Du %1$s · Presse %2$d', 'Tu %1$s · Stampa %2$d', 'Você %1$s · Imprensa %2$d', ptPT='Tu %1$s · Imprensa %2$d')
s('ins_critic_avg_up', 'Your average difference with Metacritic: +%1$d (%2$d games).', 'Tu diferencia media con Metacritic: +%1$d (%2$d juegos).', 'Votre écart moyen avec Metacritic : +%1$d (%2$d jeux).', 'Deine durchschnittliche Abweichung von Metacritic: +%1$d (%2$d Spiele).', 'La tua differenza media con Metacritic: +%1$d (%2$d giochi).', 'Sua diferença média com o Metacritic: +%1$d (%2$d jogos).', ptPT='A sua diferença média com o Metacritic: +%1$d (%2$d jogos).')
s('ins_critic_avg_down', 'Your average difference with Metacritic: −%1$d (%2$d games).', 'Tu diferencia media con Metacritic: −%1$d (%2$d juegos).', 'Votre écart moyen avec Metacritic : −%1$d (%2$d jeux).', 'Deine durchschnittliche Abweichung von Metacritic: −%1$d (%2$d Spiele).', 'La tua differenza media con Metacritic: −%1$d (%2$d giochi).', 'Sua diferença média com o Metacritic: −%1$d (%2$d jogos).', ptPT='A sua diferença média com o Metacritic: −%1$d (%2$d jogos).')
s('ins_critic_none', 'It needs your rating and Metacritic’s on some game.', 'Hace falta tu nota y la de Metacritic en algún juego.', 'Il faut votre note et celle de Metacritic sur un jeu.', 'Dafür braucht ein Spiel deine Wertung und die von Metacritic.', 'Serve il tuo voto e quello di Metacritic su qualche gioco.', 'É preciso sua nota e a do Metacritic em algum jogo.')
s('ins_diversity', 'Genre variety', 'Variedad de géneros', 'Variété des genres', 'Genre-Vielfalt', 'Varietà di generi', 'Variedade de gêneros', ptPT='Variedade de géneros')
s('ins_div_high', 'Very varied', 'Muy variado', 'Très varié', 'Sehr abwechslungsreich', 'Molto vario', 'Muito variado')
s('ins_div_mid', 'Varied', 'Variado', 'Varié', 'Abwechslungsreich', 'Vario', 'Variado')
s('ins_div_low', 'Focused on a few genres', 'Centrado en pocos géneros', 'Centré sur peu de genres', 'Auf wenige Genres konzentriert', 'Concentrato su pochi generi', 'Focado em poucos gêneros', ptPT='Focado em poucos géneros')
s('ins_div_detail', 'You played %1$d of the %2$d genres in your library this year. %3$s took %4$s of your hours.', 'Este año jugaste %1$d de los %2$d géneros de tu biblioteca. %3$s se llevó el %4$s de tus horas.', 'Cette année vous avez joué %1$d des %2$d genres de votre bibliothèque. %3$s a pris %4$s de vos heures.', 'Dieses Jahr hast du %1$d der %2$d Genres deiner Bibliothek gespielt. %3$s nahm %4$s deiner Stunden ein.', 'Quest’anno hai giocato %1$d dei %2$d generi della tua libreria. %3$s ha preso il %4$s delle tue ore.', 'Este ano você jogou %1$d dos %2$d gêneros da sua biblioteca. %3$s ficou com %4$s das suas horas.', ptPT='Este ano jogou %1$d dos %2$d géneros da sua biblioteca. %3$s ficou com %4$s das suas horas.')
s('ins_backlog_trend', 'Library progress', 'Progreso de la biblioteca', 'Progression de la bibliothèque', 'Fortschritt der Bibliothek', 'Progressi della libreria', 'Progresso da biblioteca')
s('ins_backlog_hint', 'Backlog at the end of each month: going down is good news. Repisa notes it every month.', 'Pendientes al final de cada mes: si baja, vas bien. Repisa lo anota cada mes.', 'Jeux en attente à la fin de chaque mois : si ça baisse, c’est bon signe. Repisa le note chaque mois.', 'Offene Spiele am Monatsende: Sinkt es, läuft’s gut. Repisa notiert es jeden Monat.', 'Arretrati a fine mese: se scende, va bene. Repisa lo annota ogni mese.', 'Pendentes no fim de cada mês: se baixar, vai bem. A Repisa anota todo mês.')
s('ins_unplayed_title', 'Never started', 'Sin estrenar', 'Jamais lancés', 'Nie gestartet', 'Mai avviati', 'Nunca iniciados')
s('ins_unplayed_text', 'Never opened: %1$s (%2$s of your library).', 'Nunca abiertos: %1$s (%2$s de tu biblioteca).', 'Jamais ouverts : %1$s (%2$s de votre bibliothèque).', 'Nie geöffnet: %1$s (%2$s deiner Bibliothek).', 'Mai aperti: %1$s (%2$s della tua libreria).', 'Nunca abertos: %1$s (%2$s da sua biblioteca).')
s('ins_and_more', 'and %1$d more', 'y %1$d más', 'et %1$d de plus', 'und %1$d weitere', 'e altri %1$d', 'e mais %1$d')
s('ins_cost_title', 'Cost per hour', 'Coste por hora', 'Coût par heure', 'Kosten pro Stunde', 'Costo orario', 'Custo por hora', es419='Costo por hora')
s('ins_cost_hint', 'Enter what you paid in each game’s card (✏ Edit details). Other currencies are converted to %1$s.', 'Pon lo que pagaste en la ficha de cada juego (✏ Editar datos). Los de otras monedas se pasan a %1$s.', 'Indiquez le prix payé dans la fiche de chaque jeu (✏ Modifier les infos). Les autres devises sont converties en %1$s.', 'Trage den Preis in der Karte jedes Spiels ein (✏ Daten bearbeiten). Andere Währungen werden in %1$s umgerechnet.', 'Inserisci quanto hai pagato nella scheda di ogni gioco (✏ Modifica dati). Le altre valute sono convertite in %1$s.', 'Coloque quanto pagou na ficha de cada jogo (✏ Editar dados). Outras moedas são convertidas para %1$s.')
s('ins_cost_total', '%1$s spent · %2$s played · %3$s per hour', '%1$s gastados · %2$s jugadas · %3$s por hora', '%1$s dépensés · %2$s jouées · %3$s par heure', '%1$s ausgegeben · %2$s gespielt · %3$s pro Stunde', '%1$s spesi · %2$s giocate · %3$s all’ora', '%1$s gastos · %2$s jogadas · %3$s por hora')
s('ins_best_value', 'Best value', 'Mejor aprovechados', 'Les plus rentables', 'Am meisten wert', 'I più sfruttati', 'Mais aproveitados')
s('ins_worst_value', 'Most expensive per hour', 'Más caros por hora', 'Les plus chers par heure', 'Am teuersten pro Stunde', 'I più cari all’ora', 'Mais caros por hora')
s('ins_cost_skipped', '%1$d without exchange rate (no connection).', '%1$d sin cambio de moneda (sin conexión).', '%1$d sans taux de change (pas de connexion).', '%1$d ohne Wechselkurs (keine Verbindung).', '%1$d senza tasso di cambio (nessuna connessione).', '%1$d sem câmbio (sem conexão).', ptPT='%1$d sem câmbio (sem ligação).')
s('pad_space', 'Space', 'Espacio', 'Espace', 'Leerzeichen', 'Spazio', 'Espaço')
s('pad_done', 'Done', 'Listo', 'OK', 'Fertig', 'Fatto', 'Pronto')
s('pad_legend', 'Ⓐ type · Ⓑ delete · Ⓧ space · Ⓨ capital · L1/R1 move · Select symbols · Start done', 'Ⓐ escribir · Ⓑ borrar · Ⓧ espacio · Ⓨ mayúscula · L1/R1 mover · Select símbolos · Start listo', 'Ⓐ écrire · Ⓑ effacer · Ⓧ espace · Ⓨ majuscule · L1/R1 déplacer · Select symboles · Start OK', 'Ⓐ tippen · Ⓑ löschen · Ⓧ Leerzeichen · Ⓨ groß · L1/R1 bewegen · Select Symbole · Start fertig', 'Ⓐ scrivi · Ⓑ cancella · Ⓧ spazio · Ⓨ maiuscola · L1/R1 sposta · Select simboli · Start fatto', 'Ⓐ escrever · Ⓑ apagar · Ⓧ espaço · Ⓨ maiúscula · L1/R1 mover · Select símbolos · Start pronto')
s('pad_legend_numeric', 'Ⓐ type · Ⓑ delete · Start done', 'Ⓐ escribir · Ⓑ borrar · Start listo', 'Ⓐ écrire · Ⓑ effacer · Start OK', 'Ⓐ tippen · Ⓑ löschen · Start fertig', 'Ⓐ scrivi · Ⓑ cancella · Start fatto', 'Ⓐ escrever · Ⓑ apagar · Start pronto')
s('auto_backup_title', 'Automatic backups', 'Copias automáticas', 'Sauvegardes automatiques', 'Automatische Sicherungen', 'Backup automatici', 'Cópias automáticas')
s('auto_backup_switch', 'Make automatic backups', 'Hacer copias automáticas', 'Faire des sauvegardes automatiques', 'Automatisch sichern', 'Fai backup automatici', 'Fazer cópias automáticas')
s('auto_backup_hint', 'Repisa saves a backup on its own: after you play, after you change something (at most one every 10 minutes) and once a day. It keeps the last %1$d: when they are all used, the new one overwrites the oldest.', 'Repisa guarda una copia sola: al terminar de jugar, después de cambiar algo (como mucho una cada 10 minutos) y una vez al día. Se guardan las últimas %1$d: cuando están todas, la nueva se escribe encima de la más antigua.', 'Repisa fait une sauvegarde toute seule : après avoir joué, après une modification (au plus une toutes les 10 minutes) et une fois par jour. Elle garde les %1$d dernières : quand tout est plein, la nouvelle remplace la plus ancienne.', 'Repisa sichert von selbst: nach dem Spielen, nach Änderungen (höchstens alle 10 Minuten) und einmal am Tag. Die letzten %1$d bleiben: Sind alle belegt, überschreibt die neue die älteste.', 'Repisa fa un backup da sola: dopo aver giocato, dopo una modifica (al massimo uno ogni 10 minuti) e una volta al giorno. Tiene gli ultimi %1$d: quando sono tutti occupati, il nuovo sovrascrive il più vecchio.', 'A Repisa faz uma cópia sozinha: ao terminar de jogar, depois de mudar algo (no máximo uma a cada 10 minutos) e uma vez por dia. Guarda as últimas %1$d: quando estão todas ocupadas, a nova substitui a mais antiga.')
s('auto_backup_keep', 'How many to keep', 'Cuántas guardar', 'Combien garder', 'Wie viele behalten', 'Quanti tenerne', 'Quantas guardar')
s('auto_backup_inside', 'Saved inside Repisa (they are lost if you uninstall the app).', 'Se guardan dentro de Repisa (se pierden si desinstalas la app).', 'Enregistrées dans Repisa (perdues si vous désinstallez l’app).', 'In Repisa gespeichert (gehen beim Deinstallieren verloren).', 'Salvati dentro Repisa (si perdono se disinstalli l’app).', 'Guardadas dentro da Repisa (perdem-se se desinstalar a app).')
s('auto_backup_folder', 'Also in: %1$s', 'También en: %1$s', 'Aussi dans : %1$s', 'Auch in: %1$s', 'Anche in: %1$s', 'Também em: %1$s')
s('auto_backup_pick_folder', 'Also save in a folder', 'Guardar también en una carpeta', 'Enregistrer aussi dans un dossier', 'Auch in einem Ordner speichern', 'Salva anche in una cartella', 'Guardar também numa pasta')
s('auto_backup_folder_hint', 'In a folder of yours (for example Documents) they survive even if you uninstall Repisa or reset the console.', 'En una carpeta tuya (por ejemplo Documentos) sobreviven aunque desinstales Repisa o restablezcas la consola.', 'Dans un de vos dossiers (par exemple Documents), elles survivent même si vous désinstallez Repisa ou réinitialisez la console.', 'In einem eigenen Ordner (z. B. Dokumente) bleiben sie, auch wenn du Repisa deinstallierst oder die Konsole zurücksetzt.', 'In una tua cartella (per esempio Documenti) restano anche se disinstalli Repisa o ripristini la console.', 'Numa pasta sua (por exemplo Documentos) sobrevivem mesmo que desinstale a Repisa ou reponha a consola.')
s('auto_backup_remove_folder', 'Remove folder', 'Quitar carpeta', 'Retirer le dossier', 'Ordner entfernen', 'Rimuovi cartella', 'Remover pasta')
s('auto_backup_now', 'Make one now', 'Hacer una ahora', 'En faire une maintenant', 'Jetzt eine machen', 'Fanne uno ora', 'Fazer uma agora')
s('auto_backup_none', 'No automatic backups yet.', 'Todavía no hay copias automáticas.', 'Pas encore de sauvegarde automatique.', 'Noch keine automatischen Sicherungen.', 'Ancora nessun backup automatico.', 'Ainda não há cópias automáticas.')
s('auto_backup_restore', 'Restore', 'Restaurar', 'Restaurer', 'Wiederherstellen', 'Ripristina', 'Restaurar')
s('auto_backup_restore_q', 'Restore the backup from %1$s?', '¿Restaurar la copia del %1$s?', 'Restaurer la sauvegarde du %1$s ?', 'Sicherung vom %1$s wiederherstellen?', 'Ripristinare il backup del %1$s?', 'Restaurar a cópia de %1$s?')
s('auto_backup_restore_text', 'It is merged with what you have now (nothing is deleted). First, Repisa saves a backup of how everything is now, in case you want to go back.', 'Se une con lo que tienes ahora (no se borra nada). Antes, Repisa guarda una copia de cómo está todo ahora, por si quieres volver atrás.', 'Elle est fusionnée avec ce que vous avez (rien n’est supprimé). Avant, Repisa sauvegarde l’état actuel, au cas où vous voudriez revenir en arrière.', 'Sie wird mit dem Aktuellen zusammengeführt (nichts wird gelöscht). Vorher sichert Repisa den jetzigen Stand, falls du zurück willst.', 'Viene unito a ciò che hai ora (non si cancella nulla). Prima, Repisa salva lo stato attuale, nel caso tu voglia tornare indietro.', 'Junta-se ao que tem agora (nada é apagado). Antes, a Repisa guarda uma cópia de como está tudo agora, caso queira voltar atrás.')
s('auto_reason_play', 'after playing %1$s', 'después de jugar %1$s', 'après avoir joué à %1$s', 'nach dem Spielen von %1$s', 'dopo aver giocato a %1$s', 'depois de jogar %1$s')
s('auto_reason_edit', 'after changes', 'después de cambios', 'après des modifications', 'nach Änderungen', 'dopo modifiche', 'depois de alterações')
s('auto_reason_daily', 'daily backup', 'copia diaria', 'sauvegarde quotidienne', 'tägliche Sicherung', 'backup giornaliero', 'cópia diária')
s('auto_reason_manual', 'made by you', 'hecha a mano', 'faite à la main', 'von dir erstellt', 'fatto a mano', 'feita à mão')
s('auto_reason_before_restore', 'before restoring', 'antes de restaurar', 'avant de restaurer', 'vor dem Wiederherstellen', 'prima di ripristinare', 'antes de restaurar')
s('auto_backup_saved', 'Backup saved', 'Copia guardada', 'Sauvegarde enregistrée', 'Sicherung gespeichert', 'Backup salvato', 'Cópia guardada')
s('auto_backup_skipped_small', 'The automatic backup was not made: the library has far fewer games than in the previous backups (so they are not overwritten). You can make one by hand.', 'No se hizo la copia automática: la biblioteca tiene muchos menos juegos que en las copias anteriores (para no reescribirlas). Puedes hacer una a mano.', 'La sauvegarde automatique n’a pas été faite : la bibliothèque a bien moins de jeux que dans les précédentes (pour ne pas les écraser). Vous pouvez en faire une à la main.', 'Die automatische Sicherung wurde nicht gemacht: Die Bibliothek hat viel weniger Spiele als in den vorherigen (damit sie nicht überschrieben werden). Du kannst eine von Hand machen.', 'Il backup automatico non è stato fatto: la libreria ha molti meno giochi che nei backup precedenti (per non sovrascriverli). Puoi farne uno a mano.', 'A cópia automática não foi feita: a biblioteca tem muito menos jogos do que nas cópias anteriores (para não as substituir). Pode fazer uma à mão.')
s('genre_create', 'Create genre', 'Crear género', 'Créer un genre', 'Genre erstellen', 'Crea genere', 'Criar gênero', ptPT='Criar género')
s('genre_new_name', 'New genre', 'Género nuevo', 'Nouveau genre', 'Neues Genre', 'Nuovo genere', 'Novo gênero', ptPT='Novo género')
s('genre_add', 'Add', 'Añadir', 'Ajouter', 'Hinzufügen', 'Aggiungi', 'Adicionar')
s('genre_bulk_title', 'Genres for %1$d games', 'Géneros para %1$d juegos', 'Genres pour %1$d jeux', 'Genres für %1$d Spiele', 'Generi per %1$d giochi', 'Gêneros para %1$d jogos', ptPT='Géneros para %1$d jogos')
s('genre_bulk_hint', 'Tap a genre to add it to all of them (tap again to remove it). “–” means only some have it.', 'Toca un género para ponérselo a todos (otra vez para quitarlo). «–» quiere decir que solo lo tienen algunos.', 'Touchez un genre pour l’ajouter à tous (encore pour l’enlever). « – » : seuls certains l’ont.', 'Tippe ein Genre an, um es allen zu geben (nochmal zum Entfernen). „–“ heißt: nur manche haben es.', 'Tocca un genere per darlo a tutti (di nuovo per toglierlo). «–» vuol dire che solo alcuni ce l’hanno.', 'Toque num gênero para pô-lo em todos (outra vez para tirar). «–» quer dizer que só alguns o têm.')
s('genre_added_to', '%1$s added to %2$s', '%1$s añadido a %2$s', '%1$s ajouté à %2$s', '%1$s zu %2$s hinzugefügt', '%1$s aggiunto a %2$s', '%1$s adicionado a %2$s')
s('genre_removed_from', '%1$s removed from %2$s', '%1$s quitado de %2$s', '%1$s retiré de %2$s', '%1$s aus %2$s entfernt', '%1$s tolto da %2$s', '%1$s removido de %2$s')
s('genre_custom_title', 'Your genres', 'Géneros propios', 'Vos genres', 'Eigene Genres', 'Generi tuoi', 'Gêneros próprios', ptPT='Géneros próprios')
s('genre_custom_hint', 'To classify games your way («Cozy», «To play with friends», «Short»...). They appear when you choose genres, in shelves by genre and in smart collections, and they are not lost when syncing.', 'Para clasificar los juegos a tu manera («Relajantes», «Para jugar con amigos», «Cortos»...). Salen al elegir géneros, en las repisas por género y en las colecciones inteligentes, y no se pierden al sincronizar.', 'Pour classer les jeux à votre façon (« Relaxants », « Entre amis », « Courts »...). Ils apparaissent au choix des genres, dans les étagères par genre et les collections intelligentes, et ne se perdent pas à la synchronisation.', 'Um Spiele auf deine Art zu ordnen („Entspannt“, „Mit Freunden“, „Kurz“...). Sie erscheinen bei der Genre-Auswahl, in Regalen nach Genre und in smarten Sammlungen und gehen beim Synchronisieren nicht verloren.', 'Per classificare i giochi a modo tuo («Rilassanti», «Con amici», «Brevi»...). Compaiono nella scelta dei generi, negli scaffali per genere e nelle raccolte intelligenti, e non si perdono sincronizzando.', 'Para classificar os jogos à sua maneira («Relaxantes», «Para jogar com amigos», «Curtos»...). Aparecem ao escolher gêneros, nas estantes por gênero e nas coleções inteligentes, e não se perdem ao sincronizar.')
s('genre_custom_none', 'You haven’t created any yet. You can also create them from a game’s card (Edit details) or by selecting several games.', 'Todavía no has creado ninguno. También se crean desde la ficha de un juego (Editar datos) o seleccionando varios juegos.', 'Aucun pour l’instant. On peut aussi en créer depuis la fiche d’un jeu (Modifier les infos) ou en sélectionnant plusieurs jeux.', 'Noch keine. Du kannst sie auch in der Karte eines Spiels (Daten bearbeiten) oder bei Auswahl mehrerer Spiele erstellen.', 'Ancora nessuno. Si creano anche dalla scheda di un gioco (Modifica dati) o selezionando più giochi.', 'Ainda não criou nenhum. Também se criam na ficha de um jogo (Editar dados) ou selecionando vários jogos.')
s('genre_delete_q', 'Delete the genre %1$s?', '¿Borrar el género %1$s?', 'Supprimer le genre %1$s ?', 'Genre %1$s löschen?', 'Eliminare il genere %1$s?', 'Apagar o gênero %1$s?', ptPT='Apagar o género %1$s?')
s('genre_delete_text', 'It is removed from all the games that have it. The games stay as they are.', 'Se quita de todos los juegos que lo tienen. Los juegos se quedan como están.', 'Il est retiré de tous les jeux qui l’ont. Les jeux restent tels quels.', 'Es wird von allen Spielen entfernt, die es haben. Die Spiele bleiben, wie sie sind.', 'Viene tolto da tutti i giochi che lo hanno. I giochi restano come sono.', 'É removido de todos os jogos que o têm. Os jogos ficam como estão.')
s('stats_tab_years', 'Years', 'Años', 'Années', 'Jahre', 'Anni', 'Anos')
s('years_title', 'One year against another', 'Un año contra otro', 'Une année contre une autre', 'Ein Jahr gegen ein anderes', 'Un anno contro un altro', 'Um ano contra outro')
s('years_hint', 'Hours and sessions are those measured by Repisa (opening games from here). For years before Repisa, Steam and Epic only give the last day you played each game.', 'Las horas y partidas son las que mide Repisa (abriendo los juegos desde aquí). De los años antes de Repisa, Steam y Epic solo dan el último día que jugaste cada juego.', 'Les heures et sessions sont celles mesurées par Repisa (en lançant les jeux d’ici). Pour les années avant Repisa, Steam et Epic ne donnent que le dernier jour joué.', 'Stunden und Sitzungen misst Repisa (beim Start von hier). Für Jahre vor Repisa liefern Steam und Epic nur den letzten Spieltag jedes Spiels.', 'Ore e sessioni sono quelle misurate da Repisa (avviando i giochi da qui). Per gli anni prima di Repisa, Steam ed Epic danno solo l’ultimo giorno giocato.', 'As horas e sessões são as medidas pela Repisa (abrindo os jogos por aqui). Dos anos antes da Repisa, a Steam e a Epic só dão o último dia em que jogou cada jogo.')
s('years_compare', '%1$d vs %2$d', '%1$d frente a %2$d', '%1$d face à %2$d', '%1$d gegen %2$d', '%1$d contro %2$d', '%1$d contra %2$d')
s('years_days', 'Days played', 'Días jugados', 'Jours joués', 'Spieltage', 'Giorni giocati', 'Dias jogados')
s('years_streak', 'Longest streak', 'Racha más larga', 'Plus longue série', 'Längste Serie', 'Serie più lunga', 'Maior sequência')
s('years_sessions', 'Sessions', 'Partidas', 'Sessions', 'Sitzungen', 'Sessioni', 'Sessões')
s('years_games', 'Games played', 'Juegos jugados', 'Jeux joués', 'Gespielte Spiele', 'Giochi giocati', 'Jogos jogados')
s('years_started', 'Games started', 'Juegos estrenados', 'Jeux commencés', 'Begonnene Spiele', 'Giochi iniziati', 'Jogos estreados')
s('years_abandoned', 'Dropped', 'Abandonados', 'Abandonnés', 'Abgebrochen', 'Abbandonati', 'Abandonados')
s('years_rated', 'Games rated', 'Juegos calificados', 'Jeux notés', 'Bewertete Spiele', 'Giochi valutati', 'Jogos avaliados')
s('years_top_genre', 'Genre of the year', 'Género del año', 'Genre de l’année', 'Genre des Jahres', 'Genere dell’anno', 'Gênero do ano', ptPT='Género do ano')
s('years_top_game', 'Most played', 'El más jugado', 'Le plus joué', 'Am meisten gespielt', 'Il più giocato', 'O mais jogado')
s('years_busiest_month', 'Month you played most', 'Mes que más jugaste', 'Mois le plus joué', 'Meistgespielter Monat', 'Mese più giocato', 'Mês em que mais jogou')
s('card_title', 'Share card', 'Compartir ficha', 'Partager la fiche', 'Karte teilen', 'Condividi scheda', 'Compartilhar ficha', ptPT='Partilhar ficha')
s('card_with_aspects', 'Aspects', 'Aspectos', 'Aspects', 'Aspekte', 'Aspetti', 'Aspetos')
s('card_with_review', 'Review', 'Reseña', 'Critique', 'Rezension', 'Recensione', 'Crítica')
s('card_my_score', 'my score (out of %1$d)', 'mi nota (de %1$d)', 'ma note (sur %1$d)', 'meine Wertung (von %1$d)', 'il mio voto (su %1$d)', 'minha nota (de %1$d)', ptPT='a minha nota (de %1$d)')
s('card_share_text_rated', 'My review of %1$s: %2$s/%3$d (made with Repisa)', 'Mi reseña de %1$s: %2$s/%3$d (hecha con Repisa)', 'Ma critique de %1$s : %2$s/%3$d (faite avec Repisa)', 'Meine Rezension zu %1$s: %2$s/%3$d (mit Repisa)', 'La mia recensione di %1$s: %2$s/%3$d (fatta con Repisa)', 'Minha crítica de %1$s: %2$s/%3$d (feita com a Repisa)', ptPT='A minha crítica de %1$s: %2$s/%3$d (feita com a Repisa)')
s('card_share_text', '%1$s in my library (made with Repisa)', '%1$s en mi biblioteca (hecha con Repisa)', '%1$s dans ma bibliothèque (faite avec Repisa)', '%1$s in meiner Bibliothek (mit Repisa)', '%1$s nella mia libreria (fatta con Repisa)', '%1$s na minha biblioteca (feita com a Repisa)')
s('menu_diagnostics', 'Diagnostics', 'Diagnóstico', 'Diagnostic', 'Diagnose', 'Diagnostica', 'Diagnóstico')
s('menu_diagnostics_sub', 'Status of each service, folders and games not identified', 'Estado de cada servicio, carpetas y juegos sin identificar', 'État de chaque service, dossiers et jeux non identifiés', 'Status jedes Dienstes, Ordner und nicht erkannte Spiele', 'Stato di ogni servizio, cartelle e giochi non identificati', 'Estado de cada serviço, pastas e jogos não identificados')
s('diag_hint', 'Repisa depends on many services. Here you see how each one responded the last time it was used, with the exact error if it failed.', 'Repisa depende de muchos servicios. Aquí ves cómo respondió cada uno la última vez que se usó, con el error concreto si falló.', 'Repisa dépend de nombreux services. Voici comment chacun a répondu la dernière fois, avec l’erreur exacte en cas d’échec.', 'Repisa hängt von vielen Diensten ab. Hier siehst du, wie jeder zuletzt geantwortet hat, mit dem genauen Fehler.', 'Repisa dipende da molti servizi. Qui vedi come ha risposto ognuno l’ultima volta, con l’errore esatto se ha fallito.', 'A Repisa depende de muitos serviços. Aqui vê como cada um respondeu da última vez, com o erro exato se falhou.')
s('diag_check_now', 'Check now', 'Comprobar ahora', 'Vérifier maintenant', 'Jetzt prüfen', 'Controlla ora', 'Verificar agora')
s('diag_checking', 'Checking…', 'Comprobando…', 'Vérification…', 'Prüfe…', 'Controllo…', 'A verificar…', ptBR='Verificando…')
s('diag_copy', 'Copy report', 'Copiar informe', 'Copier le rapport', 'Bericht kopieren', 'Copia rapporto', 'Copiar relatório')
s('diag_copied', 'Report copied', 'Informe copiado', 'Rapport copié', 'Bericht kopiert', 'Rapporto copiato', 'Relatório copiado')
s('diag_last_sync', 'Last sync: %1$s', 'Última sincronización: %1$s', 'Dernière synchronisation : %1$s', 'Letzte Synchronisierung: %1$s', 'Ultima sincronizzazione: %1$s', 'Última sincronização: %1$s')
s('diag_ok', 'Working', 'Funciona', 'Fonctionne', 'Funktioniert', 'Funziona', 'Funciona')
s('diag_not_configured', 'Not set up', 'No configurado', 'Non configuré', 'Nicht eingerichtet', 'Non configurato', 'Não configurado')
s('diag_never', 'Not checked yet', 'Sin comprobar todavía', 'Pas encore vérifié', 'Noch nicht geprüft', 'Non ancora controllato', 'Ainda não verificado')
s('diag_up_to_date', 'you are up to date', 'estás al día', 'vous êtes à jour', 'du bist aktuell', 'sei aggiornato', 'está atualizado')
s('diag_new_version', 'new version: %1$s', 'hay versión nueva: %1$s', 'nouvelle version : %1$s', 'neue Version: %1$s', 'nuova versione: %1$s', 'nova versão: %1$s')
s('diag_last_ok', 'last OK %1$s', 'última vez bien %1$s', 'dernier OK %1$s', 'zuletzt OK %1$s', 'ultimo OK %1$s', 'última vez bem %1$s')
s('diag_counts', '%1$s, %2$s (this session)', '%1$s, %2$s (desde que abriste Repisa)', '%1$s, %2$s (cette session)', '%1$s, %2$s (diese Sitzung)', '%1$s, %2$s (questa sessione)', '%1$s, %2$s (desde que abriu a Repisa)')
s('diag_req_one', '%1$d request', '%1$d consulta', '%1$d requête', '%1$d Anfrage', '%1$d richiesta', '%1$d consulta')
s('diag_req_other', '%1$d requests', '%1$d consultas', '%1$d requêtes', '%1$d Anfragen', '%1$d richieste', '%1$d consultas')
s('diag_fail_one', '%1$d failed', '%1$d falló', '%1$d échec', '%1$d fehlgeschlagen', '%1$d fallita', '%1$d falhou')
s('diag_fail_other', '%1$d failed', '%1$d fallaron', '%1$d échecs', '%1$d fehlgeschlagen', '%1$d fallite', '%1$d falharam')
s('diag_just_now', 'just now', 'ahora mismo', "à l'instant", 'gerade eben', 'proprio ora', 'agora mesmo')
s('diag_no_internet', 'No internet connection', 'Sin conexión a internet', 'Pas de connexion internet', 'Keine Internetverbindung', 'Nessuna connessione a internet', 'Sem ligação à internet', ptBR='Sem conexão com a internet')
s('diag_timeout', 'Not responding (timed out)', 'No responde (tiempo agotado)', 'Ne répond pas (délai dépassé)', 'Antwortet nicht (Zeitüberschreitung)', 'Non risponde (tempo scaduto)', 'Não responde (tempo esgotado)')
s('diag_ssl', 'Secure connection error (SSL)', 'Error de conexión segura (SSL)', 'Erreur de connexion sécurisée (SSL)', 'Fehler bei sicherer Verbindung (SSL)', 'Errore di connessione sicura (SSL)', 'Erro de ligação segura (SSL)', ptBR='Erro de conexão segura (SSL)')
s('diag_401', 'Session expired or key not valid (401)', 'Sesión caducada o clave no válida (401)', 'Session expirée ou clé invalide (401)', 'Sitzung abgelaufen oder Schlüssel ungültig (401)', 'Sessione scaduta o chiave non valida (401)', 'Sessão expirada ou chave inválida (401)')
s('diag_403', 'Access denied (403)', 'Acceso denegado (403)', 'Accès refusé (403)', 'Zugriff verweigert (403)', 'Accesso negato (403)', 'Acesso negado (403)')
s('diag_429', 'Too many requests: wait a few minutes (429)', 'Demasiadas consultas: espera unos minutos (429)', 'Trop de requêtes : attendez quelques minutes (429)', 'Zu viele Anfragen: warte ein paar Minuten (429)', 'Troppe richieste: attendi qualche minuto (429)', 'Demasiados pedidos: espere uns minutos (429)')
s('diag_5xx', 'The service is failing (%1$s)', 'El servicio está fallando (%1$s)', 'Le service a un problème (%1$s)', 'Der Dienst hat Probleme (%1$s)', 'Il servizio ha problemi (%1$s)', 'O serviço está com falhas (%1$s)')
s('diag_http', 'Unexpected response (%1$s)', 'Respuesta inesperada (%1$s)', 'Réponse inattendue (%1$s)', 'Unerwartete Antwort (%1$s)', 'Risposta inattesa (%1$s)', 'Resposta inesperada (%1$s)')
s('diag_session_expired', 'Session expired: link the account again', 'Sesión caducada: vuelve a vincular la cuenta', 'Session expirée : reliez le compte', 'Sitzung abgelaufen: Konto neu verknüpfen', 'Sessione scaduta: ricollega l’account', 'Sessão expirada: volte a vincular a conta')
s('diag_bad_key', 'User or key not valid', 'Usuario o clave no válidos', 'Utilisateur ou clé invalide', 'Benutzer oder Schlüssel ungültig', 'Utente o chiave non validi', 'Utilizador ou chave inválidos', ptBR='Usuário ou chave inválidos')
s('diag_folders_unreadable', 'A folder could not be read (Android permission lost or SD card removed)', 'Alguna carpeta no se pudo leer (permiso de Android perdido o tarjeta sacada)', 'Un dossier n’a pas pu être lu (autorisation Android perdue ou carte SD retirée)', 'Ein Ordner konnte nicht gelesen werden (Android-Berechtigung weg oder SD-Karte entfernt)', 'Una cartella non è leggibile (permesso Android perso o scheda SD rimossa)', 'Uma pasta não pôde ser lida (permissão do Android perdida ou cartão SD retirado)')
s('diag_private_repo', 'Versions are not visible (private repository)', 'No se ven las versiones (repositorio privado)', 'Versions non visibles (dépôt privé)', 'Versionen nicht sichtbar (privates Repository)', 'Versioni non visibili (repository privato)', 'Versões não visíveis (repositório privado)')
s('diag_error', 'Error: %1$s', 'Error: %1$s', 'Erreur : %1$s', 'Fehler: %1$s', 'Errore: %1$s', 'Erro: %1$s')
s('diag_steam_family', 'Steam Family', 'Familia de Steam', 'Famille Steam', 'Steam-Familie', 'Famiglia Steam', 'Família Steam')
s('diag_use_steam', 'Library, hours, achievements and wishlist', 'Biblioteca, horas, logros y lista de deseos', 'Bibliothèque, heures, succès et liste de souhaits', 'Bibliothek, Stunden, Erfolge und Wunschliste', 'Libreria, ore, obiettivi e lista desideri', 'Biblioteca, horas, conquistas e lista de desejos')
s('diag_use_family', 'Games shared by your family group', 'Juegos prestados por tu grupo familiar', 'Jeux partagés par votre groupe familial', 'Von deiner Familie geteilte Spiele', 'Giochi condivisi dal gruppo famiglia', 'Jogos partilhados pelo grupo familiar')
s('diag_use_epic', 'Library and hours', 'Biblioteca y horas', 'Bibliothèque et heures', 'Bibliothek und Stunden', 'Libreria e ore', 'Biblioteca e horas')
s('diag_use_emulators', 'ROM folders, ES-DE, RetroArch and Cocoon', 'Carpetas de ROMs, ES-DE, RetroArch y Cocoon', 'Dossiers ROM, ES-DE, RetroArch et Cocoon', 'ROM-Ordner, ES-DE, RetroArch und Cocoon', 'Cartelle ROM, ES-DE, RetroArch e Cocoon', 'Pastas de ROMs, ES-DE, RetroArch e Cocoon')
s('diag_use_ra', 'Emulator achievements', 'Logros de emuladores', 'Succès des émulateurs', 'Emulator-Erfolge', 'Obiettivi degli emulatori', 'Conquistas de emuladores')
s('diag_use_sgdb', 'Covers (with your key)', 'Carátulas (con tu clave)', 'Jaquettes (avec votre clé)', 'Cover (mit deinem Schlüssel)', 'Copertine (con la tua chiave)', 'Capas (com a sua chave)')
s('diag_use_covers', 'Box covers', 'Carátulas de las cajas', 'Jaquettes des boîtes', 'Box-Cover', 'Copertine delle scatole', 'Capas das caixas')
s('diag_use_metacritic', 'Press and user scores', 'Notas de prensa y usuarios', 'Notes presse et joueurs', 'Presse- und Nutzerwertungen', 'Voti di stampa e utenti', 'Notas da imprensa e utilizadores')
s('diag_use_hltb', 'How long each game lasts', 'Cuánto dura cada juego', 'Durée de chaque jeu', 'Wie lange jedes Spiel dauert', 'Quanto dura ogni gioco', 'Quanto dura cada jogo')
s('diag_use_wikidata', 'Genre, studio, year and names in other languages', 'Género, estudio, año y nombres en otros idiomas', 'Genre, studio, année et noms', 'Genre, Studio, Jahr und Namen', 'Genere, studio, anno e nomi', 'Gênero, estúdio, ano e nomes')
s('diag_use_wikipedia', 'Covers of new games', 'Carátulas de juegos nuevos', 'Jaquettes des nouveaux jeux', 'Cover neuer Spiele', 'Copertine di giochi nuovi', 'Capas de jogos novos')
s('diag_use_wishlist', 'Prices and price drop alerts', 'Precios y avisos de rebajas', 'Prix et alertes de baisse', 'Preise und Preisalarme', 'Prezzi e avvisi di sconto', 'Preços e avisos de descontos')
s('diag_use_cheapshark', 'Other stores and all-time low', 'Otras tiendas y mínimo histórico', 'Autres boutiques et plus bas historique', 'Andere Shops und Tiefstpreis', 'Altri negozi e minimo storico', 'Outras lojas e mínimo histórico')
s('diag_use_rates', 'Currency exchange', 'Cambio de moneda', 'Taux de change', 'Wechselkurse', 'Cambio valuta', 'Câmbio')
s('diag_use_github', 'Repisa updates', 'Actualizaciones de Repisa', 'Mises à jour de Repisa', 'Repisa-Updates', 'Aggiornamenti di Repisa', 'Atualizações da Repisa')
s('diag_wishlist_note', 'The wishlist check every 6 hours is approximate: Android may delay background tasks to save battery.', 'La revisión de la lista de deseos cada 6 horas es aproximada: Android puede retrasar las tareas en segundo plano para ahorrar batería.', 'La vérification toutes les 6 heures est approximative : Android peut retarder les tâches de fond pour économiser la batterie.', 'Die Prüfung alle 6 Stunden ist ungefähr: Android kann Hintergrundaufgaben zum Akkusparen verzögern.', 'Il controllo ogni 6 ore è approssimativo: Android può ritardare le attività in background per risparmiare batteria.', 'A verificação a cada 6 horas é aproximada: o Android pode atrasar tarefas em segundo plano para poupar bateria.')
s('diag_folders', 'Folders', 'Carpetas', 'Dossiers', 'Ordner', 'Cartelle', 'Pastas')
s('diag_no_folders', 'No folders chosen.', 'No hay carpetas elegidas.', 'Aucun dossier choisi.', 'Keine Ordner gewählt.', 'Nessuna cartella scelta.', 'Nenhuma pasta escolhida.')
s('diag_folder_ok', 'access granted', 'acceso concedido', 'accès autorisé', 'Zugriff erlaubt', 'accesso concesso', 'acesso concedido')
s('diag_folder_lost', 'no access: choose it again', 'sin acceso: vuelve a elegirla', 'pas d’accès : choisissez-le à nouveau', 'kein Zugriff: neu wählen', 'nessun accesso: sceglila di nuovo', 'sem acesso: escolha-a outra vez')
s('diag_unidentified', 'Games not identified', 'Juegos sin identificar', 'Jeux non identifiés', 'Nicht erkannte Spiele', 'Giochi non identificati', 'Jogos não identificados')
s('diag_unidentified_hint', 'Already searched in every source without luck. You can fix them from their card (Search cover / Edit details).', 'Ya se buscaron en todas las fuentes sin suerte. Puedes arreglarlos desde su ficha (Buscar carátula / Editar datos).', 'Déjà cherchés partout sans succès. Corrigez-les depuis leur fiche (Chercher une jaquette / Modifier les infos).', 'Überall gesucht, ohne Erfolg. Korrigiere sie in ihrer Karte (Cover suchen / Daten bearbeiten).', 'Già cercati ovunque senza fortuna. Puoi sistemarli dalla scheda (Cerca copertina / Modifica dati).', 'Já procurados em todas as fontes sem sorte. Pode corrigi-los na ficha (Procurar capa / Editar dados).')
s('diag_no_cover', 'Without cover: %1$d', 'Sin carátula: %1$d', 'Sans jaquette : %1$d', 'Ohne Cover: %1$d', 'Senza copertina: %1$d', 'Sem capa: %1$d')
s('diag_no_data', 'Without genre, year or studio: %1$d', 'Sin género, año ni estudio: %1$d', 'Sans genre, année ni studio : %1$d', 'Ohne Genre, Jahr oder Studio: %1$d', 'Senza genere, anno né studio: %1$d', 'Sem gênero, ano nem estúdio: %1$d', ptPT='Sem género, ano nem estúdio: %1$d')
s('update_bad_signature', 'The download is not signed by Repisa: it was deleted and not installed.', 'La descarga no está firmada por Repisa: se ha borrado y no se instala.', 'Le téléchargement n’est pas signé par Repisa : il a été supprimé.', 'Der Download ist nicht von Repisa signiert: Er wurde gelöscht.', 'Il download non è firmato da Repisa: è stato eliminato.', 'A transferência não está assinada pela Repisa: foi apagada e não se instala.', ptBR='O download não está assinado pela Repisa: foi apagado e não será instalado.')
s('setting_compact_list', 'Compact list', 'Lista compacta', 'Liste compacte', 'Kompakte Liste', 'Elenco compatto', 'Lista compacta')
s('setting_compact_list_hint', 'Your library in rows (small box, name, system, status, score, achievements and hours) instead of boxes on shelves. Same shelves, sorting and controls.',
  'Tu biblioteca en filas (caja pequeña, nombre, consola, estado, nota, logros y horas) en vez de cajas en repisas. Mismas repisas, orden y controles.',
  'Ta bibliothèque en lignes (petite boîte, nom, console, statut, note, succès et heures) au lieu de boîtes sur des étagères. Mêmes étagères, tri et commandes.',
  'Deine Bibliothek in Zeilen (kleine Hülle, Name, System, Status, Note, Erfolge und Stunden) statt Hüllen in Regalen. Gleiche Regale, Sortierung und Steuerung.',
  'La tua libreria in righe (custodia piccola, nome, console, stato, voto, obiettivi e ore) invece di custodie sugli scaffali. Stessi scaffali, ordine e comandi.',
  'A tua biblioteca em linhas (caixa pequena, nome, consola, estado, nota, conquistas e horas) em vez de caixas em prateleiras. Mesmas prateleiras, ordem e comandos.',
  ptBR='Sua biblioteca em linhas (caixa pequena, nome, console, status, nota, conquistas e horas) em vez de caixas em prateleiras. Mesmas prateleiras, ordem e controles.')
s('years_need_two', 'You only have games played in %1$d so far: when you have two different years, you can compare them here.', 'De momento solo tienes partidas de %1$d: cuando tengas dos años distintos, aquí podrás compararlos.', 'Pour l’instant, tu n’as joué qu’en %1$d : avec deux années différentes, tu pourras les comparer ici.', 'Bisher hast du nur %1$d gespielt: Mit zwei verschiedenen Jahren kannst du sie hier vergleichen.', 'Per ora hai partite solo del %1$d: con due anni diversi potrai confrontarli qui.', 'Por agora só tens jogos de %1$d: quando tiveres dois anos diferentes, poderás compará-los aqui.', ptBR='Por enquanto você só tem jogos de %1$d: quando tiver dois anos diferentes, poderá compará-los aqui.')
s('recap_setting', 'Memories when you play again', 'Recuerdos al volver a jugar', 'Souvenirs en rejouant', 'Erinnerungen beim Weiterspielen', 'Ricordi quando torni a giocare', 'Lembranças ao voltar a jogar')
s('recap_setting_hint', 'While you play, Repisa quietly takes a few screenshots of the game. Next time you open it, the bottom screen shows the best ones with their date and time (“Last time in…”), and then they are deleted. They never leave your console.',
  'Mientras juegas, Repisa hace en silencio algunas capturas del juego. La próxima vez que lo abras, la pantalla de abajo te enseña las mejores con su fecha y hora («La última vez en…») y luego se borran. Nunca salen de tu consola.',
  'Pendant que tu joues, Repisa prend discrètement quelques captures du jeu. La prochaine fois que tu l’ouvres, l’écran du bas montre les meilleures avec leur date et heure (« La dernière fois dans… »), puis elles sont effacées. Elles ne quittent jamais ta console.',
  'Während du spielst, macht Repisa unauffällig ein paar Screenshots vom Spiel. Beim nächsten Start zeigt der untere Bildschirm die besten mit Datum und Uhrzeit („Zuletzt in…“), danach werden sie gelöscht. Sie verlassen nie deine Konsole.',
  'Mentre giochi, Repisa fa in silenzio alcune catture del gioco. La prossima volta che lo apri, lo schermo in basso mostra le migliori con data e ora («L’ultima volta in…») e poi vengono cancellate. Non lasciano mai la tua console.',
  'Enquanto jogas, a Repisa tira em silêncio algumas capturas do jogo. Da próxima vez que o abrires, o ecrã de baixo mostra as melhores com a data e a hora («Da última vez em…») e depois são apagadas. Nunca saem da tua consola.',
  ptBR='Enquanto você joga, a Repisa tira em silêncio algumas capturas do jogo. Na próxima vez que você abrir, a tela de baixo mostra as melhores com data e hora («Da última vez em…») e depois elas são apagadas. Nunca saem do seu console.')
s('recap_filter', 'Filter', 'Filtro', 'Filtre', 'Filter', 'Filtro', 'Filtro')
s('recap_filter_bw', 'Black & white', 'Blanco y negro', 'Noir et blanc', 'Schwarzweiß', 'Bianco e nero', 'Preto e branco')
s('recap_filter_sepia', 'Sepia', 'Sepia', 'Sépia', 'Sepia', 'Seppia', 'Sépia')
s('recap_filter_vintage', 'Old photo', 'Foto antigua', 'Vieille photo', 'Altes Foto', 'Foto d’epoca', 'Foto antiga')
s('recap_filter_color', 'Colour', 'Color', 'Couleur', 'Farbe', 'Colore', 'Cor', enGB='Colour', es419='Color')
s('recap_needs_service', 'The screenshots are taken by Repisa’s accessibility service (the same one that closes games completely). Turn it on so Repisa can make memories.',
  'Las capturas las hace el servicio de accesibilidad de Repisa (el mismo que cierra los juegos del todo). Actívalo para que Repisa pueda guardar recuerdos.',
  'Les captures sont faites par le service d’accessibilité de Repisa (le même qui ferme complètement les jeux). Active-le pour que Repisa garde des souvenirs.',
  'Die Screenshots macht der Bedienungshilfen-Dienst von Repisa (derselbe, der Spiele vollständig beendet). Schalte ihn ein, damit Repisa Erinnerungen speichern kann.',
  'Le catture le fa il servizio di accessibilità di Repisa (lo stesso che chiude del tutto i giochi). Attivalo perché Repisa possa salvare i ricordi.',
  'As capturas são feitas pelo serviço de acessibilidade da Repisa (o mesmo que fecha os jogos por completo). Ativa-o para a Repisa poder guardar lembranças.',
  ptBR='As capturas são feitas pelo serviço de acessibilidade da Repisa (o mesmo que fecha os jogos por completo). Ative-o para a Repisa poder guardar lembranças.')
s('recap_intro', 'Last time in', 'La última vez en', 'La dernière fois dans', 'Zuletzt in', 'L’ultima volta in', 'Da última vez em')
s('source_android', 'Android', 'Android', 'Android', 'Android', 'Android', 'Android')
s('err_android_missing', '%1$s is no longer installed.', '%1$s ya no está instalado.', '%1$s n’est plus installé.', '%1$s ist nicht mehr installiert.', '%1$s non è più installato.', '%1$s já não está instalado.', ptBR='%1$s não está mais instalado.')
s('diag_use_android', 'Installed games and their play time', 'Juegos instalados y su tiempo de juego', 'Jeux installés et leur temps de jeu', 'Installierte Spiele und ihre Spielzeit', 'Giochi installati e il loro tempo di gioco', 'Jogos instalados e o seu tempo de jogo', ptBR='Jogos instalados e seu tempo de jogo')
s('menu_android', 'Android games', 'Juegos de Android', 'Jeux Android', 'Android-Spiele', 'Giochi Android', 'Jogos Android')
s('menu_android_sub', 'Installed games, ports and their play time', 'Juegos instalados, ports y su tiempo de juego', 'Jeux installés, portages et temps de jeu', 'Installierte Spiele, Ports und Spielzeit', 'Giochi installati, port e tempo di gioco', 'Jogos instalados, ports e tempo de jogo')
s('android_switch', 'Show Android games', 'Ver los juegos de Android', 'Afficher les jeux Android', 'Android-Spiele anzeigen', 'Mostra i giochi Android', 'Mostrar os jogos Android')
s('android_hint', 'Games installed on your console (Genshin Impact, ports from Recompa…) go on their own shelf with their hours, even when you open them from the home screen or another app. The ones that say they are games are added on their own; tick the rest below.',
  'Los juegos instalados en tu consola (Genshin Impact, los ports de Recompa…) van a la repisa con sus horas, aunque los abras desde el escritorio u otra app. Los que se declaran juego entran solos; marca abajo los demás.',
  'Les jeux installés sur ta console (Genshin Impact, les portages de Recompa…) vont sur l’étagère avec leurs heures, même si tu les ouvres depuis l’écran d’accueil ou une autre app. Ceux qui se déclarent jeux sont ajoutés seuls ; coche les autres ci-dessous.',
  'Auf deiner Konsole installierte Spiele (Genshin Impact, Ports aus Recompa…) kommen mit ihren Stunden ins Regal, auch wenn du sie vom Startbildschirm oder aus einer anderen App öffnest. Die, die sich als Spiel ausweisen, kommen von selbst; die anderen hakst du unten an.',
  'I giochi installati sulla console (Genshin Impact, i port di Recompa…) vanno sulla mensola con le loro ore, anche se li apri dalla schermata Home o da un’altra app. Quelli che si dichiarano giochi entrano da soli; spunta gli altri qui sotto.',
  'Os jogos instalados na consola (Genshin Impact, os ports da Recompa…) vão para a prateleira com as suas horas, mesmo que os abras no ecrã inicial ou noutra app. Os que se declaram jogos entram sozinhos; marca os outros abaixo.',
  ptBR='Os jogos instalados no console (Genshin Impact, os ports da Recompa…) vão para a prateleira com suas horas, mesmo que você os abra pela tela inicial ou outro app. Os que se declaram jogos entram sozinhos; marque os outros abaixo.')
s('android_needs_usage', 'For their play time, Repisa needs “Usage access” (the same permission as the play time of emulators).', 'Para su tiempo de juego, Repisa necesita «Acceso a datos de uso» (el mismo permiso del tiempo de juego de los emuladores).', 'Pour leur temps de jeu, Repisa a besoin de « Accès aux données d’utilisation » (la même autorisation que pour les émulateurs).', 'Für ihre Spielzeit braucht Repisa „Zugriff auf Nutzungsdaten“ (dieselbe Berechtigung wie für die Spielzeit der Emulatoren).', 'Per il tempo di gioco, Repisa ha bisogno di «Accesso ai dati di utilizzo» (lo stesso permesso del tempo di gioco degli emulatori).', 'Para o tempo de jogo, a Repisa precisa de «Acesso aos dados de utilização» (a mesma autorização do tempo de jogo dos emuladores).', ptBR='Para o tempo de jogo, a Repisa precisa de «Acesso aos dados de uso» (a mesma permissão do tempo de jogo dos emuladores).')
s('android_search', 'Search apps', 'Buscar apps', 'Chercher des apps', 'Apps suchen', 'Cerca app', 'Procurar apps')
s('android_declared', 'says it is a game', 'se declara juego', 'se déclare jeu', 'gibt sich als Spiel aus', 'si dichiara gioco', 'declara-se jogo', ptBR='se declara jogo')
s('android_count', '%1$s on the shelf', '%1$s en la repisa', '%1$s sur l’étagère', '%1$s im Regal', '%1$s sulla mensola', '%1$s na prateleira')
s('android_loading', 'Looking at your apps…', 'Mirando tus apps…', 'Lecture de tes apps…', 'Apps werden gelesen…', 'Lettura delle app…', 'A ver as tuas apps…', ptBR='Lendo seus apps…')
s('launch_not_opened', '%1$s didn’t open (or closed as soon as it started). If it happens again, try opening it from the emulator.',
  '%1$s no llegó a abrirse (o se cerró nada más empezar). Si vuelve a pasar, prueba a abrirlo desde el emulador.',
  '%1$s ne s’est pas ouvert (ou s’est fermé dès le départ). Si cela se reproduit, essayez de l’ouvrir depuis l’émulateur.',
  '%1$s wurde nicht geöffnet (oder hat sich sofort wieder geschlossen). Passiert es wieder, öffne es im Emulator.',
  '%1$s non si è aperto (o si è chiuso appena avviato). Se succede di nuovo, prova ad aprirlo dall’emulatore.',
  '%1$s não chegou a abrir (ou fechou logo ao começar). Se voltar a acontecer, experimente abri-lo a partir do emulador.',
  es419='%1$s no llegó a abrirse (o se cerró apenas empezó). Si vuelve a pasar, prueba abrirlo desde el emulador.',
  ptBR='%1$s não chegou a abrir (ou fechou assim que começou). Se acontecer de novo, tente abri-lo pelo emulador.')
s('err_ps3_not_installed', 'ARMSX3 says %1$s isn’t installed, so it can’t start it. Install it again in ARMSX3 (or scan emulators in Repisa if you removed it).',
  'ARMSX3 dice que %1$s no está instalado, así que no puede abrirlo. Vuelve a instalarlo en ARMSX3 (o escanea los emuladores en Repisa si lo quitaste).',
  'ARMSX3 indique que %1$s n’est pas installé, il ne peut donc pas le lancer. Réinstallez-le dans ARMSX3 (ou analysez les émulateurs dans Repisa si vous l’avez supprimé).',
  'Laut ARMSX3 ist %1$s nicht installiert, daher kann es nicht starten. Installiere es in ARMSX3 erneut (oder scanne in Repisa die Emulatoren, falls du es entfernt hast).',
  'ARMSX3 dice che %1$s non è installato, quindi non può avviarlo. Reinstallalo in ARMSX3 (o analizza gli emulatori in Repisa se l’hai rimosso).',
  'O ARMSX3 diz que %1$s não está instalado, por isso não o consegue abrir. Volta a instalá-lo no ARMSX3 (ou analisa os emuladores no Repisa se o removeste).',
  es419='ARMSX3 dice que %1$s no está instalado, así que no puede abrirlo. Vuelve a instalarlo en ARMSX3 (o escanea los emuladores en Repisa si lo quitaste).',
  ptBR='O ARMSX3 diz que %1$s não está instalado, então não consegue abri-lo. Instale-o de novo no ARMSX3 (ou escaneie os emuladores no Repisa se o removeu).')
s('armsx3_share_off', 'ARMSX3 isn’t sharing the PS3 games you installed from PKG, so Repisa can’t list them. In ARMSX3 turn on Settings > App > Share installed games with other apps, then tap “Scan emulators”.',
  'ARMSX3 no está compartiendo los juegos de PS3 que instalaste desde PKG, así que Repisa no puede verlos. En ARMSX3 activa Settings > App > Share installed games with other apps y luego pulsa «Escanear emuladores».',
  'ARMSX3 ne partage pas les jeux PS3 installés depuis un PKG, Repisa ne peut donc pas les afficher. Dans ARMSX3, activez Settings > App > Share installed games with other apps, puis touchez « Analyser les émulateurs ».',
  'ARMSX3 teilt die per PKG installierten PS3-Spiele nicht, daher kann Repisa sie nicht anzeigen. Aktiviere in ARMSX3 Settings > App > Share installed games with other apps und tippe dann auf „Emulatoren scannen“.',
  'ARMSX3 non condivide i giochi PS3 installati da PKG, quindi Repisa non può mostrarli. In ARMSX3 attiva Settings > App > Share installed games with other apps, poi tocca «Analizza emulatori».',
  'O ARMSX3 não está a partilhar os jogos de PS3 instalados a partir de PKG, por isso o Repisa não os consegue ver. No ARMSX3 ativa Settings > App > Share installed games with other apps e depois toca em «Analisar emuladores».',
  es419='ARMSX3 no está compartiendo los juegos de PS3 que instalaste desde PKG, así que Repisa no puede verlos. En ARMSX3 activa Settings > App > Share installed games with other apps y luego toca «Escanear emuladores».',
  ptBR='O ARMSX3 não está compartilhando os jogos de PS3 instalados a partir de PKG, então o Repisa não consegue vê-los. No ARMSX3 ative Settings > App > Share installed games with other apps e depois toque em “Escanear emuladores”.')
s('price_by_country', 'Price by country', 'Precio por país', 'Prix par pays', 'Preis nach Land', 'Prezzo per paese', 'Preço por país')
s('price_sorted', 'In %1$s · cheapest first', 'En %1$s · de más barato a más caro', 'En %1$s · du moins cher au plus cher', 'In %1$s · günstigste zuerst', 'In %1$s · dal più economico', 'Em %1$s · do mais barato ao mais caro')
s('price_loading', 'Checking prices in %1$d countries…', 'Consultando precios en %1$d países…', 'Vérification des prix dans %1$d pays…', 'Preise in %1$d Ländern werden abgefragt…', 'Controllo dei prezzi in %1$d paesi…', 'Consultando preços em %1$d países…', ptPT='A consultar preços em %1$d países…')
s('price_error', 'Prices could not be checked. Check your connection.', 'No se pudieron consultar los precios. Revisa la conexión.', 'Impossible de vérifier les prix. Vérifiez la connexion.', 'Preise konnten nicht abgefragt werden. Prüfe die Verbindung.', 'Impossibile controllare i prezzi. Controlla la connessione.', 'Não foi possível consultar os preços. Verifique a conexão.', ptPT='Não foi possível consultar os preços. Verifique a ligação.')
s('price_retry', 'Retry', 'Reintentar', 'Réessayer', 'Erneut versuchen', 'Riprova', 'Tentar de novo')
s('price_currency', 'Currency', 'Moneda', 'Devise', 'Währung', 'Valuta', 'Moeda')
s('price_currency_auto', 'Automatic (%1$s)', 'Automática (%1$s)', 'Automatique (%1$s)', 'Automatisch (%1$s)', 'Automatica (%1$s)', 'Automática (%1$s)')
s('price_currency_hint', 'Prices from other countries and stores are converted to this currency. Automatic uses your Steam store currency.', 'Los precios de otros países y tiendas se pasan a esta moneda. Automática usa la de tu tienda de Steam.', 'Les prix des autres pays et boutiques sont convertis dans cette devise. Automatique utilise celle de votre boutique Steam.', 'Preise anderer Länder und Shops werden in diese Währung umgerechnet. Automatisch nutzt die deines Steam-Shops.', 'I prezzi di altri paesi e negozi vengono convertiti in questa valuta. Automatica usa quella del tuo negozio Steam.', 'Os preços de outros países e lojas são convertidos para esta moeda. Automática usa a da sua loja Steam.')
s('price_you', 'you', 'tú', 'vous', 'du', 'tu', 'você', ptPT='tu')
s('price_cheapest', 'cheapest', 'más barato', 'le moins cher', 'am günstigsten', 'il più economico', 'mais barato')
s('price_lowest_ever', 'All-time low (any store)', 'Mínimo histórico (cualquier tienda)', 'Plus bas historique (toutes boutiques)', 'Historischer Tiefstpreis (alle Shops)', 'Minimo storico (qualsiasi negozio)', 'Menor preço histórico (qualquer loja)')
s('price_lowest_seen', 'Lowest seen by Repisa in your store', 'Mínimo visto por Repisa en tu tienda', 'Plus bas vu par Repisa dans votre boutique', 'Tiefstpreis, den Repisa in deinem Shop sah', 'Minimo visto da Repisa nel tuo negozio', 'Menor preço visto pela Repisa na sua loja')
s('price_lowest_none', 'Nothing yet: Repisa writes down the price on every check.', 'Aún nada: Repisa anota el precio en cada revisión.', 'Rien pour l’instant : Repisa note le prix à chaque vérification.', 'Noch nichts: Repisa notiert den Preis bei jeder Prüfung.', 'Ancora niente: Repisa annota il prezzo a ogni controllo.', 'Nada ainda: a Repisa anota o preço a cada verificação.')
s('price_stores', 'Steam vs Epic and other stores', 'Steam vs Epic y otras tiendas', 'Steam vs Epic et autres boutiques', 'Steam vs. Epic und andere Shops', 'Steam vs Epic e altri negozi', 'Steam vs Epic e outras lojas')
s('price_stores_note', 'US prices (CheapShark)', 'Precios de EE. UU. (CheapShark)', 'Prix aux États-Unis (CheapShark)', 'US-Preise (CheapShark)', 'Prezzi USA (CheapShark)', 'Preços dos EUA (CheapShark)')
s('price_not_sold', 'Not for sale', 'No está a la venta', 'Pas en vente', 'Nicht im Verkauf', 'Non in vendita', 'Não está à venda')
s('price_history', 'Sale history', 'Historial de rebajas', 'Historique des promos', 'Rabattverlauf', 'Storico degli sconti', 'Histórico de promoções')
s('price_history_none', 'The price hasn’t changed since Repisa started watching it.', 'El precio no ha cambiado desde que Repisa lo vigila.', 'Le prix n’a pas changé depuis que Repisa le surveille.', 'Der Preis hat sich nicht geändert, seit Repisa ihn beobachtet.', 'Il prezzo non è cambiato da quando Repisa lo osserva.', 'O preço não mudou desde que a Repisa o acompanha.')
s('price_regular', 'regular price', 'precio normal', 'prix normal', 'Normalpreis', 'prezzo pieno', 'preço normal')
s('price_checked', 'Last check: %1$s', 'Última comprobación: %1$s', 'Dernière vérification : %1$s', 'Zuletzt geprüft: %1$s', 'Ultimo controllo: %1$s', 'Última verificação: %1$s')
s('price_sources', 'Prices from Steam, CheapShark and open.er-api.com (SteamDB doesn’t let other apps read its data).', 'Precios de Steam, CheapShark y open.er-api.com (SteamDB no deja que otras apps lean sus datos).', 'Prix de Steam, CheapShark et open.er-api.com (SteamDB ne permet pas aux autres apps de lire ses données).', 'Preise von Steam, CheapShark und open.er-api.com (SteamDB lässt andere Apps seine Daten nicht lesen).', 'Prezzi da Steam, CheapShark e open.er-api.com (SteamDB non permette ad altre app di leggere i suoi dati).', 'Preços da Steam, CheapShark e open.er-api.com (o SteamDB não deixa outras apps lerem os seus dados).')
s('price_open_steam', 'View on Steam', 'Ver en Steam', 'Voir sur Steam', 'Auf Steam ansehen', 'Vedi su Steam', 'Ver na Steam')
s('price_search_epic', 'Search on Epic', 'Buscar en Epic', 'Chercher sur Epic', 'Auf Epic suchen', 'Cerca su Epic', 'Procurar na Epic')
s('price_cheapest_store', 'Buy cheapest (%1$s)', 'Comprar más barato (%1$s)', 'Acheter au moins cher (%1$s)', 'Am günstigsten kaufen (%1$s)', 'Compra al prezzo più basso (%1$s)', 'Comprar mais barato (%1$s)')
s('goal_mark_done', 'Mark done', 'Marcar cumplido', 'Marquer atteint', 'Als erreicht markieren', 'Segna come fatto', 'Marcar cumprida', ptPT='Marcar cumprido')
s('goal_undo', 'Undo', 'Deshacer', 'Annuler', 'Rückgängig', 'Annulla', 'Desfazer')
s('goals_summary', '%1$d of %2$d done', '%1$d de %2$d cumplidos', '%1$d sur %2$d atteints', '%1$d von %2$d erreicht', '%1$d di %2$d raggiunti', '%1$d de %2$d cumpridas', ptPT='%1$d de %2$d cumpridos')
s('goal_finish', 'Finish games', 'Terminar juegos', 'Finir des jeux', 'Spiele beenden', 'Finire giochi', 'Terminar jogos')
s('goal_complete', 'Get to 100%', 'Completar al 100 %', 'Finir à 100 %', '100 % schaffen', 'Completare al 100%', 'Completar 100%')
s('goal_platinum', 'Get platinums', 'Conseguir platinos', 'Obtenir des platines', 'Platin holen', 'Ottenere platini', 'Conseguir platinas')
s('goal_backlog', 'Start backlog games', 'Empezar pendientes', 'Entamer des jeux en attente', 'Backlog anfangen', 'Iniziare i pendenti', 'Começar pendentes')
s('goal_genres', 'Try different genres', 'Probar géneros distintos', 'Essayer des genres', 'Genres ausprobieren', 'Provare generi diversi', 'Experimentar gêneros', ptPT='Experimentar géneros')
s('goal_rate', 'Rate games', 'Calificar juegos', 'Noter des jeux', 'Spiele bewerten', 'Valutare giochi', 'Avaliar jogos')
s('goal_new', 'Play new games', 'Estrenar juegos', 'Découvrir des jeux', 'Neue Spiele spielen', 'Giocare giochi nuovi', 'Estrear jogos')
s('goal_finish_hint', 'Counts each game you mark as Finished or 100% in that period.', 'Cuenta cada juego que marques como Terminado o al 100 % en ese periodo.', 'Compte chaque jeu marqué Terminé ou 100 % dans la période.', 'Zählt jedes Spiel, das du im Zeitraum als Beendet oder 100 % markierst.', 'Conta ogni gioco segnato Finito o 100% nel periodo.', 'Conta cada jogo marcado como Terminado ou 100% no período.')
s('goal_complete_hint', 'Counts each game you mark as 100% in that period.', 'Cuenta cada juego que marques al 100 % en ese periodo.', 'Compte chaque jeu marqué 100 % dans la période.', 'Zählt jedes Spiel, das du im Zeitraum als 100 % markierst.', 'Conta ogni gioco segnato 100% nel periodo.', 'Conta cada jogo marcado como 100% no período.')
s('goal_platinum_hint', 'Counts the platinums (all achievements) you get in that period.', 'Cuenta los platinos (todos los logros) que consigas en ese periodo.', 'Compte les platines (tous les succès) obtenues dans la période.', 'Zählt die Platin-Trophäen (alle Erfolge) im Zeitraum.', 'Conta i platini (tutti gli obiettivi) ottenuti nel periodo.', 'Conta as platinas (todas as conquistas) obtidas no período.')
s('goal_backlog_hint', 'Counts each Backlog game you start (it stops being Backlog) in that period.', 'Cuenta cada juego Pendiente que empieces (deja de estar Pendiente) en ese periodo.', 'Compte chaque jeu en attente que vous commencez dans la période.', 'Zählt jedes Backlog-Spiel, das du im Zeitraum anfängst.', 'Conta ogni gioco in attesa che inizi nel periodo.', 'Conta cada jogo pendente que você começa no período.')
s('goal_genres_hint', 'Counts the different genres of the games you play in that period.', 'Cuenta los géneros distintos de los juegos que juegues en ese periodo.', 'Compte les genres différents des jeux joués dans la période.', 'Zählt die verschiedenen Genres der im Zeitraum gespielten Spiele.', 'Conta i generi diversi dei giochi giocati nel periodo.', 'Conta os gêneros diferentes dos jogos jogados no período.', ptPT='Conta os géneros diferentes dos jogos jogados no período.')
s('goal_rate_hint', 'Counts the games you rate in that period.', 'Cuenta los juegos que califiques en ese periodo.', 'Compte les jeux notés dans la période.', 'Zählt die im Zeitraum bewerteten Spiele.', 'Conta i giochi valutati nel periodo.', 'Conta os jogos avaliados no período.')
s('goal_new_hint', 'Counts the games you play for the first time in that period.', 'Cuenta los juegos que juegues por primera vez en ese periodo.', 'Compte les jeux joués pour la première fois dans la période.', 'Zählt die im Zeitraum zum ersten Mal gespielten Spiele.', 'Conta i giochi giocati per la prima volta nel periodo.', 'Conta os jogos jogados pela primeira vez no período.')
s('goal_year', 'In %1$d', 'En %1$d', 'En %1$d', '%1$d', 'Nel %1$d', 'Em %1$d')
s('goal_month', 'This month', 'Este mes', 'Ce mois-ci', 'Diesen Monat', 'Questo mese', 'Este mês')
s('goal_week', 'This week', 'Esta semana', 'Cette semaine', 'Diese Woche', 'Questa settimana', 'Esta semana')
s('goal_always', 'No time limit', 'Sin límite de tiempo', 'Sans limite de temps', 'Ohne Zeitlimit', 'Senza limite di tempo', 'Sem limite de tempo')
s('goal_what', 'What?', '¿Qué?', 'Quoi ?', 'Was?', 'Cosa?', 'O quê?')
s('goal_how_many', 'How many?', '¿Cuántos?', 'Combien ?', 'Wie viele?', 'Quanti?', 'Quantos?')
s('goal_when', 'When?', '¿Cuándo?', 'Quand ?', 'Wann?', 'Quando?', 'Quando?')
s('goal_left', '%1$d to go', 'faltan %1$d', 'encore %1$d', 'noch %1$d', 'ne mancano %1$d', 'faltam %1$d')
s('goal_completed', 'Done!', '¡Cumplido!', 'Atteint !', 'Geschafft!', 'Fatto!', 'Cumprida!', ptPT='Cumprido!')
s('goal_done', 'Goal achieved: %1$s (%2$d)', 'Objetivo cumplido: %1$s (%2$d)', 'Objectif atteint : %1$s (%2$d)', 'Ziel erreicht: %1$s (%2$d)', 'Obiettivo raggiunto: %1$s (%2$d)', 'Meta cumprida: %1$s (%2$d)', ptPT='Objetivo cumprido: %1$s (%2$d)')
s('goal_delete_confirm', 'Delete the goal «%1$s»?', '¿Borrar el objetivo «%1$s»?', "Supprimer l'objectif « %1$s » ?", 'Ziel „%1$s“ löschen?', "Eliminare l'obiettivo «%1$s»?", 'Apagar a meta «%1$s»?', ptPT='Apagar o objetivo «%1$s»?')

s("menu_storage", "Storage", "Almacenamiento", "Stockage", "Speicher", "Archiviazione", "Armazenamento")
s("tour_storage_b", "See what takes up space on your console and which finished or forgotten games you could delete to make room (your saves and your data stay).",
  "Mira qué ocupa espacio en tu consola y qué juegos terminados u olvidados podrías borrar para hacer sitio (tus partidas guardadas y tus datos se quedan).",
  "Voyez ce qui prend de la place sur votre console et quels jeux terminés ou oubliés vous pourriez supprimer (vos sauvegardes et vos données restent).",
  "Sieh, was auf deiner Konsole Platz belegt und welche beendeten oder vergessenen Spiele du löschen könntest (Spielstände und Daten bleiben).",
  "Guarda cosa occupa spazio sulla console e quali giochi finiti o dimenticati potresti eliminare (salvataggi e dati restano).",
  "Veja o que ocupa espaço no seu console e quais jogos terminados ou esquecidos você poderia apagar (seus saves e dados ficam).",
  ptPT="Veja o que ocupa espaço na sua consola e que jogos terminados ou esquecidos poderia apagar (os seus saves e dados ficam).")
s("menu_storage_sub", "What takes up space and games you could archive", "Qué ocupa espacio y juegos que podrías archivar",
  "Ce qui prend de la place et jeux à archiver", "Was Platz belegt und Spiele zum Archivieren", "Cosa occupa spazio e giochi da archiviare",
  "O que ocupa espaço e jogos que você poderia arquivar", ptPT="O que ocupa espaço e jogos que poderia arquivar")
s("storage_title", "Your console's storage", "Almacenamiento de tu consola", "Stockage de votre console", "Speicher deiner Konsole",
  "Archiviazione della tua console", "Armazenamento do seu console", ptPT="Armazenamento da sua consola")
s("storage_measuring_start", "Measuring your games…", "Midiendo tus juegos…", "Mesure de vos jeux…", "Spiele werden gemessen …",
  "Misurazione dei giochi…", "Medindo seus jogos…", ptPT="A medir os seus jogos…")
s("storage_measuring", "Measuring… %1$d/%2$d", "Midiendo… %1$d/%2$d", "Mesure… %1$d/%2$d", "Messe … %1$d/%2$d", "Misurazione… %1$d/%2$d",
  "Medindo… %1$d/%2$d", ptPT="A medir… %1$d/%2$d")
s("storage_used", "%1$s used of %2$s", "%1$s usados de %2$s", "%1$s utilisés sur %2$s", "%1$s von %2$s belegt", "%1$s usati su %2$s",
  "%1$s usados de %2$s")
s("storage_volume", "%1$s: %2$s of %3$s", "%1$s: %2$s de %3$s", "%1$s : %2$s sur %3$s", "%1$s: %2$s von %3$s", "%1$s: %2$s su %3$s",
  "%1$s: %2$s de %3$s")
s("storage_other_systems", "Other systems", "Otros sistemas", "Autres systèmes", "Andere Systeme", "Altri sistemi", "Outros sistemas")
s("storage_pc", "PC games (GameNative)", "Juegos de PC (GameNative)", "Jeux PC (GameNative)", "PC-Spiele (GameNative)",
  "Giochi PC (GameNative)", "Jogos de PC (GameNative)")
s("storage_apps", "Emulators", "Emuladores", "Émulateurs", "Emulatoren", "Emulatori", "Emuladores")
s("storage_other", "System and other files", "Sistema y otros archivos", "Système et autres fichiers", "System und andere Dateien",
  "Sistema e altri file", "Sistema e outros arquivos", ptPT="Sistema e outros ficheiros")
s("storage_free", "Free", "Disponible", "Libre", "Frei", "Libero", "Livre")
s("storage_need_access", "To know how much PC games (GameNative) and emulators take up, Repisa needs “Usage access” (the same as for play time).",
  "Para saber cuánto ocupan los juegos de PC (GameNative) y los emuladores, Repisa necesita «Acceso a datos de uso» (el mismo que para el tiempo de juego).",
  "Pour savoir combien occupent les jeux PC (GameNative) et les émulateurs, Repisa a besoin de « Accès aux données d'utilisation ».",
  "Um zu wissen, wie viel PC-Spiele (GameNative) und Emulatoren belegen, braucht Repisa „Zugriff auf Nutzungsdaten“.",
  "Per sapere quanto occupano i giochi PC (GameNative) e gli emulatori, Repisa ha bisogno di «Accesso ai dati di utilizzo».",
  "Para saber quanto ocupam os jogos de PC (GameNative) e os emuladores, o Repisa precisa de «Acesso aos dados de uso».",
  ptPT="Para saber quanto ocupam os jogos de PC (GameNative) e os emuladores, o Repisa precisa de «Acesso aos dados de utilização».")
s("storage_grant", "Grant", "Conceder", "Autoriser", "Erlauben", "Concedi", "Conceder")
s("storage_unknown", "%1$d emulator games couldn't be measured (RetroArch path or folder without permission).",
  "%1$d juegos de emulador no se pudieron medir (ruta de RetroArch o carpeta sin permiso).",
  "%1$d jeux d'émulateur n'ont pas pu être mesurés (chemin RetroArch ou dossier sans autorisation).",
  "%1$d Emulatorspiele konnten nicht gemessen werden (RetroArch-Pfad oder Ordner ohne Berechtigung).",
  "%1$d giochi per emulatore non sono stati misurati (percorso di RetroArch o cartella senza permesso).",
  "%1$d jogos de emulador não puderam ser medidos (caminho do RetroArch ou pasta sem permissão).")
s("storage_rescan", "Measure again", "Volver a medir", "Mesurer à nouveau", "Erneut messen", "Misura di nuovo", "Medir de novo")
s("storage_suggest_title", "Games you could archive", "Juegos que podrías archivar", "Jeux que vous pourriez archiver",
  "Spiele, die du archivieren könntest", "Giochi che potresti archiviare", "Jogos que você poderia arquivar", ptPT="Jogos que poderia arquivar")
s("storage_actions_hint", "Three different things: «Hide from the shelf» (on the game page) deletes nothing; «Delete ROM» (here) deletes the game's files to make room — never its saves, and Repisa keeps your rating, hours and achievements (it moves to «No longer here»); PC games are uninstalled from GameNative.",
  "Tres cosas distintas: «Quitar de la repisa» (en la ficha) no borra nada; «Borrar ROM» (aquí) borra los archivos del juego para hacer sitio, nunca sus partidas guardadas, y Repisa guarda tu nota, horas y logros (pasa a «Ya no están»); los juegos de PC se desinstalan desde GameNative.",
  "Trois choses différentes : « Retirer de l'étagère » (fiche) ne supprime rien ; « Supprimer la ROM » (ici) supprime les fichiers du jeu — jamais ses sauvegardes — et Repisa garde votre note, vos heures et succès (il passe dans « Plus là ») ; les jeux PC se désinstallent depuis GameNative.",
  "Drei verschiedene Dinge: „Aus dem Regal nehmen“ (Spielseite) löscht nichts; „ROM löschen“ (hier) löscht die Spieldateien – nie die Spielstände – und Repisa behält Bewertung, Stunden und Erfolge (es kommt zu „Nicht mehr da“); PC-Spiele deinstallierst du in GameNative.",
  "Tre cose diverse: «Togli dalla mensola» (scheda) non cancella nulla; «Elimina ROM» (qui) cancella i file del gioco — mai i salvataggi — e Repisa tiene voto, ore e obiettivi (passa a «Non più qui»); i giochi PC si disinstallano da GameNative.",
  "Três coisas diferentes: «Tirar da prateleira» (na ficha) não apaga nada; «Apagar ROM» (aqui) apaga os arquivos do jogo — nunca os saves — e o Repisa guarda sua nota, horas e conquistas (vai para «Não estão mais aqui»); jogos de PC se desinstalam pelo GameNative.",
  ptPT="Três coisas diferentes: «Tirar da prateleira» (na ficha) não apaga nada; «Apagar ROM» (aqui) apaga os ficheiros do jogo — nunca os saves — e o Repisa guarda a sua nota, horas e conquistas (passa para «Já não estão cá»); os jogos de PC desinstalam-se no GameNative.")
s("storage_suggest_none", "Nothing to suggest: no finished, abandoned, unstarted or long-unplayed emulator game takes up much space.",
  "Nada que proponer: ningún juego de emulador terminado, abandonado, sin empezar o sin jugar hace mucho ocupa bastante.",
  "Rien à proposer : aucun jeu d'émulateur terminé, abandonné, non commencé ou délaissé n'occupe beaucoup de place.",
  "Nichts vorzuschlagen: kein beendetes, abgebrochenes, nicht begonnenes oder lange nicht gespieltes Emulatorspiel belegt viel Platz.",
  "Niente da proporre: nessun gioco per emulatore finito, abbandonato, non iniziato o non giocato da tempo occupa molto.",
  "Nada a sugerir: nenhum jogo de emulador terminado, abandonado, não iniciado ou parado há muito ocupa bastante.")
s("storage_recoverable", "Space you could recover: %1$s", "Espacio que podrías recuperar: %1$s", "Espace récupérable : %1$s",
  "Platz, den du freimachen könntest: %1$s", "Spazio recuperabile: %1$s", "Espaço que você poderia liberar: %1$s", ptPT="Espaço que poderia libertar: %1$s")
s("storage_reason_dupe", "repeated copy (you also have %1$s)", "copia repetida (también tienes %1$s)", "copie en double (vous avez aussi %1$s)",
  "doppelte Kopie (du hast auch %1$s)", "copia doppia (hai anche %1$s)", "cópia repetida (você também tem %1$s)", ptPT="cópia repetida (também tem %1$s)")
s("storage_reason_completed", "100% done", "al 100 %", "à 100 %", "zu 100 %", "al 100%", "100%")
s("storage_reason_finished", "finished", "terminado", "terminé", "beendet", "finito", "terminado")
s("storage_reason_abandoned", "dropped", "abandonado", "abandonné", "abgebrochen", "abbandonato", "abandonado")
s("storage_reason_idle", "not played for %1$d days", "sin jugar hace %1$d días", "pas joué depuis %1$d jours", "seit %1$d Tagen nicht gespielt",
  "non giocato da %1$d giorni", "sem jogar há %1$d dias")
s("storage_reason_unstarted", "never started", "sin empezar", "jamais commencé", "nie begonnen", "mai iniziato", "nunca iniciado")
s("storage_open", "Page", "Ficha", "Fiche", "Seite", "Scheda", "Ficha")
s("storage_delete_rom", "Delete ROM", "Borrar ROM", "Supprimer la ROM", "ROM löschen", "Elimina ROM", "Apagar ROM")
s("storage_delete_title", "Delete the ROM of %1$s", "Borrar la ROM de %1$s", "Supprimer la ROM de %1$s", "ROM von %1$s löschen",
  "Eliminare la ROM di %1$s", "Apagar a ROM de %1$s")
s("storage_delete_body", "These files (%1$s) will be deleted from your console:", "Se borrarán de tu consola estos archivos (%1$s):",
  "Ces fichiers (%1$s) seront supprimés de votre console :", "Diese Dateien (%1$s) werden von deiner Konsole gelöscht:",
  "Questi file (%1$s) verranno eliminati dalla console:", "Estes arquivos (%1$s) serão apagados do seu console:",
  ptPT="Estes ficheiros (%1$s) serão apagados da sua consola:")
s("storage_delete_safe", "Your saves aren't touched. Your rating, notes, hours and achievements stay in Repisa: the game moves to «No longer here» and comes back with everything if you download it again.",
  "Tus partidas guardadas no se tocan. Tu nota, notas, horas y logros se quedan en Repisa: el juego pasa a «Ya no están» y vuelve con todo si lo descargas otra vez.",
  "Vos sauvegardes ne sont pas touchées. Votre note, vos notes, heures et succès restent dans Repisa : le jeu passe dans « Plus là » et revient avec tout si vous le retéléchargez.",
  "Deine Spielstände bleiben unberührt. Bewertung, Notizen, Stunden und Erfolge bleiben in Repisa: Das Spiel kommt zu „Nicht mehr da“ und kehrt mit allem zurück, wenn du es erneut lädst.",
  "I salvataggi non vengono toccati. Voto, note, ore e obiettivi restano in Repisa: il gioco passa a «Non più qui» e torna con tutto se lo riscarichi.",
  "Seus saves não são tocados. Sua nota, notas, horas e conquistas ficam no Repisa: o jogo vai para «Não estão mais aqui» e volta com tudo se você baixá-lo de novo.",
  ptPT="Os seus saves não são tocados. A sua nota, notas, horas e conquistas ficam no Repisa: o jogo passa para «Já não estão cá» e volta com tudo se o descarregar outra vez.")
s("storage_blocked", "This game's folder has saves inside, so Repisa won't delete it (delete it yourself if you're sure).",
  "La carpeta de este juego tiene partidas guardadas dentro, así que Repisa no la borra (bórrala tú si estás seguro).",
  "Le dossier de ce jeu contient des sauvegardes, Repisa ne le supprime donc pas (supprimez-le vous-même si vous êtes sûr).",
  "Der Ordner dieses Spiels enthält Spielstände, daher löscht Repisa ihn nicht (lösche ihn selbst, wenn du sicher bist).",
  "La cartella di questo gioco contiene salvataggi, quindi Repisa non la elimina (eliminala tu se sei sicuro).",
  "A pasta deste jogo tem saves dentro, então o Repisa não a apaga (apague você mesmo se tiver certeza).",
  ptPT="A pasta deste jogo tem saves lá dentro, por isso o Repisa não a apaga (apague-a você se tiver a certeza).")
s("storage_delete_confirm", "Delete ROM", "Borrar ROM", "Supprimer la ROM", "ROM löschen", "Elimina ROM", "Apagar ROM")
s("storage_deleted", "%1$s deleted: %2$s freed", "%1$s borrado: %2$s liberados", "%1$s supprimé : %2$s libérés", "%1$s gelöscht: %2$s frei",
  "%1$s eliminato: %2$s liberati", "%1$s apagado: %2$s liberados")
s("storage_delete_failed", "Couldn't delete %1$s (Repisa doesn't have permission to delete in that folder).",
  "No se pudo borrar %1$s (Repisa no tiene permiso para borrar en esa carpeta).",
  "Impossible de supprimer %1$s (Repisa n'a pas l'autorisation dans ce dossier).",
  "%1$s konnte nicht gelöscht werden (Repisa darf in diesem Ordner nicht löschen).",
  "Impossibile eliminare %1$s (Repisa non ha il permesso in quella cartella).",
  "Não foi possível apagar %1$s (o Repisa não tem permissão para apagar nessa pasta).")

s("menu_collections", "Collections", "Colecciones", "Collections", "Sammlungen", "Collezioni", "Coleções")
s("menu_collections_sub", "Your own shelves: see, add, remove, delete", "Tus repisas propias: ver, añadir, quitar y borrar",
  "Vos étagères : voir, ajouter, retirer, supprimer", "Eigene Regale: ansehen, hinzufügen, entfernen, löschen",
  "I tuoi scaffali: vedi, aggiungi, togli, elimina", "Suas prateleiras: ver, adicionar, tirar, apagar")
s("collection_new", "New collection", "Nueva colección", "Nouvelle collection", "Neue Sammlung", "Nuova collezione", "Nova coleção")
s("collection_add_games", "Add games", "Añadir juegos", "Ajouter des jeux", "Spiele hinzufügen", "Aggiungi giochi", "Adicionar jogos")
s("collection_remove_from", "Remove from collection", "Quitar de colección", "Retirer de la collection", "Aus Sammlung entfernen",
  "Togli dalla collezione", "Tirar da coleção", ptPT="Retirar da coleção")
s("collection_delete_confirm", "Delete “%1$s”? Its games stay in your library.", "¿Borrar «%1$s»? Sus juegos siguen en tu biblioteca.",
  "Supprimer « %1$s » ? Ses jeux restent dans votre bibliothèque.", "„%1$s“ löschen? Die Spiele bleiben in deiner Bibliothek.",
  "Eliminare «%1$s»? I giochi restano nella tua libreria.", "Apagar \"%1$s\"? Os jogos continuam na sua biblioteca.")
s("collection_no_games", "No games yet: use “Add games”.", "Aún no tiene juegos: usa «Añadir juegos».",
  "Pas encore de jeux : utilisez « Ajouter des jeux ».", "Noch keine Spiele: „Spiele hinzufügen“ verwenden.",
  "Ancora nessun gioco: usa «Aggiungi giochi».", "Ainda sem jogos: use \"Adicionar jogos\".")
s("collection_pick_title", "Games in “%1$s”", "Juegos de «%1$s»", "Jeux de « %1$s »", "Spiele in „%1$s“", "Giochi in «%1$s»", "Jogos de \"%1$s\"")
s("msg_removed_collection", "%1$d game(s) removed from “%2$s”", "%1$d juego(s) quitados de «%2$s»", "%1$d jeu(x) retiré(s) de « %2$s »",
  "%1$d Spiel(e) aus „%2$s“ entfernt", "%1$d gioco/i tolti da «%2$s»", "%1$d jogo(s) tirados de \"%2$s\"")
s("launch_anim", "Animation when playing", "Animación al jugar", "Animation au lancement", "Animation beim Spielen", "Animazione all'avvio", "Animação ao jogar")
s("launch_anim_hint", "The case opens, the cartridge or disc goes into its console and the screen turns on. Tap or press any button to skip it.",
  "La caja se abre, el cartucho o el disco entra en su consola y se enciende la pantalla. Toca o pulsa cualquier botón para saltarla.",
  "La boîte s'ouvre, la cartouche ou le disque entre dans sa console et l'écran s'allume. Touchez ou appuyez sur un bouton pour passer.",
  "Die Hülle öffnet sich, Modul oder Disc kommt in die Konsole und der Bildschirm geht an. Tippen oder Taste drücken zum Überspringen.",
  "La custodia si apre, la cartuccia o il disco entra nella console e lo schermo si accende. Tocca o premi un tasto per saltarla.",
  "A caixa abre, o cartucho ou disco entra no console e a tela acende. Toque ou aperte qualquer botão para pular.")
s("launch_anim_always", "Always", "Siempre", "Toujours", "Immer", "Sempre", "Sempre")
s("launch_anim_daily", "First time each day", "La primera vez del día", "La première fois du jour", "Einmal am Tag", "La prima volta al giorno", "A primeira vez do dia")
s("launch_anim_never", "Never", "Nunca", "Jamais", "Nie", "Mai", "Nunca")
s("launch_anim_preview_all", "See the animations", "Ver las animaciones", "Voir les animations", "Animationen ansehen", "Vedi le animazioni", "Ver as animações")
s("launch_anim_others", "Others", "Otras", "Autres", "Andere", "Altre", "Outras")
s("status_order", "Order of the shelves by status", "Orden de las repisas por estado", "Ordre des étagères par statut",
  "Reihenfolge der Regale nach Status", "Ordine degli scaffali per stato", "Ordem das prateleiras por status", ptPT="Ordem das prateleiras por estado")
s("status_order_hint", "Used when grouping by status. Move each one with ▲ ▼.", "Se usa al agrupar por estado. Mueve cada uno con ▲ ▼.",
  "Utilisé pour le regroupement par statut. Déplacez avec ▲ ▼.", "Gilt beim Gruppieren nach Status. Mit ▲ ▼ verschieben.",
  "Usato quando raggruppi per stato. Sposta con ▲ ▼.", "Usado ao agrupar por status. Mova com ▲ ▼.")
s("status_order_reset", "Restore order", "Restaurar orden", "Rétablir l'ordre", "Reihenfolge zurücksetzen", "Ripristina ordine", "Restaurar ordem")
s("shelf_fold_hint", "Tip: tap a shelf's golden plaque to fold or unfold it (it stays that way).",
  "Truco: toca la placa dorada de una repisa para plegarla o desplegarla (se queda así).",
  "Astuce : touchez la plaque dorée d'une étagère pour la replier ou la déplier.",
  "Tipp: Tippe auf das goldene Schild eines Regals, um es ein- oder auszuklappen.",
  "Suggerimento: tocca la targhetta dorata di uno scaffale per chiuderlo o aprirlo.",
  "Dica: toque na placa dourada de uma prateleira para recolhê-la ou abri-la.")
s("status_clear", "Remove status (automatic)", "Quitar estado (automático)", "Retirer le statut (automatique)", "Status entfernen (automatisch)",
  "Togli stato (automatico)", "Tirar status (automático)", ptPT="Retirar estado (automático)")
s("random_platform", "Platform", "Plataforma", "Plateforme", "Plattform", "Piattaforma", "Plataforma")
s("random_any_platform", "Any platform", "Cualquier plataforma", "Toutes les plateformes", "Alle Plattformen", "Qualsiasi piattaforma",
  "Qualquer plataforma")
s("random_duration", "Length", "Duración", "Durée", "Dauer", "Durata", "Duração")
s("random_any_duration", "Any length", "Cualquier duración", "Toute durée", "Beliebige Dauer", "Qualsiasi durata", "Qualquer duração")
s("diag_copy", "Copy diagnostics", "Copiar diagnóstico", "Copier le diagnostic", "Diagnose kopieren", "Copia diagnostica", "Copiar diagnóstico")
s("diag_copied", "Copied ✓", "Copiado ✓", "Copié ✓", "Kopiert ✓", "Copiato ✓", "Copiado ✓")
s("diag_share", "Share diagnostics", "Compartir diagnóstico", "Partager le diagnostic", "Diagnose teilen", "Condividi diagnostica", "Compartilhar diagnóstico",
  ptPT="Partilhar diagnóstico")
s("frontend_reading", "Reading…", "Leyendo…", "Lecture…", "Wird gelesen…", "Lettura…", "Lendo…", ptPT="A ler…")
s("choose_cocoon", "Choose Cocoon folder", "Elegir carpeta de Cocoon", "Choisir le dossier Cocoon",
  "Cocoon-Ordner wählen", "Scegli cartella Cocoon", "Escolher pasta do Cocoon")
s("scan_emulators", "Scan emulators", "Escanear emuladores", "Analyser les émulateurs", "Emulatoren scannen",
  "Analizza emulatori", "Escanear emuladores", ptPT="Analisar emuladores")
s("emu_per_system_hint",
  "Repisa detects the emulators you have installed and opens each game directly (Eden for Switch, melonDS or DraStic for DS, Azahar for 3DS…). Tap a system to choose a different one. Repisa measures the time you play what you open from here.",
  "Repisa detecta los emuladores que tienes instalados y abre cada juego directamente (Eden para Switch, melonDS o DraStic para DS, Azahar para 3DS…). Toca un sistema para elegir otro. Repisa mide el tiempo que juegas a lo que abres desde aquí.",
  "Repisa détecte vos émulateurs installés et ouvre chaque jeu directement (Eden pour Switch, melonDS ou DraStic pour DS, Azahar pour 3DS…). Touchez un système pour en choisir un autre. Repisa mesure le temps de jeu de ce que vous lancez d’ici.",
  "Repisa erkennt deine installierten Emulatoren und öffnet jedes Spiel direkt (Eden für Switch, melonDS oder DraStic für DS, Azahar für 3DS…). Tippe auf ein System, um einen anderen zu wählen. Repisa misst die Spielzeit von hier gestarteter Spiele.",
  "Repisa rileva gli emulatori installati e apre ogni gioco direttamente (Eden per Switch, melonDS o DraStic per DS, Azahar per 3DS…). Tocca un sistema per sceglierne un altro. Repisa misura il tempo di gioco di ciò che avvii da qui.",
  "O Repisa detecta os emuladores instalados e abre cada jogo diretamente (Eden para Switch, melonDS ou DraStic para DS, Azahar para 3DS…). Toque num sistema para escolher outro. O Repisa mede o tempo que você joga o que abre daqui.")
s("emu_section", "Emulator for each system", "Emulador de cada sistema", "Émulateur de chaque système",
  "Emulator für jedes System", "Emulatore per ogni sistema", "Emulador de cada sistema")
s("emu_auto", "Automatic: %1$s", "Automático: %1$s", "Automatique : %1$s", "Automatisch: %1$s", "Automatico: %1$s", "Automático: %1$s")
s("emu_not_found", "No emulator found", "Sin emulador detectado", "Aucun émulateur détecté", "Kein Emulator gefunden",
  "Nessun emulatore rilevato", "Nenhum emulador detectado")
s("emu_auto_option", "Automatic (use the detected emulator)", "Automático (usar el emulador detectado)",
  "Automatique (utiliser l’émulateur détecté)", "Automatisch (erkannten Emulator verwenden)",
  "Automatico (usa l’emulatore rilevato)", "Automático (usar o emulador detectado)")
s("msg_emus_detected", "Emulators: %1$s", "Emuladores: %1$s", "Émulateurs : %1$s", "Emulatoren: %1$s", "Emulatori: %1$s", "Emuladores: %1$s")
s("emulator_for", "Emulator for %1$s", "Emulador para %1$s", "Émulateur pour %1$s", "Emulator für %1$s",
  "Emulatore per %1$s", "Emulador para %1$s")
s("covers_hint", "Each game has a \"Find cover\" button in its details. This button looks for covers for every game that doesn't have one.",
  "Cada juego tiene un botón \"Buscar carátula\" en su ficha. Este botón busca carátula para todos los juegos que no tienen.",
  "Chaque jeu a un bouton « Chercher une jaquette » dans sa fiche. Ce bouton en cherche pour tous les jeux qui n’en ont pas.",
  "Jedes Spiel hat in seinen Details eine Schaltfläche „Cover suchen“. Diese Schaltfläche sucht Cover für alle Spiele ohne.",
  "Ogni gioco ha un pulsante «Cerca copertina» nella scheda. Questo pulsante la cerca per tutti i giochi che non ce l’hanno.",
  "Cada jogo tem um botão \"Buscar capa\" na ficha. Este botão busca capa para todos os jogos que não têm.",
  es419="Cada juego tiene un botón \"Buscar portada\" en su ficha. Este botón busca portada para todos los juegos que no tienen.",
  ptPT="Cada jogo tem um botão \"Procurar capa\" na ficha. Este botão procura capa para todos os jogos que não têm.")
s("find_missing", "Find missing covers", "Buscar carátulas que faltan", "Chercher les jaquettes manquantes",
  "Fehlende Cover suchen", "Cerca copertine mancanti", "Buscar capas que faltam", es419="Buscar portadas que faltan",
  ptPT="Procurar capas em falta")
s("sgdb_hint", "Recommended: SteamGridDB, the cover database Cocoon uses (free). Create an account, go to Preferences → API and paste your key here.",
  "Recomendado: SteamGridDB, la base de carátulas que usa Cocoon (gratis). Crea una cuenta, ve a Preferencias → API y pega aquí tu clave.",
  "Recommandé : SteamGridDB, la base de jaquettes utilisée par Cocoon (gratuite). Créez un compte, allez dans Preferences → API et collez votre clé ici.",
  "Empfohlen: SteamGridDB, die Cover-Datenbank von Cocoon (kostenlos). Konto erstellen, Preferences → API öffnen und Schlüssel hier einfügen.",
  "Consigliato: SteamGridDB, il database di copertine usato da Cocoon (gratis). Crea un account, vai su Preferences → API e incolla qui la chiave.",
  "Recomendado: SteamGridDB, a base de capas que o Cocoon usa (grátis). Crie uma conta, vá em Preferences → API e cole sua chave aqui.",
  es419="Recomendado: SteamGridDB, la base de portadas que usa Cocoon (gratis). Crea una cuenta, ve a Preferences → API y pega aquí tu clave.",
  ptPT="Recomendado: SteamGridDB, a base de capas que o Cocoon usa (grátis). Crie uma conta, vá a Preferences → API e cole aqui a sua chave.")
s("sgdb_get", "Get a SteamGridDB key", "Conseguir clave de SteamGridDB", "Obtenir une clé SteamGridDB",
  "SteamGridDB-Schlüssel holen", "Ottieni chiave SteamGridDB", "Obter chave do SteamGridDB")
s("sgdb_key", "SteamGridDB key", "Clave de SteamGridDB", "Clé SteamGridDB", "SteamGridDB-Schlüssel",
  "Chiave SteamGridDB", "Chave do SteamGridDB")
s("save_key", "Save key", "Guardar clave", "Enregistrer la clé", "Schlüssel speichern", "Salva chiave",
  "Salvar chave", ptPT="Guardar chave")
s("libretro_toggle", "libretro-thumbnails covers for emulators", "Carátulas de libretro-thumbnails para emuladores",
  "Jaquettes libretro-thumbnails pour les émulateurs", "libretro-thumbnails-Cover für Emulatoren",
  "Copertine libretro-thumbnails per emulatori", "Capas do libretro-thumbnails para emuladores",
  es419="Portadas de libretro-thumbnails para emuladores")
s("autosync_hint",
  "Steam, Epic and emulators are read again automatically when you open Repisa or come back to it, so hours played on your PC, another frontend or RetroArch show up here.",
  "Steam, Epic y emuladores se vuelven a leer solos al abrir Repisa o volver a ella, así que las horas que juegues en el PC, en otro frontend o en RetroArch aparecen aquí.",
  "Steam, Epic et les émulateurs sont relus automatiquement à l’ouverture de Repisa : les heures jouées sur PC, un autre frontend ou RetroArch apparaissent ici.",
  "Steam, Epic und Emulatoren werden beim Öffnen von Repisa automatisch neu gelesen: Stunden auf dem PC, in einem anderen Frontend oder RetroArch erscheinen hier.",
  "Steam, Epic ed emulatori vengono riletti da soli quando apri Repisa: le ore giocate su PC, in un altro frontend o in RetroArch compaiono qui.",
  "Steam, Epic e emuladores são lidos de novo ao abrir o Repisa: as horas jogadas no PC, em outro frontend ou no RetroArch aparecem aqui.",
  es419="Steam, Epic y emuladores se vuelven a leer solos al abrir Repisa o volver a ella, así que las horas que juegues en la PC, en otro frontend o en RetroArch aparecen aquí.",
  ptPT="A Steam, a Epic e os emuladores voltam a ser lidos ao abrir o Repisa: as horas jogadas no PC, noutro frontend ou no RetroArch aparecem aqui.")
s("usage_granted", "Usage access: granted ✓", "Acceso a datos de uso: concedido ✓",
  "Accès aux données d’utilisation : accordé ✓", "Nutzungszugriff: erteilt ✓", "Accesso ai dati di utilizzo: concesso ✓",
  "Acesso a dados de uso: concedido ✓", ptPT="Acesso aos dados de utilização: concedido ✓")
s("usage_denied", "Usage access: not granted", "Acceso a datos de uso: no concedido",
  "Accès aux données d’utilisation : non accordé", "Nutzungszugriff: nicht erteilt",
  "Accesso ai dati di utilizzo: non concesso", "Acesso a dados de uso: não concedido",
  ptPT="Acesso aos dados de utilização: não concedido")
s("usage_hint",
  "With this Android permission (the same one Cocoon uses), Repisa measures only the time the emulator is actually on screen for games you open from here.",
  "Con este permiso de Android (el mismo que usa Cocoon), Repisa mide solo el tiempo que el emulador está realmente en pantalla en los juegos que abres desde aquí.",
  "Avec cette autorisation Android (la même que Cocoon), Repisa ne mesure que le temps où l’émulateur est réellement à l’écran.",
  "Mit dieser Android-Berechtigung (dieselbe wie bei Cocoon) misst Repisa nur die Zeit, in der der Emulator wirklich auf dem Bildschirm ist.",
  "Con questo permesso Android (lo stesso di Cocoon), Repisa misura solo il tempo in cui l’emulatore è davvero sullo schermo.",
  "Com esta permissão do Android (a mesma do Cocoon), o Repisa mede só o tempo em que o emulador está realmente na tela.",
  ptPT="Com esta permissão do Android (a mesma do Cocoon), o Repisa mede só o tempo em que o emulador está realmente no ecrã.")
s("grant", "Grant", "Conceder", "Autoriser", "Erteilen", "Concedi", "Conceder")
s("second_screen", "Use the second screen", "Usar la segunda pantalla", "Utiliser le second écran",
  "Zweiten Bildschirm verwenden", "Usa il secondo schermo", "Usar a segunda tela", ptPT="Usar o segundo ecrã")
s("second_screen_hint", "On the AYN Thor, the bottom screen shows the selected game's details.",
  "En la AYN Thor, la pantalla de abajo muestra la ficha del juego seleccionado.",
  "Sur l’AYN Thor, l’écran du bas affiche la fiche du jeu sélectionné.",
  "Auf dem AYN Thor zeigt der untere Bildschirm die Details des gewählten Spiels.",
  "Su AYN Thor, lo schermo inferiore mostra la scheda del gioco selezionato.",
  "No AYN Thor, a tela de baixo mostra a ficha do jogo selecionado.",
  ptPT="No AYN Thor, o ecrã de baixo mostra a ficha do jogo selecionado.")
s("box_size", "Box size: %1$d dp", "Tamaño de las cajas: %1$d dp", "Taille des boîtes : %1$d dp", "Boxgröße: %1$d dp",
  "Dimensione scatole: %1$d dp", "Tamanho das caixas: %1$d dp")
s("box_size_hint", "Height of a DVD case; the other boxes are scaled to their real size.",
  "Altura de una caja de DVD; el resto de cajas, a su tamaño real.",
  "Hauteur d’un boîtier DVD ; les autres boîtes sont à leur taille réelle.",
  "Höhe einer DVD-Hülle; die anderen Boxen haben ihre echte Größe.",
  "Altezza di una custodia DVD; le altre scatole sono in scala reale.",
  "Altura de uma caixa de DVD; as outras caixas ficam no tamanho real.")

# ------------------------------------------------------------------ Mensajes
s("msg_sync_count", "%1$s: %2$d games", "%1$s: %2$d juegos", "%1$s : %2$d jeux", "%1$s: %2$d Spiele",
  "%1$s: %2$d giochi", "%1$s: %2$d jogos")
s("msg_connect_sources", "Connect Steam, Epic or your emulator folders in Settings.",
  "Conecta Steam, Epic o tus carpetas de emuladores en Ajustes.",
  "Connectez Steam, Epic ou vos dossiers d’émulateurs dans Paramètres.",
  "Verbinde Steam, Epic oder deine Emulator-Ordner in den Einstellungen.",
  "Collega Steam, Epic o le cartelle degli emulatori nelle Impostazioni.",
  "Conecte a Steam, a Epic ou suas pastas de emuladores nas Configurações.",
  es419="Conecta Steam, Epic o tus carpetas de emuladores en Configuración.",
  ptPT="Ligue a Steam, a Epic ou as pastas de emuladores nas Definições.")
s("msg_time_updated", "Playtime updated: %1$s (+%2$s)", "Tiempo actualizado: %1$s (+%2$s)",
  "Temps mis à jour : %1$s (+%2$s)", "Spielzeit aktualisiert: %1$s (+%2$s)", "Tempo aggiornato: %1$s (+%2$s)",
  "Tempo atualizado: %1$s (+%2$s)")
s("msg_and_more", "%1$s and %2$d more", "%1$s y %2$d más", "%1$s et %2$d de plus", "%1$s und %2$d weitere",
  "%1$s e altri %2$d", "%1$s e mais %2$d")
s("msg_family_error", "Steam: couldn't read the family group (%1$s)", "Steam: no se pudo leer el grupo familiar (%1$s)",
  "Steam : impossible de lire le groupe familial (%1$s)", "Steam: Familiengruppe konnte nicht gelesen werden (%1$s)",
  "Steam: impossibile leggere il gruppo famiglia (%1$s)", "Steam: não foi possível ler o grupo familiar (%1$s)")
s("msg_steam_linked", "Steam account linked", "Cuenta de Steam vinculada", "Compte Steam lié", "Steam-Konto verknüpft",
  "Account Steam collegato", "Conta da Steam vinculada", ptPT="Conta Steam associada")
s("msg_steam_link_failed", "Steam: couldn't link the account (%1$s).", "Steam: no se pudo vincular la cuenta (%1$s).",
  "Steam : impossible de lier le compte (%1$s).", "Steam: Konto konnte nicht verknüpft werden (%1$s).",
  "Steam: impossibile collegare l’account (%1$s).", "Steam: não foi possível vincular a conta (%1$s).",
  ptPT="Steam: não foi possível associar a conta (%1$s).")
s("msg_epic_linked", "Epic Games account linked", "Cuenta de Epic Games vinculada", "Compte Epic Games lié",
  "Epic-Games-Konto verknüpft", "Account Epic Games collegato", "Conta da Epic Games vinculada",
  ptPT="Conta Epic Games associada")
s("msg_epic_login_failed", "Epic: couldn't sign in (%1$s). The code expires in a few minutes; try again.",
  "Epic: no se pudo iniciar sesión (%1$s). El código caduca en unos minutos; vuelve a intentarlo.",
  "Epic : connexion impossible (%1$s). Le code expire en quelques minutes ; réessayez.",
  "Epic: Anmeldung fehlgeschlagen (%1$s). Der Code läuft nach wenigen Minuten ab; versuche es erneut.",
  "Epic: accesso non riuscito (%1$s). Il codice scade in pochi minuti; riprova.",
  "Epic: não foi possível entrar (%1$s). O código expira em poucos minutos; tente de novo.",
  es419="Epic: no se pudo iniciar sesión (%1$s). El código vence en unos minutos; vuelve a intentarlo.",
  ptPT="Epic: não foi possível iniciar sessão (%1$s). O código expira em poucos minutos; tente novamente.")
s("msg_epic_code_expired", "The code expired. Request a new one.", "El código caducó. Pide uno nuevo.",
  "Le code a expiré. Demandez-en un nouveau.", "Der Code ist abgelaufen. Fordere einen neuen an.",
  "Il codice è scaduto. Chiedine uno nuovo.", "O código expirou. Peça um novo.", es419="El código venció. Pide uno nuevo.")
s("msg_epic_no_conn", "couldn't connect to Epic Games. Check your internet connection.",
  "no se pudo conectar con Epic Games. Revisa la conexión a internet.",
  "connexion à Epic Games impossible. Vérifiez votre connexion.",
  "keine Verbindung zu Epic Games. Prüfe deine Internetverbindung.",
  "impossibile connettersi a Epic Games. Controlla la connessione.",
  "não foi possível conectar à Epic Games. Verifique sua conexão.",
  ptPT="não foi possível ligar à Epic Games. Verifique a ligação à internet.")
s("msg_session_added", "%1$s: +%2$s played", "%1$s: +%2$s de juego", "%1$s : +%2$s de jeu", "%1$s: +%2$s gespielt",
  "%1$s: +%2$s di gioco", "%1$s: +%2$s de jogo")
s("msg_session_approx", " (approx.)", " (aprox.)", " (env.)", " (ca.)", " (circa)", " (aprox.)")
s("msg_all_covers", "Every box has a cover", "Todas las cajas tienen carátula", "Toutes les boîtes ont une jaquette",
  "Alle Boxen haben ein Cover", "Tutte le scatole hanno la copertina", "Todas as caixas têm capa",
  es419="Todas las cajas tienen portada")
s("msg_covers_found", "Covers found: %1$d of %2$d.", "Carátulas encontradas: %1$d de %2$d.",
  "Jaquettes trouvées : %1$d sur %2$d.", "Gefundene Cover: %1$d von %2$d.", "Copertine trovate: %1$d su %2$d.",
  "Capas encontradas: %1$d de %2$d.", es419="Portadas encontradas: %1$d de %2$d.")
s("msg_covers_rest", " For the rest, open the game and use \"Find cover\".",
  " Para el resto, abre el juego y usa \"Buscar carátula\".",
  " Pour le reste, ouvrez le jeu et utilisez « Chercher une jaquette ».",
  " Für den Rest öffne das Spiel und nutze „Cover suchen“.",
  " Per il resto, apri il gioco e usa «Cerca copertina».",
  " Para o resto, abra o jogo e use \"Buscar capa\".",
  es419=" Para el resto, abre el juego y usa \"Buscar portada\".",
  ptPT=" Para o resto, abra o jogo e use \"Procurar capa\".")
s("status_syncing", "Syncing %1$s…", "Sincronizando %1$s…", "Synchronisation de %1$s…", "%1$s wird synchronisiert…",
  "Sincronizzazione di %1$s…", "Sincronizando %1$s…", ptPT="A sincronizar %1$s…")
s("status_checking_covers", "Checking covers…", "Comprobando carátulas…", "Vérification des jaquettes…",
  "Cover werden geprüft…", "Controllo copertine…", "Verificando capas…", es419="Revisando portadas…",
  ptPT="A verificar capas…")
s("status_finding_covers", "Finding covers (%1$d/%2$d)…", "Buscando carátulas (%1$d/%2$d)…",
  "Recherche de jaquettes (%1$d/%2$d)…", "Cover werden gesucht (%1$d/%2$d)…", "Ricerca copertine (%1$d/%2$d)…",
  "Buscando capas (%1$d/%2$d)…", es419="Buscando portadas (%1$d/%2$d)…", ptPT="A procurar capas (%1$d/%2$d)…")
s("status_metadata", "Looking for covers and details (%1$d/%2$d)…", "Buscando carátulas y datos (%1$d/%2$d)…",
  "Recherche de jaquettes et d’infos (%1$d/%2$d)…", "Cover und Daten werden gesucht (%1$d/%2$d)…",
  "Ricerca copertine e dati (%1$d/%2$d)…", "Buscando capas e dados (%1$d/%2$d)…",
  es419="Buscando portadas y datos (%1$d/%2$d)…", ptPT="A procurar capas e dados (%1$d/%2$d)…")
s("status_linking_steam", "Linking Steam account…", "Vinculando cuenta de Steam…", "Liaison du compte Steam…",
  "Steam-Konto wird verknüpft…", "Collegamento account Steam…", "Vinculando conta da Steam…",
  ptPT="A associar conta Steam…")
s("status_epic_connecting", "Connecting to Epic Games…", "Conectando con Epic Games…", "Connexion à Epic Games…",
  "Verbindung mit Epic Games…", "Connessione a Epic Games…", "Conectando à Epic Games…", ptPT="A ligar à Epic Games…")
s("status_scanning_roms", "Looking for ROMs in %1$s…", "Buscando ROMs en %1$s…", "Recherche de ROM dans %1$s…",
  "ROMs werden in %1$s gesucht…", "Ricerca ROM in %1$s…", "Buscando ROMs em %1$s…", ptPT="A procurar ROMs em %1$s…")
s("status_reading", "Reading %1$s data…", "Leyendo datos de %1$s…", "Lecture des données de %1$s…",
  "%1$s-Daten werden gelesen…", "Lettura dati di %1$s…", "Lendo dados do %1$s…", ptPT="A ler dados do %1$s…")
s("status_ra_playlists", "Reading RetroArch playlists…", "Leyendo playlists de RetroArch…",
  "Lecture des playlists RetroArch…", "RetroArch-Playlists werden gelesen…", "Lettura playlist di RetroArch…",
  "Lendo playlists do RetroArch…", ptPT="A ler playlists do RetroArch…")
s("status_ra_time", "Reading RetroArch playtime…", "Leyendo tiempo de juego de RetroArch…",
  "Lecture du temps de jeu RetroArch…", "RetroArch-Spielzeit wird gelesen…", "Lettura tempo di gioco di RetroArch…",
  "Lendo tempo de jogo do RetroArch…", ptPT="A ler tempo de jogo do RetroArch…")
s("err_steam_session", "the Steam session has expired. Link your account again in Settings.",
  "la sesión de Steam ha caducado. Vuelve a vincular tu cuenta en Ajustes.",
  "la session Steam a expiré. Liez à nouveau votre compte dans Paramètres.",
  "die Steam-Sitzung ist abgelaufen. Verknüpfe dein Konto in den Einstellungen erneut.",
  "la sessione Steam è scaduta. Ricollega l’account nelle Impostazioni.",
  "a sessão da Steam expirou. Vincule sua conta de novo nas Configurações.",
  es419="la sesión de Steam venció. Vuelve a vincular tu cuenta en Configuración.",
  ptPT="a sessão da Steam expirou. Associe a conta novamente nas Definições.")
s("err_launch_nofile", "I don't know where this game's file is. Add its ROM folder in Settings.",
  "No sé dónde está el archivo de este juego. Añade su carpeta de ROMs en Ajustes.",
  "Fichier du jeu introuvable. Ajoutez son dossier de ROM dans Paramètres.",
  "Die Spieldatei ist unbekannt. Füge ihren ROM-Ordner in den Einstellungen hinzu.",
  "Non so dov’è il file del gioco. Aggiungi la cartella ROM nelle Impostazioni.",
  "Não sei onde está o arquivo deste jogo. Adicione a pasta de ROMs nas Configurações.",
  es419="No sé dónde está el archivo de este juego. Agrega su carpeta de ROMs en Configuración.",
  ptPT="Não sei onde está o ficheiro deste jogo. Adicione a pasta de ROMs nas Definições.")
s("err_launch_noemu", "Emulator not found. Choose one for %1$s in Settings.",
  "No se encontró el emulador. Elige uno para %1$s en Ajustes.",
  "Émulateur introuvable. Choisissez-en un pour %1$s dans Paramètres.",
  "Emulator nicht gefunden. Wähle einen für %1$s in den Einstellungen.",
  "Emulatore non trovato. Scegline uno per %1$s nelle Impostazioni.",
  "Emulador não encontrado. Escolha um para %1$s nas Configurações.",
  es419="No se encontró el emulador. Elige uno para %1$s en Configuración.",
  ptPT="Emulador não encontrado. Escolha um para %1$s nas Definições.")
s("err_launch_denied", "Android didn't allow opening the game: %1$s", "Android no permitió abrir el juego: %1$s",
  "Android n’a pas autorisé l’ouverture du jeu : %1$s", "Android hat das Öffnen des Spiels verhindert: %1$s",
  "Android non ha permesso di aprire il gioco: %1$s", "O Android não permitiu abrir o jogo: %1$s")
s("err_steam_no_games_key", "Steam returned no games. In your Steam profile, Privacy → 'Game details' must be Public.",
  "Steam no devolvió juegos. En tu perfil de Steam, Privacidad → 'Detalles de juegos' debe estar en Público.",
  "Steam n’a renvoyé aucun jeu. Dans votre profil, Confidentialité → « Détails des jeux » doit être public.",
  "Steam hat keine Spiele geliefert. Im Profil muss Privatsphäre → „Spieldetails“ öffentlich sein.",
  "Steam non ha restituito giochi. Nel profilo, Privacy → «Dettagli dei giochi» deve essere pubblico.",
  "A Steam não devolveu jogos. No perfil, Privacidade → 'Detalhes de jogos' deve estar público.")
s("err_steam_no_games_linked", "Steam returned no games. Try unlinking and linking your account again.",
  "Steam no devolvió juegos. Prueba a desvincular y volver a vincular tu cuenta.",
  "Steam n’a renvoyé aucun jeu. Essayez de délier puis de relier votre compte.",
  "Steam hat keine Spiele geliefert. Trenne dein Konto und verknüpfe es erneut.",
  "Steam non ha restituito giochi. Prova a scollegare e ricollegare l’account.",
  "A Steam não devolveu jogos. Tente desvincular e vincular a conta de novo.",
  ptPT="A Steam não devolveu jogos. Tente desassociar e associar a conta novamente.")


# ------------------------------------------------------------------ Copias del mismo juego
s("copies_button", "Copies (%1$d)", "Copias (%1$d)", "Copies (%1$d)", "Kopien (%1$d)", "Copie (%1$d)", "Cópias (%1$d)")
s("copies_title", "Preferred copy", "Copia preferente", "Copie préférée", "Bevorzugte Kopie", "Copia preferita", "Cópia preferida")
s("copies_hint",
  "These copies of the same game are shown as a single box, with their playtime added up. Choose which one represents it (cover, details and store).",
  "Estas copias del mismo juego se muestran como una sola caja, con el tiempo de juego sumado. Elige cuál la representa (carátula, datos y tienda).",
  "Ces copies du même jeu sont affichées dans une seule boîte, avec le temps de jeu cumulé. Choisissez celle qui la représente (jaquette, infos et boutique).",
  "Diese Kopien desselben Spiels werden als eine Box angezeigt, mit addierter Spielzeit. Wähle, welche sie repräsentiert (Cover, Daten und Store).",
  "Queste copie dello stesso gioco sono mostrate come un’unica scatola, con il tempo di gioco sommato. Scegli quale la rappresenta (copertina, dati e store).",
  "Estas cópias do mesmo jogo aparecem como uma só caixa, com o tempo de jogo somado. Escolha qual a representa (capa, dados e loja).",
  es419="Estas copias del mismo juego se muestran como una sola caja, con el tiempo de juego sumado. Elige cuál la representa (portada, datos y tienda).")
s("copy_preferred", "Preferred", "Preferente", "Préférée", "Bevorzugt", "Preferita", "Preferida")
s("copy_split", "Separate", "Separar", "Séparer", "Trennen", "Separa", "Separar")
s("copy_split_hint", "\"Separate\" gives that copy its own box again.",
  "\"Separar\" vuelve a darle a esa copia su propia caja.", "« Séparer » redonne à cette copie sa propre boîte.",
  "„Trennen“ gibt dieser Kopie wieder eine eigene Box.", "«Separa» ridà a quella copia la sua scatola.",
  "\"Separar\" devolve a essa cópia a sua própria caixa.")


# ------------------------------------------------------------------ Mis calificaciones: orden y filtros
s("rated_sort_high", "Highest first", "Más alta primero", "Meilleure d’abord", "Höchste zuerst", "Più alto prima", "Maior primeiro")
s("rated_sort_low", "Lowest first", "Más baja primero", "Moins bonne d’abord", "Niedrigste zuerst", "Più basso prima", "Menor primeiro")
s("rated_filter_none", "No ratings in this range.", "No hay calificaciones en este rango.", "Aucune note dans cette plage.",
  "Keine Bewertungen in diesem Bereich.", "Nessuna valutazione in questo intervallo.", "Não há avaliações neste intervalo.")

# ------------------------------------------------------------------ Temas, calendario, resumen del año, compartir, lista de deseos, salvapantallas
s("menu_themes", "Themes", "Temas", "Thèmes", "Themen", "Temi", "Temas")
s("menu_themes_sub", "Wood, metal, glass or retro shop", "Madera, metal, cristal o tienda retro", "Bois, métal, verre ou boutique rétro",
  "Holz, Metall, Glas oder Retro-Laden", "Legno, metallo, vetro o negozio retrò", "Madeira, metal, vidro ou loja retrô", ptPT="Madeira, metal, vidro ou loja retro")
# Juegos que ya no están (borrados de la consola o de la cuenta), con tus datos
s("shelf_gone", "No longer here", "Ya no están", "Plus là", "Nicht mehr da", "Non più qui", "Não estão mais aqui",
  ptPT="Já não estão cá")
s("shelf_gone_sub", "%1$s · deleted, but your data is kept", "%1$s · borrados, pero con tus datos",
  "%1$s · supprimés, mais vos données sont gardées", "%1$s · gelöscht, aber deine Daten bleiben",
  "%1$s · eliminati, ma i tuoi dati restano", "%1$s · apagados, mas com seus dados", ptPT="%1$s · apagados, mas com os seus dados")
s("stats_gone", "%1$d no longer here", "%1$d ya no están", "%1$d plus là", "%1$d nicht mehr da", "%1$d non più qui",
  "%1$d não estão mais aqui", ptPT="%1$d já não estão cá")
s("gone_tag", "No longer on the console", "Ya no está en la consola", "Plus sur la console", "Nicht mehr auf der Konsole",
  "Non più sulla console", "Não está mais no console", es419="Ya no está en la consola", ptPT="Já não está na consola")
s("gone_tag_account", "No longer in your account", "Ya no está en tu cuenta", "Plus dans votre compte", "Nicht mehr in deinem Konto",
  "Non più nel tuo account", "Não está mais na sua conta", ptPT="Já não está na sua conta")
s("forget_game", "Delete forever", "Borrar para siempre", "Supprimer définitivement", "Für immer löschen", "Elimina per sempre",
  "Apagar para sempre")
s("forget_game_confirm", "%1$s and everything you saved for it (rating, notes, hours, achievements, collections) will be deleted from Repisa. This can't be undone.",
  "Se borrarán de Repisa %1$s y todo lo tuyo (calificación, notas, horas, logros y colecciones). No se puede deshacer.",
  "%1$s et tout ce que vous aviez enregistré (note, notes, heures, succès, collections) seront supprimés de Repisa. C'est irréversible.",
  "%1$s und alles, was du dazu gespeichert hast (Bewertung, Notizen, Stunden, Erfolge, Sammlungen), werden aus Repisa gelöscht. Das lässt sich nicht rückgängig machen.",
  "%1$s e tutto ciò che hai salvato (valutazione, note, ore, obiettivi, collezioni) verranno eliminati da Repisa. Non si può annullare.",
  "%1$s e tudo o que você salvou (avaliação, notas, horas, conquistas, coleções) serão apagados do Repisa. Não dá para desfazer.",
  ptPT="%1$s e tudo o que guardou (avaliação, notas, horas, conquistas, coleções) serão apagados do Repisa. Não é possível desfazer.")
s("msg_forgotten", "%1$s deleted forever", "%1$s borrado para siempre", "%1$s supprimé définitivement", "%1$s für immer gelöscht",
  "%1$s eliminato per sempre", "%1$s apagado para sempre")

# Icono de la app (Ajustes → Icono de la app)
s("menu_app_icon", "App icon", "Icono de la app", "Icône de l'app", "App-Symbol", "Icona dell'app", "Ícone do app", ptPT="Ícone da app")
s("menu_app_icon_sub", "Choose how Repisa looks on the home screen", "Elige cómo se ve Repisa en el escritorio",
  "Choisissez l'apparence de Repisa sur l'écran d'accueil", "Wähle, wie Repisa auf dem Startbildschirm aussieht",
  "Scegli come appare Repisa nella schermata Home", "Escolha como o Repisa aparece na tela inicial",
  es419="Elige cómo se ve Repisa en la pantalla de inicio", ptPT="Escolha como o Repisa aparece no ecrã inicial")
s("app_icon_hint", "Pick an icon and it replaces the current one on the home screen and in the app list. The launcher may take a few seconds to show it.",
  "Elige un icono y sustituye al de ahora en el escritorio y en la lista de apps. El lanzador puede tardar unos segundos en mostrarlo.",
  "Choisissez une icône : elle remplace l'actuelle sur l'écran d'accueil et dans la liste des apps. Le lanceur peut mettre quelques secondes à l'afficher.",
  "Wähle ein Symbol: Es ersetzt das aktuelle auf dem Startbildschirm und in der App-Liste. Der Launcher kann ein paar Sekunden brauchen, bis er es zeigt.",
  "Scegli un'icona: sostituisce quella attuale nella schermata Home e nell'elenco delle app. Il launcher può impiegare qualche secondo a mostrarla.",
  "Escolha um ícone: ele substitui o atual na tela inicial e na lista de apps. O launcher pode levar alguns segundos para mostrá-lo.",
  es419="Elige un icono y sustituye al de ahora en la pantalla de inicio y en la lista de apps. El launcher puede tardar unos segundos en mostrarlo.",
  ptPT="Escolha um ícone: substitui o atual no ecrã inicial e na lista de apps. O launcher pode demorar alguns segundos a mostrá-lo.")
s("app_icon_changed", "Icon changed. If the home screen still shows the old one, wait a moment.",
  "Icono cambiado. Si en el escritorio aún sale el anterior, espera un momento.",
  "Icône changée. Si l'écran d'accueil affiche encore l'ancienne, patientez un instant.",
  "Symbol geändert. Falls der Startbildschirm noch das alte zeigt, warte einen Moment.",
  "Icona cambiata. Se la schermata Home mostra ancora quella vecchia, attendi un momento.",
  "Ícone alterado. Se a tela inicial ainda mostrar o antigo, aguarde um instante.",
  es419="Icono cambiado. Si la pantalla de inicio aún muestra el anterior, espera un momento.",
  ptPT="Ícone alterado. Se o ecrã inicial ainda mostrar o antigo, aguarde um instante.")
s("icon_name_00", 'Classic', 'Clásico', 'Classique', 'Klassisch', 'Classico', 'Clássico')
s("icon_name_01", 'Glass cabinet', 'Vitrina de cristal', 'Vitrine en verre', 'Glasvitrine', 'Vetrina di vetro', 'Vitrine de vidro')
s("icon_name_02", 'Classic bookcase', 'Estantería clásica', 'Étagère classique', 'Klassisches Regal', 'Libreria classica', 'Estante clássica')
s("icon_name_03", 'Bookcase with glass', 'Estantería con cristal', 'Étagère vitrée', 'Regal mit Glas', 'Libreria con vetro', 'Estante com vidro')
s("icon_name_04", 'Bookcase with plant', 'Estantería con planta', 'Étagère avec plante', 'Regal mit Pflanze', 'Libreria con pianta', 'Estante com planta')
s("icon_name_05", 'Bookcase with lamp', 'Estantería con lámpara', 'Étagère avec lampe', 'Regal mit Lampe', 'Libreria con lampada', 'Estante com luminária', ptPT='Estante com candeeiro')
s("icon_name_06", 'Closed cabinet', 'Vitrina cerrada', 'Vitrine fermée', 'Geschlossene Vitrine', 'Vetrina chiusa', 'Vitrine fechada')
s("icon_name_07", 'Game planet', 'Planeta de juegos', 'Planète de jeux', 'Spieleplanet', 'Pianeta di giochi', 'Planeta de jogos')
s("icon_name_08", 'Box city', 'Ciudad de cajas', 'Ville de boîtes', 'Schachtelstadt', 'Città di scatole', 'Cidade de caixas')
s("icon_name_09", 'Retro sunset', 'Atardecer retro', 'Coucher de soleil rétro', 'Retro-Sonnenuntergang', 'Tramonto retrò', 'Pôr do sol retrô', ptPT='Pôr do sol retro')
s("icon_name_10", 'Arched bookcase', 'Estantería en arco', 'Étagère en arche', 'Bogenregal', 'Libreria ad arco', 'Estante em arco')
s("icon_name_11", 'Cozy corner', 'Rincón acogedor', 'Coin douillet', 'Gemütliche Ecke', 'Angolo accogliente', 'Cantinho aconchegante', ptPT='Recanto acolhedor', enGB='Cosy corner')
s("icon_name_12", 'Coffee and games', 'Café y juegos', 'Café et jeux', 'Kaffee und Spiele', 'Caffè e giochi', 'Café e jogos')
s("icon_name_13", 'Cover corkboard', 'Corcho de carátulas', 'Liège à jaquettes', 'Pinnwand mit Covern', 'Bacheca di copertine', 'Mural de capas')
s("icon_name_14", 'Cover gallery', 'Galería de carátulas', 'Galerie de jaquettes', 'Cover-Galerie', 'Galleria di copertine', 'Galeria de capas')
s("icon_name_15", 'Game fan', 'Abanico de juegos', 'Éventail de jeux', 'Spielefächer', 'Ventaglio di giochi', 'Leque de jogos')
s("icon_name_16", 'Cartridge stack', 'Pila de cartuchos', 'Pile de cartouches', 'Modulstapel', 'Pila di cartucce', 'Pilha de cartuchos')
s("icon_name_17", 'Retro shop', 'Tienda retro', 'Boutique rétro', 'Retro-Laden', 'Negozio retrò', 'Loja retrô', ptPT='Loja retro')
s("icon_name_18", "Collector's magnifier", 'Lupa del coleccionista', 'Loupe du collectionneur', 'Sammlerlupe', 'Lente del collezionista', 'Lupa do colecionador')
s("icon_name_19", 'Black and white', 'Blanco y negro', 'Noir et blanc', 'Schwarz-Weiß', 'Bianco e nero', 'Preto e branco')
s("icon_name_20", "Collector's edition", 'Edición coleccionista', 'Édition collector', 'Sammleredition', 'Edizione da collezione', 'Edição de colecionador')
s("icon_name_21", 'Honeycomb shelves', 'Panal de baldas', "Étagères en nid d'abeille", 'Wabenregal', "Mensole a nido d'ape", 'Prateleiras em favo')
s("icon_name_22", 'Cat on the shelf', 'Gato en la repisa', "Chat sur l'étagère", 'Katze im Regal', 'Gatto sulla mensola', 'Gato na prateleira')
s("themes_hint", "Choose how your display cabinet looks. It changes every screen, including the bottom one.",
  "Elige cómo se ve tu vitrina. Cambia todas las pantallas, también la de abajo.",
  "Choisissez l'apparence de votre vitrine. Cela change tous les écrans, y compris celui du bas.",
  "Wähle das Aussehen deiner Vitrine. Es ändert alle Bildschirme, auch den unteren.",
  "Scegli l'aspetto della tua vetrina. Cambia tutte le schermate, anche quella in basso.",
  "Escolha a aparência da sua estante. Muda todas as telas, inclusive a de baixo.", ptPT="Escolha o aspeto da sua vitrine. Muda todos os ecrãs, incluindo o de baixo.")
s("theme_walnut", "Walnut", "Nogal", "Noyer", "Nussbaum", "Noce", "Nogueira")
s("theme_oak", "Light oak", "Madera clara", "Chêne clair", "Helle Eiche", "Rovere chiaro", "Carvalho claro")
s("theme_ebony", "Dark wood", "Madera oscura", "Bois sombre", "Dunkles Holz", "Legno scuro", "Madeira escura")
s("theme_metal", "Brushed metal", "Metal cepillado", "Métal brossé", "Gebürstetes Metall", "Metallo spazzolato", "Metal escovado")
s("theme_glass", "Glass", "Cristal", "Verre", "Glas", "Vetro", "Vidro")
s("theme_retro", "Retro game shop", "Tienda retro", "Boutique rétro", "Retro-Laden", "Negozio retrò", "Loja retrô", ptPT="Loja retro")

s("preview_sample_tag", "(sample data)", "(datos de ejemplo)", "(données d'exemple)", "(Beispieldaten)", "(dati di esempio)", "(dados de exemplo)")

s("cal_title", "Play calendar", "Calendario de partidas", "Calendrier de jeu", "Spielkalender", "Calendario delle partite", "Calendário de partidas")
s("cal_no_games_day", "No games this day.", "Este día no jugaste.", "Aucune partie ce jour-là.", "An diesem Tag nicht gespielt.",
  "Nessuna partita in questo giorno.", "Nenhuma partida neste dia.")
s("cal_day_total", "%1$s in %2$d sessions", "%1$s en %2$d partidas", "%1$s en %2$d parties", "%1$s in %2$d Sitzungen",
  "%1$s in %2$d partite", "%1$s em %2$d partidas")
s("cal_month_total", "This month: %1$s over %2$d days", "Este mes: %1$s en %2$d días", "Ce mois-ci : %1$s sur %2$d jours",
  "Diesen Monat: %1$s an %2$d Tagen", "Questo mese: %1$s in %2$d giorni", "Este mês: %1$s em %2$d dias")
s("cal_month_top", "Most played: %1$s (%2$s)", "El más jugado: %1$s (%2$s)", "Le plus joué : %1$s (%2$s)", "Am meisten gespielt: %1$s (%2$s)",
  "Il più giocato: %1$s (%2$s)", "O mais jogado: %1$s (%2$s)")
s("cal_session_synced", "%1$s · new hours seen at %2$s", "%1$s · horas nuevas vistas a las %2$s", "%1$s · nouvelles heures vues à %2$s",
  "%1$s · neue Stunden um %2$s erkannt", "%1$s · nuove ore rilevate alle %2$s", "%1$s · horas novas vistas às %2$s")
s("cal_game_sessions", "Sessions: %1$s", "Partidas: %1$s", "Parties : %1$s", "Sitzungen: %1$s", "Partite: %1$s", "Partidas: %1$s")
s("cal_game_none", "No sessions recorded yet. They are noted when you play from Repisa, or when a sync finds new hours (played on PC, in Steam…).",
  "Aún no hay partidas anotadas. Se apuntan al jugar desde Repisa o cuando al sincronizar aparecen horas nuevas (jugado en el PC, en Steam…).",
  "Aucune partie enregistrée pour l'instant. Elles sont notées quand vous jouez depuis Repisa ou quand une synchronisation trouve de nouvelles heures.",
  "Noch keine Sitzungen. Sie werden notiert, wenn du über Repisa spielst oder die Synchronisierung neue Stunden findet.",
  "Ancora nessuna partita registrata. Vengono annotate quando giochi da Repisa o quando la sincronizzazione trova nuove ore.",
  "Ainda não há partidas anotadas. São registradas ao jogar pelo Repisa ou quando a sincronização encontra horas novas.",
  ptPT="Ainda não há partidas anotadas. São registadas ao jogar a partir do Repisa ou quando a sincronização encontra horas novas.")
s("cal_game_button", "Sessions", "Partidas", "Parties", "Sitzungen", "Partite", "Partidas")

s("wrapped_name", "Your year in Repisa", "Tu año en Repisa", "Votre année sur Repisa", "Dein Jahr in Repisa", "Il tuo anno su Repisa", "Seu ano no Repisa",
  ptPT="O seu ano no Repisa")
s("wrapped_intro_title", "Your %1$d in Repisa", "Tu %1$d en Repisa", "Votre %1$d sur Repisa", "Dein %1$d in Repisa", "Il tuo %1$d su Repisa",
  "Seu %1$d no Repisa", ptPT="O seu %1$d no Repisa")
s("wrapped_intro_sub", "Let's see what happened on your shelves this year", "Vamos a ver qué ha pasado en tu repisa este año",
  "Voyons ce qui s'est passé sur vos étagères cette année", "Mal sehen, was dieses Jahr in deinem Regal passiert ist",
  "Vediamo cos'è successo sui tuoi scaffali quest'anno", "Vamos ver o que aconteceu na sua estante este ano")
s("wrapped_hours_pre", "In %1$d you played", "En %1$d jugaste", "En %1$d, vous avez joué", "%1$d hast du", "Nel %1$d hai giocato",
  "Em %1$d você jogou", ptPT="Em %1$d jogou")
s("wrapped_hours_unit", "hours", "horas", "heures", "Stunden gespielt", "ore", "horas")
s("wrapped_hours_detail", "%1$d sessions · %2$d days with games · %3$d different games",
  "%1$d partidas · %2$d días con juego · %3$d juegos distintos", "%1$d parties · %2$d jours de jeu · %3$d jeux différents",
  "%1$d Sitzungen · %2$d Spieltage · %3$d verschiedene Spiele", "%1$d partite · %2$d giorni di gioco · %3$d giochi diversi",
  "%1$d partidas · %2$d dias com jogo · %3$d jogos diferentes")
s("wrapped_hours_days", "That's %1$s whole days non-stop!", "¡Eso son %1$s días enteros sin parar!", "Soit %1$s jours entiers sans s'arrêter !",
  "Das sind %1$s ganze Tage am Stück!", "Sono %1$s giorni interi senza sosta!", "Isso dá %1$s dias inteiros sem parar!")
s("wrapped_top_title", "Your top 5 of the year", "Tu top 5 del año", "Votre top 5 de l'année", "Deine Top 5 des Jahres", "La tua top 5 dell'anno",
  "Seu top 5 do ano", ptPT="O seu top 5 do ano")
s("wrapped_nothing", "No sessions recorded this year yet.", "Aún no hay partidas anotadas este año.", "Aucune partie enregistrée cette année.",
  "Dieses Jahr noch keine Sitzungen.", "Ancora nessuna partita registrata quest'anno.", "Ainda não há partidas registradas este ano.",
  ptPT="Ainda não há partidas registadas este ano.")
s("wrapped_months_title", "Month by month", "Mes a mes", "Mois par mois", "Monat für Monat", "Mese per mese", "Mês a mês")
s("wrapped_months_best", "Your busiest month: %1$s (%2$s)", "Tu mes más jugón: %1$s (%2$s)", "Votre mois le plus joueur : %1$s (%2$s)",
  "Dein spielreichster Monat: %1$s (%2$s)", "Il tuo mese più giocato: %1$s (%2$s)", "Seu mês mais jogado: %1$s (%2$s)", ptPT="O seu mês mais jogado: %1$s (%2$s)")
s("wrapped_facts_title", "Your year in a nutshell", "Tu año en datos", "Votre année en bref", "Dein Jahr in Zahlen", "Il tuo anno in breve", "Seu ano em números",
  ptPT="O seu ano em números")
s("wrapped_fact_genre", "favorite genre", "género favorito", "genre préféré", "Lieblingsgenre", "genere preferito", "gênero favorito", ptPT="género favorito")
s("wrapped_fact_console", "most played system", "sistema más jugado", "système le plus joué", "meistgespieltes System", "sistema più giocato", "sistema mais jogado")
s("wrapped_fact_finished", "games finished", "juegos terminados", "jeux terminés", "Spiele beendet", "giochi finiti", "jogos terminados")
s("wrapped_fact_streak", "longest streak", "racha más larga", "plus longue série", "längste Serie", "serie più lunga", "maior sequência")
s("wrapped_fact_streak_value", "%1$d days", "%1$d días", "%1$d jours", "%1$d Tage", "%1$d giorni", "%1$d dias")
s("wrapped_card_title", "My %1$d in games", "Mi %1$d en juegos", "Mon %1$d en jeux", "Mein %1$d in Spielen", "Il mio %1$d nei giochi", "Meu %1$d em jogos",
  ptPT="O meu %1$d em jogos")
s("wrapped_card_line", "%1$s · %2$d games · %3$d days playing", "%1$s · %2$d juegos · %3$d días jugando", "%1$s · %2$d jeux · %3$d jours de jeu",
  "%1$s · %2$d Spiele · %3$d Spieltage", "%1$s · %2$d giochi · %3$d giorni di gioco", "%1$s · %2$d jogos · %3$d dias jogando",
  ptPT="%1$s · %2$d jogos · %3$d dias a jogar")
s("wrapped_card_finished", "%1$d finished", "%1$d terminados", "%1$d terminés", "%1$d beendet", "%1$d finiti", "%1$d terminados")
s("wrapped_card_streak", "%1$d-day streak", "racha de %1$d días", "série de %1$d jours", "%1$d Tage am Stück", "serie di %1$d giorni", "sequência de %1$d dias")
s("wrapped_share_text", "My %1$d in games, made with Repisa 🎮", "Mi %1$d en juegos, hecho con Repisa 🎮", "Mon %1$d en jeux, fait avec Repisa 🎮",
  "Mein %1$d in Spielen, erstellt mit Repisa 🎮", "Il mio %1$d nei giochi, creato con Repisa 🎮", "Meu %1$d em jogos, feito com o Repisa 🎮",
  ptPT="O meu %1$d em jogos, feito com o Repisa 🎮")

s("share_save", "Save to gallery", "Guardar en la galería", "Enregistrer dans la galerie", "In Galerie speichern", "Salva nella galleria",
  "Salvar na galeria", ptPT="Guardar na galeria")
s("share_share", "Share", "Compartir", "Partager", "Teilen", "Condividi", "Compartilhar", ptPT="Partilhar")
s("share_saved", "Saved in Pictures › Repisa", "Guardada en Imágenes › Repisa", "Enregistrée dans Images › Repisa", "In Bilder › Repisa gespeichert",
  "Salvata in Immagini › Repisa", "Salva em Imagens › Repisa", ptPT="Guardada em Imagens › Repisa")
s("share_failed", "Couldn't save the image", "No se pudo guardar la imagen", "Impossible d'enregistrer l'image", "Bild konnte nicht gespeichert werden",
  "Impossibile salvare l'immagine", "Não foi possível salvar a imagem", ptPT="Não foi possível guardar a imagem")

s("wish_shelf", "Wishlist", "Lista de deseos", "Liste de souhaits", "Wunschliste", "Lista dei desideri", "Lista de desejos")
s("wish_on_sale", "%1$d on sale", "%1$d en oferta", "%1$d en promo", "%1$d im Angebot", "%1$d in offerta", "%1$d em promoção")
s("wish_no_price", "No price yet", "Sin precio", "Pas de prix", "Kein Preis", "Senza prezzo", "Sem preço")
s("wish_desc", "Your Steam wishlist as a shelf of its own, with the current price of each game. Tapping a box opens its card with prices by country, all-time low and other stores.",
  "Tu lista de deseos de Steam en una repisa propia, con el precio actual de cada juego. Al tocar una caja se abre su ficha con el precio por país, el mínimo histórico y otras tiendas.",
  "Votre liste de souhaits Steam sur une étagère à part, avec le prix actuel de chaque jeu. Touchez une boîte pour ouvrir sa fiche avec le prix par pays, le plus bas historique et d'autres boutiques.",
  "Deine Steam-Wunschliste als eigenes Regal mit dem aktuellen Preis jedes Spiels. Antippen öffnet die Karte mit Preisen nach Land, Tiefstpreis und anderen Shops.",
  "La tua lista dei desideri di Steam in uno scaffale tutto suo, con il prezzo attuale di ogni gioco. Tocca una scatola per aprire la scheda con prezzi per paese, minimo storico e altri negozi.",
  "Sua lista de desejos da Steam numa estante própria, com o preço atual de cada jogo. Tocar numa caixa abre a ficha com preço por país, menor preço histórico e outras lojas.")
s("wish_show", "Show the wishlist shelf", "Mostrar la repisa de la lista de deseos", "Afficher l'étagère de la liste de souhaits",
  "Wunschlisten-Regal anzeigen", "Mostra lo scaffale della lista dei desideri", "Mostrar a estante da lista de desejos")
s("wish_alerts", "Notify me when a price drops", "Avisarme cuando baje un precio", "M'avertir quand un prix baisse", "Benachrichtigen, wenn ein Preis sinkt",
  "Avvisami quando un prezzo scende", "Avisar quando um preço baixar")
s("wish_alerts_hint", "Prices are checked every time Repisa syncs (when you open it).", "Los precios se miran cada vez que Repisa sincroniza (al abrirla).",
  "Les prix sont vérifiés à chaque synchronisation de Repisa (à l'ouverture).", "Die Preise werden bei jeder Synchronisierung geprüft (beim Öffnen).",
  "I prezzi vengono controllati a ogni sincronizzazione di Repisa (all'apertura).", "Os preços são verificados sempre que o Repisa sincroniza (ao abrir).")
s("wish_none_yet", "Not loaded yet.", "Todavía no se ha cargado.", "Pas encore chargée.", "Noch nicht geladen.", "Non ancora caricata.", "Ainda não carregada.")
s("wish_loaded", "%1$d games on your wishlist", "%1$d juegos en tu lista de deseos", "%1$d jeux dans votre liste de souhaits",
  "%1$d Spiele auf deiner Wunschliste", "%1$d giochi nella tua lista dei desideri", "%1$d jogos na sua lista de desejos")
s("wish_refresh", "Update now", "Actualizar ahora", "Mettre à jour", "Jetzt aktualisieren", "Aggiorna ora", "Atualizar agora")
s("wish_empty", "Your Steam wishlist is empty (or private).", "Tu lista de deseos de Steam está vacía (o es privada).",
  "Votre liste de souhaits Steam est vide (ou privée).", "Deine Steam-Wunschliste ist leer (oder privat).",
  "La tua lista dei desideri di Steam è vuota (o privata).", "Sua lista de desejos da Steam está vazia (ou é privada).")
s("wish_error", "Couldn't load the wishlist: %1$s", "No se pudo cargar la lista de deseos: %1$s", "Impossible de charger la liste de souhaits : %1$s",
  "Wunschliste konnte nicht geladen werden: %1$s", "Impossibile caricare la lista dei desideri: %1$s", "Não foi possível carregar a lista de desejos: %1$s")
s("wish_no_account", "Link your Steam account first", "Vincula primero tu cuenta de Steam", "Liez d'abord votre compte Steam",
  "Verknüpfe zuerst dein Steam-Konto", "Collega prima il tuo account Steam", "Vincule primeiro sua conta Steam", ptPT="Associe primeiro a sua conta Steam")
s("wish_channel", "Wishlist price drops", "Bajadas de precio de la lista de deseos", "Baisses de prix de la liste de souhaits",
  "Preissenkungen der Wunschliste", "Cali di prezzo della lista dei desideri", "Quedas de preço da lista de desejos")
s("wish_drop_title", "💸 %1$s is cheaper", "💸 %1$s ha bajado de precio", "💸 %1$s est moins cher", "💸 %1$s ist günstiger",
  "💸 %1$s costa meno", "💸 %1$s baixou de preço")
s("wish_drop_text", "%1$s → %2$s", "%1$s → %2$s", "%1$s → %2$s", "%1$s → %2$s", "%1$s → %2$s", "%1$s → %2$s")

s("screensaver_title", "Screensaver", "Salvapantallas", "Économiseur d'écran", "Bildschirmschoner", "Salvaschermo", "Proteção de tela",
  ptPT="Proteção de ecrã")
s("screensaver_desc", "After a while without touching anything, your covers float slowly across the cabinet with a big clock. Any button or touch closes it.",
  "Tras un rato sin tocar nada, tus carátulas flotan despacio por la vitrina con un reloj grande. Cualquier botón o toque lo quita.",
  "Après un moment sans rien toucher, vos jaquettes flottent lentement dans la vitrine avec une grande horloge. N'importe quel bouton ou toucher le ferme.",
  "Nach einer Weile ohne Eingabe schweben deine Cover langsam durch die Vitrine, mit großer Uhr. Jede Taste oder Berührung beendet ihn.",
  "Dopo un po' senza toccare nulla, le copertine fluttuano lentamente nella vetrina con un grande orologio. Qualsiasi tasto o tocco lo chiude.",
  "Depois de um tempo sem tocar em nada, suas capas flutuam devagar pela estante com um relógio grande. Qualquer botão ou toque o fecha.",
  ptPT="Depois de algum tempo sem tocar em nada, as capas flutuam devagar pela vitrine com um relógio grande. Qualquer botão ou toque fecha-a.")
s("screensaver_never", "Never", "Nunca", "Jamais", "Nie", "Mai", "Nunca")
s("screensaver_min", "%1$d min", "%1$d min", "%1$d min", "%1$d Min.", "%1$d min", "%1$d min")
s("screensaver_off", "Screensaver off", "Salvapantallas desactivado", "Économiseur désactivé", "Bildschirmschoner aus", "Salvaschermo disattivato",
  "Proteção de tela desativada", ptPT="Proteção de ecrã desativada")
s("screensaver_after", "Starts after %1$d min without touching anything", "Salta a los %1$d min sin tocar nada", "Démarre après %1$d min d'inactivité",
  "Startet nach %1$d Min. ohne Eingabe", "Parte dopo %1$d min senza toccare nulla", "Começa após %1$d min sem tocar em nada")
s("screensaver_try", "Try the screensaver", "Probar salvapantallas", "Essayer l'économiseur", "Bildschirmschoner testen", "Prova il salvaschermo",
  "Testar proteção de tela", ptPT="Experimentar proteção de ecrã")
s("screensaver_hint", "Press any button to come back", "Pulsa cualquier botón para volver", "Appuyez sur un bouton pour revenir",
  "Beliebige Taste drücken, um zurückzukehren", "Premi un tasto qualsiasi per tornare", "Pressione qualquer botão para voltar", ptPT="Prima qualquer botão para voltar")

s("ra_link", "Link RetroAchievements", "Vincular RetroAchievements", "Lier RetroAchievements", "RetroAchievements verknüpfen", "Collega RetroAchievements",
  "Vincular RetroAchievements", ptPT="Associar RetroAchievements")
s("ra_linked", "Linked as %1$s", "Vinculado como %1$s", "Lié en tant que %1$s", "Verknüpft als %1$s", "Collegato come %1$s", "Vinculado como %1$s",
  ptPT="Associado como %1$s")
s("field_tap_to_write", "Press to type", "Pulsa para escribir", "Appuyez pour écrire", "Zum Schreiben drücken", "Premi per scrivere", "Toque para escrever",
  ptPT="Prima para escrever")


s("status_colors", "Status colors", "Colores de los estados", "Couleurs des statuts", "Farben der Status", "Colori degli stati", "Cores dos status",
  ptPT="Cores dos estados")
s("status_colors_hint", "Tap a status to choose its color with the color wheel (or type its code). It changes the ribbon on the boxes, the game page, the statistics… everywhere.",
  "Toca un estado para elegir su color con la rueda (o escribe su código). Cambia la cinta de las cajas, la ficha, las estadísticas… en todas partes.",
  "Touchez un statut pour choisir sa couleur avec la roue (ou tapez son code). Cela change le ruban des boîtes, la fiche, les statistiques… partout.",
  "Tippe auf einen Status, um seine Farbe mit dem Farbrad zu wählen (oder gib den Code ein). Das ändert das Band auf den Hüllen, die Spielseite, die Statistiken … überall.",
  "Tocca uno stato per sceglierne il colore con la ruota (o scrivi il codice). Cambia il nastro sulle custodie, la scheda, le statistiche… ovunque.",
  "Toque um status para escolher a cor na roda (ou digite o código). Muda a faixa das caixas, a ficha, as estatísticas… em todo lugar.",
  ptPT="Toque num estado para escolher a cor na roda (ou escreva o código). Muda a faixa das caixas, a ficha, as estatísticas… em todo o lado.")
s("status_color_default", "default", "de serie", "par défaut", "Standard", "predefinito", "padrão")
s("status_colors_reset", "Back to the default colors", "Volver a los colores de serie", "Revenir aux couleurs par défaut",
  "Standardfarben wiederherstellen", "Torna ai colori predefiniti", "Voltar às cores padrão", ptPT="Voltar às cores predefinidas")
s("theme_custom", "Custom", "Personalizado", "Personnalisé", "Eigenes", "Personalizzato", "Personalizado")
s("theme_custom_hint", "Choose a texture and the colors of the wall, the shelves and the light. Changes apply at once.",
  "Elige una textura y los colores de la pared, las baldas y la luz. Los cambios se aplican al momento.",
  "Choisissez une texture et les couleurs du mur, des étagères et de la lumière. Les changements s'appliquent tout de suite.",
  "Wähle eine Textur und die Farben von Wand, Regalböden und Licht. Änderungen gelten sofort.",
  "Scegli una texture e i colori della parete, dei ripiani e della luce. Le modifiche si applicano subito.",
  "Escolha uma textura e as cores da parede, das prateleiras e da luz. As mudanças são aplicadas na hora.",
  ptPT="Escolha uma textura e as cores da parede, das prateleiras e da luz. As alterações aplicam-se logo.")
s("theme_texture", "Texture", "Textura", "Texture", "Textur", "Texture", "Textura")
s("texture_wood", "Wood", "Madera", "Bois", "Holz", "Legno", "Madeira")
s("texture_metal", "Metal", "Metal", "Métal", "Metall", "Metallo", "Metal")
s("texture_glass", "Glass", "Cristal", "Verre", "Glas", "Vetro", "Vidro")
s("texture_pegboard", "Pegboard", "Panel perforado", "Panneau perforé", "Lochwand", "Pannello forato", "Painel perfurado")
s("theme_color_wall", "Wall color", "Color de la pared", "Couleur du mur", "Wandfarbe", "Colore della parete", "Cor da parede")
s("theme_color_shelf", "Shelf color", "Color de las baldas", "Couleur des étagères", "Farbe der Regalböden", "Colore dei ripiani", "Cor das prateleiras")
s("theme_color_light", "Light color", "Color de la luz", "Couleur de la lumière", "Lichtfarbe", "Colore della luce", "Cor da luz")
s("cal_day_last_only", "Last day you played %1$d game(s) (time not known)", "Último día que jugaste %1$d juego(s) (sin duración)",
  "Dernier jour où vous avez joué à %1$d jeu(x) (durée inconnue)", "Letzter Spieltag für %1$d Spiel(e) (Dauer unbekannt)",
  "Ultimo giorno in cui hai giocato a %1$d gioco/i (durata sconosciuta)", "Último dia em que você jogou %1$d jogo(s) (sem duração)",
  ptPT="Último dia em que jogou %1$d jogo(s) (sem duração)")
s("cal_last_played", "Last time played (from Steam / the emulator, no duration)", "Última vez que lo jugaste (según Steam o el emulador, sin duración)",
  "Dernière partie (selon Steam ou l'émulateur, sans durée)", "Zuletzt gespielt (laut Steam/Emulator, ohne Dauer)",
  "Ultima volta giocato (secondo Steam o l'emulatore, senza durata)", "Última vez que jogou (segundo a Steam ou o emulador, sem duração)")
s("wish_checked", "checked %1$s · store: %2$s", "consultada %1$s · tienda: %2$s", "vérifiée %1$s · magasin : %2$s", "geprüft %1$s · Shop: %2$s",
  "controllata %1$s · negozio: %2$s", "consultada %1$s · loja: %2$s")

s("wish_sort_steam", "Steam order", "Orden de Steam", "Ordre de Steam", "Steam-Reihenfolge", "Ordine di Steam", "Ordem da Steam")
s("wish_sort_name", "Name", "Nombre", "Nom", "Name", "Nome", "Nome")
s("wish_sort_price_desc", "Price: high to low", "Precio: de mayor a menor", "Prix décroissant", "Preis: absteigend", "Prezzo: dal più alto",
  "Preço: maior para menor")
s("wish_sort_price_asc", "Price: low to high", "Precio: de menor a mayor", "Prix croissant", "Preis: aufsteigend", "Prezzo: dal più basso",
  "Preço: menor para maior")
s("wish_sort_discount", "Biggest discount", "Mayor descuento", "Plus grosse remise", "Größter Rabatt", "Sconto maggiore", "Maior desconto")
s("wish_refresh_prices", "Update prices", "Actualizar precios", "Actualiser les prix", "Preise aktualisieren", "Aggiorna prezzi", "Atualizar preços")
s("wish_refreshing", "Checking…", "Consultando…", "Vérification…", "Wird geprüft…", "Controllo…", "Consultando…")
s("wish_background", "Also check with Repisa closed", "Revisar también con Repisa cerrada", "Vérifier aussi avec Repisa fermée",
  "Auch bei geschlossenem Repisa prüfen", "Controlla anche con Repisa chiusa", "Verificar também com o Repisa fechado")
s("wish_background_hint", "Every 6 hours, when there's internet. You'll get a notification for each game that drops in price.",
  "Cada 6 horas, cuando haya internet. Te llega una notificación por cada juego que baje de precio.",
  "Toutes les 6 heures, avec internet. Une notification par jeu dont le prix baisse.",
  "Alle 6 Stunden, wenn Internet da ist. Eine Benachrichtigung pro Spiel, das günstiger wird.",
  "Ogni 6 ore, quando c'è internet. Una notifica per ogni gioco che cala di prezzo.",
  "A cada 6 horas, quando houver internet. Você recebe uma notificação por jogo que baixar de preço.",
  ptPT="A cada 6 horas, quando houver internet. Recebe uma notificação por cada jogo que baixe de preço.")

# ------------------------------------------------------------------ Logros: categorías, platino y recordatorio
s("tier_bronze", "Bronze", "Bronce", "Bronze", "Bronze", "Bronzo", "Bronze")
s("tier_silver", "Silver", "Plata", "Argent", "Silber", "Argento", "Prata")
s("tier_gold", "Gold", "Oro", "Or", "Gold", "Oro", "Ouro")
s("tier_platinum", "Platinum", "Platino", "Platine", "Platin", "Platino", "Platina")
s("plat_title", "Platinum", "Platino", "Platine", "Platin", "Platino", "Platina")
s("plat_got", "Platinum unlocked!", "¡Platino conseguido!", "Platine obtenu !", "Platin freigeschaltet!", "Platino ottenuto!", "Platina conquistada!")
s("plat_left_platform", "%1$d achievements left", "Faltan %1$d logros", "Il reste %1$d succès", "Noch %1$d Erfolge", "Mancano %1$d obiettivi",
  "Faltam %1$d conquistas")
s("plat_left_repisa", "%1$d bronze/silver Repisa achievements left", "Faltan %1$d logros de Repisa de bronce o plata",
  "Il reste %1$d succès Repisa bronze/argent", "Noch %1$d Repisa-Erfolge (Bronze/Silber)", "Mancano %1$d obiettivi Repisa di bronzo/argento",
  "Faltam %1$d conquistas Repisa de bronze/prata")
s("plat_left_status", "mark it as 100 %", "márcalo como 100 %", "marquez-le à 100 %", "auf 100 % setzen", "segnalo al 100 %", "marque como 100 %")
s("plat_new", "Platinum! %1$s", "¡Platino! %1$s", "Platine ! %1$s", "Platin! %1$s", "Platino! %1$s", "Platina! %1$s")
s("plat_count", "platinums", "platinos", "platines", "Platin", "platini", "platinas")
s("plat_collection", "Platinum collection", "Colección de platinos", "Collection de platines", "Platin-Sammlung", "Collezione di platini",
  "Coleção de platinas")
s("plat_none", "No platinums yet. A game gets one when it's marked 100 % and has all its achievements (Steam, RetroAchievements… or, if it has none, all of Repisa's bronze and silver ones).",
  "Aún no hay platinos. Un juego lo consigue cuando está marcado como 100 % y tiene todos sus logros (Steam, RetroAchievements… o, si no tiene, todos los de Repisa de bronce y plata).",
  "Pas encore de platine. Un jeu l'obtient quand il est à 100 % et a tous ses succès (Steam, RetroAchievements… ou, s'il n'en a pas, tous ceux de Repisa en bronze et argent).",
  "Noch kein Platin. Ein Spiel bekommt es, wenn es auf 100 % steht und alle Erfolge hat (Steam, RetroAchievements … oder, wenn es keine hat, alle Repisa-Erfolge in Bronze und Silber).",
  "Ancora nessun platino. Un gioco lo ottiene quando è al 100 % e ha tutti gli obiettivi (Steam, RetroAchievements… o, se non ne ha, tutti quelli di Repisa di bronzo e argento).",
  "Ainda não há platinas. Um jogo ganha quando está em 100 % e tem todas as conquistas (Steam, RetroAchievements… ou, se não tiver, todas as da Repisa de bronze e prata).")
s("aach_title", "Repisa achievements", "Logros de Repisa", "Succès Repisa", "Repisa-Erfolge", "Obiettivi di Repisa", "Conquistas da Repisa")
s("aach_count", "Repisa achievements", "logros de la app", "succès de l'app", "App-Erfolge", "obiettivi dell'app", "conquistas do app")
s("aach_new", "Achievement: %1$s", "Logro: %1$s", "Succès : %1$s", "Erfolg: %1$s", "Obiettivo: %1$s", "Conquista: %1$s")
s("reminder_title", "Play today…", "Hoy juego…", "Aujourd'hui je joue…", "Heute spiele ich …", "Oggi gioco…", "Hoje eu jogo…")
s("reminder_stale", "You haven't touched it in %1$d days", "Llevas %1$d días sin tocarlo", "Pas touché depuis %1$d jours", "Seit %1$d Tagen nicht gespielt",
  "Non lo tocchi da %1$d giorni", "Faz %1$d dias que você não joga", ptPT="Há %1$d dias que não joga")
s("reminder_backlog_hltb", "Waiting in your backlog · about %1$s h", "Esperando en pendientes · unas %1$s h", "En attente · environ %1$s h",
  "Wartet auf dich · ca. %1$s Std.", "In attesa · circa %1$s h", "Esperando nos pendentes · cerca de %1$s h")
s("reminder_backlog", "Waiting in your backlog", "Esperando en pendientes", "En attente dans vos jeux à faire", "Wartet in deinem Backlog",
  "In attesa tra i giochi da fare", "Esperando nos pendentes")
s("cal_release_day", "Wishlist releases (%1$d)", "Estrenos de tu lista de deseos (%1$d)", "Sorties de votre liste de souhaits (%1$d)",
  "Veröffentlichungen deiner Wunschliste (%1$d)", "Uscite della tua lista dei desideri (%1$d)", "Lançamentos da sua lista de desejos (%1$d)")
s("cal_release_soon", "Releases this day", "Sale este día", "Sort ce jour-là", "Erscheint an diesem Tag", "Esce questo giorno", "Lança neste dia")
s("cal_release_out", "Released this day", "Salió este día", "Sorti ce jour-là", "An diesem Tag erschienen", "Uscito questo giorno", "Lançado neste dia")
s("week_title", "Your week", "Tu semana", "Votre semaine", "Deine Woche", "La tua settimana", "Sua semana", ptPT="A sua semana")
s("week_summary", "%1$s · %2$d days playing", "%1$s · %2$d días jugando", "%1$s · %2$d jours de jeu", "%1$s · %2$d Spieltage",
  "%1$s · %2$d giorni di gioco", "%1$s · %2$d dias jogando", ptPT="%1$s · %2$d dias a jogar")

# Descripciones con número
s("rd_hours1", "Play it for 1 hour.", "Juégalo 1 hora.", "Jouez-y 1 heure.", "Spiele es 1 Stunde.", "Giocaci 1 ora.", "Jogue por 1 hora.")
s("rd_hours", "Play it for %1$d hours.", "Juégalo %1$d horas.", "Jouez-y %1$d heures.", "Spiele es %1$d Stunden.", "Giocaci %1$d ore.", "Jogue por %1$d horas.")
s("rd_sessions", "%1$d recorded sessions.", "%1$d partidas anotadas.", "%1$d parties enregistrées.", "%1$d erfasste Sitzungen.",
  "%1$d partite registrate.", "%1$d partidas registradas.")
s("rd_days", "Play it on %1$d different days.", "Juégalo en %1$d días distintos.", "Jouez-y %1$d jours différents.",
  "Spiele es an %1$d verschiedenen Tagen.", "Giocaci in %1$d giorni diversi.", "Jogue em %1$d dias diferentes.")
s("rd_streak", "Play it %1$d days in a row.", "Juégalo %1$d días seguidos.", "Jouez-y %1$d jours d'affilée.", "Spiele es %1$d Tage am Stück.",
  "Giocaci %1$d giorni di fila.", "Jogue %1$d dias seguidos.")
s("rd_months", "Play it in %1$d different months.", "Juégalo en %1$d meses distintos.", "Jouez-y pendant %1$d mois différents.",
  "Spiele es in %1$d verschiedenen Monaten.", "Giocaci in %1$d mesi diversi.", "Jogue em %1$d meses diferentes.")
s("rd_session_hours", "One session of %1$d hours in a row (launched from Repisa).", "Una partida de %1$d horas seguidas (abierta desde Repisa).",
  "Une partie de %1$d heures d'affilée (lancée depuis Repisa).", "Eine Sitzung von %1$d Stunden am Stück (über Repisa gestartet).",
  "Una partita di %1$d ore di fila (avviata da Repisa).", "Uma partida de %1$d horas seguidas (aberta pelo Repisa).")
s("rd_day_hours", "%1$d hours in a single day.", "%1$d horas en un mismo día.", "%1$d heures dans la même journée.", "%1$d Stunden an einem Tag.",
  "%1$d ore in un solo giorno.", "%1$d horas no mesmo dia.")

# Logros de cada juego: nombres y descripciones propias
s("rach_hour1", "Warming up", "Calentando", "Échauffement", "Aufwärmen", "Riscaldamento", "Aquecendo", ptPT="A aquecer")
s("rach_from_repisa", "From the shelf", "Desde la repisa", "Depuis l'étagère", "Aus dem Regal", "Dallo scaffale", "Da estante")
s("rach_from_repisa_d", "Launch it from Repisa and play.", "Ábrelo desde Repisa y juega.", "Lancez-le depuis Repisa et jouez.",
  "Starte es über Repisa und spiele.", "Avvialo da Repisa e gioca.", "Abra pelo Repisa e jogue.")
s("rach_sessions_3", "Be right back", "Vuelvo enseguida", "Je reviens vite", "Bin gleich zurück", "Torno subito", "Já volto")
s("rach_days_2", "Day two", "Segundo día", "Deuxième jour", "Tag zwei", "Secondo giorno", "Segundo dia")
s("rach_session_30m", "Coffee break", "Pausa para el café", "Pause café", "Kaffeepause", "Pausa caffè", "Pausa para o café")
s("rach_session_30m_d", "A 30-minute session (launched from Repisa).", "Una partida de 30 minutos seguidos (abierta desde Repisa).",
  "Une partie de 30 minutes d'affilée (lancée depuis Repisa).", "Eine 30-minütige Sitzung (über Repisa gestartet).",
  "Una partita di 30 minuti di fila (avviata da Repisa).", "Uma partida de 30 minutos seguidos (aberta pelo Repisa).")
s("rach_weekend", "Weekend", "Fin de semana", "Week-end", "Wochenende", "Fine settimana", "Fim de semana")
s("rach_weekend_d", "Play it on a Saturday or Sunday.", "Juégalo un sábado o un domingo.", "Jouez-y un samedi ou un dimanche.",
  "Spiele es an einem Samstag oder Sonntag.", "Giocaci di sabato o domenica.", "Jogue num sábado ou domingo.")
s("rach_evening", "After hours", "Después del trabajo", "Après le travail", "Feierabend", "Dopo il lavoro", "Depois do trabalho")
s("rach_evening_d", "Play it in the evening (7–11 pm).", "Juégalo por la tarde-noche (19–23 h).", "Jouez-y en soirée (19 h–23 h).",
  "Spiele es abends (19–23 Uhr).", "Giocaci di sera (19–23).", "Jogue à noite (19–23 h).")
s("rach_collection", "Well kept", "Bien guardado", "Bien rangé", "Gut verstaut", "Ben conservato", "Bem guardado")
s("rach_collection_d", "Add it to one of your collections.", "Añádelo a una de tus colecciones.", "Ajoutez-le à une de vos collections.",
  "Füge es einer deiner Sammlungen hinzu.", "Aggiungilo a una delle tue collezioni.", "Adicione a uma das suas coleções.")
s("rach_status", "Labelled", "Con estado", "Étiqueté", "Beschriftet", "Etichettato", "Com estado")
s("rach_status_d", "Set its status yourself.", "Ponle un estado a mano.", "Définissez son statut vous-même.", "Setze seinen Status selbst.",
  "Imposta tu il suo stato.", "Defina o estado manualmente.")
s("rach_session_2h", "Long session", "Sesión larga", "Longue session", "Lange Sitzung", "Sessione lunga", "Sessão longa")
s("rach_day_3h", "Gaming afternoon", "Tarde de juego", "Après-midi de jeu", "Spielnachmittag", "Pomeriggio di gioco", "Tarde de jogo")
s("rach_sessions_10", "Regular", "Habitual", "Habitué", "Stammgast", "Abituale", "Habitual")
s("rach_days_7", "A week of play", "Una semana de juego", "Une semaine de jeu", "Eine Woche Spielzeit", "Una settimana di gioco", "Uma semana de jogo")
s("rach_streak_3", "Three in a row", "Tres seguidos", "Trois d'affilée", "Drei am Stück", "Tre di fila", "Três seguidos")
s("rach_three_a_day", "Can't stop", "No puedo parar", "Impossible d'arrêter", "Kann nicht aufhören", "Non riesco a smettere", "Não consigo parar")
s("rach_three_a_day_d", "Three sessions on the same day.", "Tres partidas el mismo día.", "Trois parties le même jour.", "Drei Sitzungen am selben Tag.",
  "Tre partite nello stesso giorno.", "Três partidas no mesmo dia.")
s("rach_night", "Night owl", "Búho", "Oiseau de nuit", "Nachteule", "Nottambulo", "Coruja")
s("rach_night_d", "Start a session between midnight and 5 am (from Repisa).", "Empieza una partida entre medianoche y las 5 (desde Repisa).",
  "Lancez une partie entre minuit et 5 h (depuis Repisa).", "Starte eine Sitzung zwischen Mitternacht und 5 Uhr (über Repisa).",
  "Inizia una partita tra mezzanotte e le 5 (da Repisa).", "Comece uma partida entre meia-noite e as 5 (pelo Repisa).")
s("rach_morning", "Early bird", "Madrugador", "Lève-tôt", "Frühaufsteher", "Mattiniero", "Madrugador")
s("rach_morning_d", "Start a session between 5 and 9 am (from Repisa).", "Empieza una partida entre las 5 y las 9 de la mañana (desde Repisa).",
  "Lancez une partie entre 5 h et 9 h (depuis Repisa).", "Starte eine Sitzung zwischen 5 und 9 Uhr (über Repisa).",
  "Inizia una partita tra le 5 e le 9 (da Repisa).", "Comece uma partida entre as 5 e as 9 da manhã (pelo Repisa).")
s("rach_months_3", "Old friend", "Viejo conocido", "Vieil ami", "Alter Bekannter", "Vecchio amico", "Velho conhecido")
s("rach_weekdays", "All week long", "Toda la semana", "Toute la semaine", "Die ganze Woche", "Tutta la settimana", "A semana toda")
s("rach_weekdays_d", "Play it on every day of the week (Monday to Sunday, any week).", "Juégalo en cada día de la semana (de lunes a domingo, en cualquier semana).",
  "Jouez-y chaque jour de la semaine (du lundi au dimanche, n'importe quelle semaine).", "Spiele es an jedem Wochentag (Montag bis Sonntag, beliebige Woche).",
  "Giocaci ogni giorno della settimana (da lunedì a domenica, qualsiasi settimana).", "Jogue em todos os dias da semana (de segunda a domingo, em qualquer semana).")
s("rach_comeback", "The comeback", "El regreso", "Le retour", "Die Rückkehr", "Il ritorno", "O regresso")
s("rach_comeback_d", "Come back to it after 30 days or more.", "Vuelve a jugarlo tras 30 días o más sin tocarlo.", "Reprenez-le après 30 jours ou plus.",
  "Spiele es nach 30 Tagen oder mehr wieder.", "Riprendilo dopo 30 giorni o più.", "Volte a jogar após 30 dias ou mais.")
s("rach_hltb_main", "The story", "La historia", "L'histoire", "Die Story", "La storia", "A história")
s("rach_hltb_main_d", "Play it as long as its main story lasts (HowLongToBeat; 10 h if unknown).", "Juégalo lo que dura su historia (HowLongToBeat; 10 h si no se sabe).",
  "Jouez-y la durée de l'histoire (HowLongToBeat ; 10 h si inconnu).", "Spiele es so lange wie die Story (HowLongToBeat; 10 Std., wenn unbekannt).",
  "Giocaci quanto dura la storia (HowLongToBeat; 10 h se non si sa).", "Jogue o quanto dura a história (HowLongToBeat; 10 h se não se souber).")
s("rach_hltb_extra", "Explorer", "Explorador", "Explorateur", "Entdecker", "Esploratore", "Explorador")
s("rach_hltb_extra_d", "Play it as long as story + extras last (HowLongToBeat; 20 h if unknown).", "Juégalo lo que duran historia y extras (HowLongToBeat; 20 h si no se sabe).",
  "Jouez-y la durée histoire + extras (HowLongToBeat ; 20 h si inconnu).", "Spiele es so lange wie Story + Extras (HowLongToBeat; 20 Std., wenn unbekannt).",
  "Giocaci quanto durano storia ed extra (HowLongToBeat; 20 h se non si sa).", "Jogue o quanto duram história e extras (HowLongToBeat; 20 h se não se souber).")
s("rach_critic", "Critic", "Crítico", "Critique", "Kritiker", "Critico", "Crítico")
s("rach_critic_d", "Rate it with 4 or more criteria.", "Califícalo con 4 criterios o más.", "Notez-le avec 4 critères ou plus.", "Bewerte es mit 4 oder mehr Kriterien.",
  "Valutalo con 4 o più criteri.", "Avalie com 4 critérios ou mais.")
s("rach_diary", "Game diary", "Diario de juego", "Journal de jeu", "Spieltagebuch", "Diario di gioco", "Diário de jogo")
s("rach_diary_d", "Write notes of 300 characters or more.", "Escribe notas de 300 caracteres o más.", "Écrivez des notes de 300 caractères ou plus.",
  "Schreibe Notizen mit 300 oder mehr Zeichen.", "Scrivi note di 300 caratteri o più.", "Escreva notas de 300 caracteres ou mais.")
s("rach_session_4h", "Marathon", "Maratón", "Marathon", "Marathon", "Maratona", "Maratona")
s("rach_session_8h", "No sleep", "Sin dormir", "Nuit blanche", "Ohne Schlaf", "Senza dormire", "Sem dormir")
s("rach_day_6h", "All-day gaming", "Día entero", "Journée entière", "Ganzer Tag", "Giornata intera", "Dia inteiro")
s("rach_sessions_50", "Routine", "Rutina", "Routine", "Routine", "Routine", "Rotina")
s("rach_sessions_100", "One hundred sessions", "Cien partidas", "Cent parties", "Hundert Sitzungen", "Cento partite", "Cem partidas")
s("rach_days_30", "A month of play", "Un mes de juego", "Un mois de jeu", "Ein Monat Spielzeit", "Un mese di gioco", "Um mês de jogo")
s("rach_streak_7", "Seven in a row", "Siete seguidos", "Sept d'affilée", "Sieben am Stück", "Sette di fila", "Sete seguidos")
s("rach_streak_30", "Never miss a day", "Un mes sin fallar", "Sans faute pendant un mois", "Einen Monat ohne Pause", "Un mese senza saltare", "Um mês sem falhar")
s("rach_months_6", "Half a year", "Medio año", "Six mois", "Ein halbes Jahr", "Mezzo anno", "Meio ano")
s("rach_months_12", "All year round", "Todo el año", "Toute l'année", "Das ganze Jahr", "Tutto l'anno", "O ano todo")
s("rach_seasons", "Four seasons", "Cuatro estaciones", "Quatre saisons", "Vier Jahreszeiten", "Quattro stagioni", "Quatro estações")
s("rach_seasons_d", "Play it in spring, summer, autumn and winter.", "Juégalo en primavera, verano, otoño e invierno.", "Jouez-y au printemps, en été, en automne et en hiver.",
  "Spiele es im Frühling, Sommer, Herbst und Winter.", "Giocaci in primavera, estate, autunno e inverno.", "Jogue na primavera, verão, outono e inverno.")
s("rach_midnight", "Midnight chimes", "Doce campanadas", "Les douze coups", "Mitternacht", "Mezzanotte", "Doze badaladas")
s("rach_midnight_d", "A session that goes past midnight (from Repisa).", "Una partida que pase la medianoche (desde Repisa).",
  "Une partie qui dépasse minuit (depuis Repisa).", "Eine Sitzung über Mitternacht hinaus (über Repisa).", "Una partita oltre la mezzanotte (da Repisa).",
  "Uma partida que passe da meia-noite (pelo Repisa).")
s("rach_new_year", "New Year", "Año nuevo", "Nouvel an", "Neujahr", "Capodanno", "Ano novo")
s("rach_new_year_d", "Play it on January 1st.", "Juégalo un 1 de enero.", "Jouez-y un 1er janvier.", "Spiele es an einem 1. Januar.", "Giocaci il 1° gennaio.",
  "Jogue num 1º de janeiro.", ptPT="Jogue num 1 de janeiro.")
s("rach_anniversary", "Anniversary", "Aniversario", "Anniversaire", "Jahrestag", "Anniversario", "Aniversário")
s("rach_anniversary_d", "Play it a year (or more) after your first recorded session.", "Juégalo un año (o más) después de tu primera partida anotada.",
  "Jouez-y un an (ou plus) après votre première partie enregistrée.", "Spiele es ein Jahr (oder mehr) nach deiner ersten erfassten Sitzung.",
  "Giocaci un anno (o più) dopo la prima partita registrata.", "Jogue um ano (ou mais) depois da sua primeira partida registrada.")
s("rach_hltb_complete", "Completionist", "Completista", "Complétionniste", "Komplettist", "Completista", "Completista")
s("rach_hltb_complete_d", "Play it as long as a 100 % run takes (HowLongToBeat; 40 h if unknown).", "Juégalo lo que dura completarlo al 100 % (HowLongToBeat; 40 h si no se sabe).",
  "Jouez-y la durée d'un 100 % (HowLongToBeat ; 40 h si inconnu).", "Spiele es so lange wie ein 100-%-Durchgang (HowLongToBeat; 40 Std., wenn unbekannt).",
  "Giocaci quanto serve per il 100 % (HowLongToBeat; 40 h se non si sa).", "Jogue o quanto leva para fazer 100 % (HowLongToBeat; 40 h se não se souber).")
s("rach_hltb_double", "No rush", "Sin prisa", "Sans se presser", "Keine Eile", "Senza fretta", "Sem pressa")
s("rach_hltb_double_d", "Play it twice as long as a 100 % run (HowLongToBeat; 80 h if unknown).", "Juégalo el doble de lo que dura completarlo al 100 % (HowLongToBeat; 80 h si no se sabe).",
  "Jouez-y deux fois la durée d'un 100 % (HowLongToBeat ; 80 h si inconnu).", "Spiele es doppelt so lange wie ein 100-%-Durchgang (HowLongToBeat; 80 Std., wenn unbekannt).",
  "Giocaci il doppio del 100 % (HowLongToBeat; 80 h se non si sa).", "Jogue o dobro do tempo de 100 % (HowLongToBeat; 80 h se não se souber).")
s("rach_speedrun", "Speedrunner", "Rápido", "Rapide", "Speedrunner", "Velocista", "Rápido")
s("rach_speedrun_d", "Finish it in less time than its main story (HowLongToBeat).", "Termínalo jugando menos de lo que dura su historia (HowLongToBeat).",
  "Terminez-le en moins de temps que son histoire (HowLongToBeat).", "Beende es in weniger Zeit als die Story (HowLongToBeat).",
  "Finiscilo in meno tempo della storia (HowLongToBeat).", "Termine jogando menos do que dura a história (HowLongToBeat).")
s("rach_hours_50", "50 hours", "50 horas", "50 heures", "50 Stunden", "50 ore", "50 horas")
s("rach_hours_100", "100 hours", "100 horas", "100 heures", "100 Stunden", "100 ore", "100 horas")
s("rach_hours_250", "250 hours", "250 horas", "250 heures", "250 Stunden", "250 ore", "250 horas")
s("rach_hours_500", "500 hours", "500 horas", "500 heures", "500 Stunden", "500 ore", "500 horas")
s("rach_masterpiece", "Masterpiece", "Obra maestra", "Chef-d'œuvre", "Meisterwerk", "Capolavoro", "Obra-prima")
s("rach_masterpiece_d", "Give it a rating of 95 % or more.", "Dale una calificación de 95 % o más.", "Donnez-lui une note de 95 % ou plus.",
  "Bewerte es mit 95 % oder mehr.", "Dagli un voto del 95 % o più.", "Dê uma nota de 95 % ou mais.")
s("rach_hunter", "Trophy hunter", "Cazatrofeos", "Chasseur de trophées", "Trophäenjäger", "Cacciatore di trofei", "Caçador de troféus")
s("rach_hunter_d", "Unlock all of its own achievements (Steam, RetroAchievements…).", "Consigue todos sus logros propios (Steam, RetroAchievements…).",
  "Débloquez tous ses succès (Steam, RetroAchievements…).", "Schalte alle eigenen Erfolge frei (Steam, RetroAchievements …).",
  "Sblocca tutti i suoi obiettivi (Steam, RetroAchievements…).", "Desbloqueie todas as conquistas dele (Steam, RetroAchievements…).")

# Logros de la app
s("ad_games", "Have %1$d games in Repisa.", "Ten %1$d juegos en Repisa.", "Ayez %1$d jeux dans Repisa.", "Habe %1$d Spiele in Repisa.", "Avere %1$d giochi in Repisa.",
  "Tenha %1$d jogos no Repisa.")
s("ad_hours", "Add up %1$d hours across all your games.", "Suma %1$d horas entre todos tus juegos.", "Cumulez %1$d heures sur tous vos jeux.",
  "Sammle %1$d Stunden über alle Spiele.", "Somma %1$d ore tra tutti i tuoi giochi.", "Some %1$d horas entre todos os seus jogos.")
s("ad_finished", "Finished games: %1$d.", "Juegos terminados: %1$d.", "Jeux terminés : %1$d.", "Beendete Spiele: %1$d.", "Giochi finiti: %1$d.", "Jogos terminados: %1$d.")
s("ad_completed", "Games at 100 %%: %1$d.", "Juegos al 100 %%: %1$d.", "Jeux à 100 %% : %1$d.", "Spiele auf 100 %%: %1$d.", "Giochi al 100 %%: %1$d.",
  "Jogos em 100 %%: %1$d.")
s("ad_platinum", "Platinums: %1$d.", "Platinos: %1$d.", "Platines : %1$d.", "Platin: %1$d.", "Platini: %1$d.", "Platinas: %1$d.")
s("ad_rated", "Rated games: %1$d.", "Juegos calificados: %1$d.", "Jeux notés : %1$d.", "Bewertete Spiele: %1$d.", "Giochi valutati: %1$d.", "Jogos avaliados: %1$d.")
s("ad_systems", "Play on %1$d different systems.", "Juega en %1$d sistemas distintos.", "Jouez sur %1$d systèmes différents.", "Spiele auf %1$d verschiedenen Systemen.",
  "Gioca su %1$d sistemi diversi.", "Jogue em %1$d sistemas diferentes.")
s("ad_streak", "Play something %1$d days in a row.", "Juega a lo que sea %1$d días seguidos.", "Jouez à n'importe quoi %1$d jours d'affilée.",
  "Spiele %1$d Tage am Stück, egal was.", "Gioca a qualcosa %1$d giorni di fila.", "Jogue qualquer coisa %1$d dias seguidos.")
s("ad_sessions", "Recorded sessions: %1$d.", "Partidas anotadas: %1$d.", "Parties enregistrées : %1$d.", "Erfasste Sitzungen: %1$d.", "Partite registrate: %1$d.",
  "Partidas registradas: %1$d.")
s("ad_collections", "Collections created: %1$d.", "Colecciones creadas: %1$d.", "Collections créées : %1$d.", "Erstellte Sammlungen: %1$d.",
  "Collezioni create: %1$d.", "Coleções criadas: %1$d.")
s("ad_ach", "Steam / RetroAchievements achievements unlocked: %1$d.", "Logros de Steam o RetroAchievements conseguidos: %1$d.",
  "Succès Steam / RetroAchievements débloqués : %1$d.", "Freigeschaltete Steam-/RetroAchievements-Erfolge: %1$d.",
  "Obiettivi Steam / RetroAchievements sbloccati: %1$d.", "Conquistas Steam / RetroAchievements desbloqueadas: %1$d.")
s("ad_perfect", "Games with all their achievements: %1$d.", "Juegos con todos sus logros: %1$d.", "Jeux avec tous leurs succès : %1$d.",
  "Spiele mit allen Erfolgen: %1$d.", "Giochi con tutti gli obiettivi: %1$d.", "Jogos com todas as conquistas: %1$d.")
s("aach_lib_10", "Getting started", "Primeras cajas", "Premières boîtes", "Erste Hüllen", "Prime scatole", "Primeiras caixas")
s("aach_lib_50", "A proper shelf", "Una buena repisa", "Une belle étagère", "Ein ordentliches Regal", "Uno scaffale vero", "Uma boa estante")
s("aach_lib_100", "Collector", "Coleccionista", "Collectionneur", "Sammler", "Collezionista", "Colecionador")
s("aach_lib_250", "Museum", "Museo", "Musée", "Museum", "Museo", "Museu")
s("aach_lib_500", "Living library", "Biblioteca viviente", "Bibliothèque vivante", "Lebende Bibliothek", "Biblioteca vivente", "Biblioteca viva")
s("aach_tot_100", "100 hours on the clock", "100 horas en el contador", "100 heures au compteur", "100 Stunden auf der Uhr", "100 ore sul contatore",
  "100 horas no contador")
s("aach_tot_500", "Veteran", "Veterano", "Vétéran", "Veteran", "Veterano", "Veterano")
s("aach_tot_1000", "A thousand hours", "Mil horas", "Mille heures", "Tausend Stunden", "Mille ore", "Mil horas")
s("aach_tot_2500", "Legend", "Leyenda", "Légende", "Legende", "Leggenda", "Lenda")
s("aach_fin_1", "Roll the credits", "Créditos", "Générique", "Abspann", "Titoli di coda", "Créditos")
s("aach_fin_10", "Ten endings", "Diez finales", "Dix fins", "Zehn Enden", "Dieci finali", "Dez finais")
s("aach_fin_25", "Closer", "Rematador", "Finisseur", "Abschließer", "Finalizzatore", "Finalizador")
s("aach_fin_50", "Fifty adventures", "Cincuenta aventuras", "Cinquante aventures", "Fünfzig Abenteuer", "Cinquanta avventure", "Cinquenta aventuras")
s("aach_fin_100", "Living history", "Historia viva", "Histoire vivante", "Lebende Geschichte", "Storia vivente", "História viva")
s("aach_cmp_1", "One hundred percent", "Cien por cien", "Cent pour cent", "Hundert Prozent", "Cento per cento", "Cem por cento")
s("aach_cmp_10", "Perfectionist", "Perfeccionista", "Perfectionniste", "Perfektionist", "Perfezionista", "Perfeccionista")
s("aach_cmp_25", "Nothing left", "Nada pendiente", "Plus rien à faire", "Nichts mehr offen", "Niente in sospeso", "Nada pendente")
s("aach_plat_1", "First platinum", "Primer platino", "Premier platine", "Erstes Platin", "Primo platino", "Primeira platina")
s("aach_plat_5", "Platinum collector", "Coleccionista de platinos", "Collectionneur de platines", "Platin-Sammler", "Collezionista di platini",
  "Colecionador de platinas")
s("aach_plat_10", "Platinum crown", "Corona de platino", "Couronne de platine", "Platinkrone", "Corona di platino", "Coroa de platina")
s("aach_plat_25", "Platinum legend", "Leyenda de platino", "Légende de platine", "Platin-Legende", "Leggenda di platino", "Lenda de platina")
s("aach_rate_1", "First opinion", "Primera opinión", "Premier avis", "Erste Meinung", "Prima opinione", "Primeira opinião")
s("aach_rate_10", "Reviewer", "Reseñador", "Critique", "Rezensent", "Recensore", "Resenhista", ptPT="Crítico")
s("aach_rate_50", "Professor", "Catedrático", "Professeur", "Professor", "Professore", "Catedrático")
s("aach_sys_3", "Multiplatform", "Multiplataforma", "Multiplateforme", "Multiplattform", "Multipiattaforma", "Multiplataforma")
s("aach_sys_10", "Console hopper", "Saltaconsolas", "Zappeur de consoles", "Konsolenhüpfer", "Saltaconsole", "Saltador de consolas")
s("aach_sys_20", "Time traveller", "Viajero del tiempo", "Voyageur du temps", "Zeitreisender", "Viaggiatore nel tempo", "Viajante do tempo")
s("aach_streak_7", "Gaming week", "Semana jugona", "Semaine de jeu", "Spielwoche", "Settimana di gioco", "Semana de jogo")
s("aach_streak_30", "Unstoppable", "Imparable", "Inarrêtable", "Unaufhaltsam", "Inarrestabile", "Imparável")
s("aach_streak_100", "One hundred days", "Cien días", "Cent jours", "Hundert Tage", "Cento giorni", "Cem dias")
s("aach_ses_10", "Taking notes", "Tomando nota", "Prise de notes", "Mitgeschrieben", "Prendo nota", "Anotando", ptPT="A tomar nota")
s("aach_ses_100", "Logbook", "Bitácora", "Journal de bord", "Logbuch", "Diario di bordo", "Diário de bordo")
s("aach_ses_500", "Chronicler", "Cronista", "Chroniqueur", "Chronist", "Cronista", "Cronista")
s("aach_coll_1", "Organised", "Ordenado", "Organisé", "Ordentlich", "Ordinato", "Organizado")
s("aach_coll_5", "Archivist", "Archivero", "Archiviste", "Archivar", "Archivista", "Arquivista")
s("aach_ach_100", "Hunter", "Cazador", "Chasseur", "Jäger", "Cacciatore", "Caçador")
s("aach_ach_1000", "Great hunter", "Gran cazador", "Grand chasseur", "Großer Jäger", "Grande cacciatore", "Grande caçador")
s("aach_ach_5000", "Hall of fame", "Salón de la fama", "Panthéon", "Ruhmeshalle", "Hall of fame", "Hall da fama")
s("aach_perf_1", "Perfect game", "Juego perfecto", "Jeu parfait", "Perfektes Spiel", "Gioco perfetto", "Jogo perfeito")
s("aach_perf_10", "Ten perfect games", "Diez perfectos", "Dix parfaits", "Zehn perfekte", "Dieci perfetti", "Dez perfeitos")
s("aach_abandon", "Life's too short", "La vida es corta", "La vie est courte", "Das Leben ist kurz", "La vita è breve", "A vida é curta")
s("aach_abandon_d", "Mark a game as abandoned.", "Marca un juego como abandonado.", "Marquez un jeu comme abandonné.", "Markiere ein Spiel als abgebrochen.",
  "Segna un gioco come abbandonato.", "Marque um jogo como abandonado.")
s("aach_theme", "Redecorating", "Redecorando", "Nouvelle déco", "Neu eingerichtet", "Nuovo arredamento", "Redecorando", ptPT="A redecorar")
s("aach_theme_d", "Use a cabinet theme other than walnut.", "Usa un tema de vitrina distinto del nogal.", "Utilisez un thème de vitrine autre que le noyer.",
  "Nutze ein anderes Vitrinen-Thema als Nussbaum.", "Usa un tema della vetrina diverso dal noce.", "Use um tema de estante diferente da nogueira.")
s("aach_custom_theme", "Interior designer", "Interiorista", "Décorateur", "Innenarchitekt", "Arredatore", "Decorador")
s("aach_custom_theme_d", "Use your own custom theme.", "Usa tu propio tema personalizado.", "Utilisez votre propre thème personnalisé.",
  "Nutze dein eigenes Thema.", "Usa il tuo tema personalizzato.", "Use o seu próprio tema personalizado.")
s("aach_wish_10", "Dreamer", "Soñador", "Rêveur", "Träumer", "Sognatore", "Sonhador")
s("aach_wish_10_d", "Have 10 games on your Steam wishlist.", "Ten 10 juegos en tu lista de deseos de Steam.", "Ayez 10 jeux dans votre liste de souhaits Steam.",
  "Habe 10 Spiele auf deiner Steam-Wunschliste.", "Avere 10 giochi nella lista dei desideri di Steam.", "Tenha 10 jogos na sua lista de desejos da Steam.")

s("consoles_title", "My consoles", "Mis consolas", "Mes consoles", "Meine Konsolen", "Le mie console", "Meus consoles", ptPT="As minhas consolas")
s("consoles_sub", "%1$d systems · %2$s · tap one to see its games", "%1$d sistemas · %2$s · toca una para ver sus juegos",
  "%1$d systèmes · %2$s · touchez-en une pour voir ses jeux", "%1$d Systeme · %2$s · tippe eine an, um ihre Spiele zu sehen",
  "%1$d sistemi · %2$s · tocca una per vedere i suoi giochi", "%1$d sistemas · %2$s · toque em um para ver os jogos",
  ptPT="%1$d sistemas · %2$s · toque numa para ver os jogos")
s("console_card", "%1$s · %2$s on this console", "%1$s · %2$s en esta consola", "%1$s · %2$s sur cette console", "%1$s · %2$s auf dieser Konsole",
  "%1$s · %2$s su questa console", "%1$s · %2$s neste console", ptPT="%1$s · %2$s nesta consola")

s("status_genres", "Checking genres (%1$d/%2$d)…", "Revisando géneros (%1$d/%2$d)…", "Vérification des genres (%1$d/%2$d)…",
  "Genres werden geprüft (%1$d/%2$d)…", "Controllo dei generi (%1$d/%2$d)…", "Revisando gêneros (%1$d/%2$d)…", ptPT="A rever géneros (%1$d/%2$d)…")
s("also_known_as", "Also known as: %1$s", "También conocido como: %1$s", "Aussi connu sous : %1$s", "Auch bekannt als: %1$s",
  "Noto anche come: %1$s", "Também conhecido como: %1$s")
s("genres_pick", "Tap to add or remove:", "Toca para añadir o quitar:", "Touchez pour ajouter ou retirer :",
  "Zum Hinzufügen oder Entfernen tippen:", "Tocca per aggiungere o togliere:", "Toque para adicionar ou remover:")

s("status_genres_steam", "Checking Steam genres…", "Revisando géneros de Steam…", "Vérification des genres Steam…",
  "Steam-Genres werden geprüft…", "Controllo dei generi di Steam…", "Revisando gêneros da Steam…", ptPT="A rever géneros da Steam…")
s("find_missing_genres", "Find missing genres", "Buscar géneros que faltan", "Chercher les genres manquants",
  "Fehlende Genres suchen", "Cerca generi mancanti", "Buscar gêneros que faltam", ptPT="Procurar géneros em falta")
s("genres_hint", "Genres come from Steam community tags (Steam and Epic) and from Wikidata (emulators). Games without one are searched again.",
  "Los géneros salen de las etiquetas de la comunidad de Steam (Steam y Epic) y de Wikidata (emuladores). Los juegos sin género se vuelven a buscar.",
  "Les genres viennent des tags de la communauté Steam (Steam et Epic) et de Wikidata (émulateurs). Les jeux sans genre sont recherchés à nouveau.",
  "Genres stammen aus den Steam-Community-Tags (Steam und Epic) und aus Wikidata (Emulatoren). Spiele ohne Genre werden erneut gesucht.",
  "I generi vengono dai tag della community di Steam (Steam ed Epic) e da Wikidata (emulatori). I giochi senza genere vengono cercati di nuovo.",
  "Os gêneros vêm das tags da comunidade Steam (Steam e Epic) e do Wikidata (emuladores). Jogos sem gênero são buscados de novo.",
  ptPT="Os géneros vêm das etiquetas da comunidade Steam (Steam e Epic) e do Wikidata (emuladores). Os jogos sem género são procurados de novo.")
s("msg_genres_found", "Genres found for %1$d of %2$d games without one.", "Géneros encontrados para %1$d de %2$d juegos sin género.",
  "Genres trouvés pour %1$d jeux sur %2$d sans genre.", "Genres für %1$d von %2$d Spielen ohne Genre gefunden.",
  "Generi trovati per %1$d di %2$d giochi senza genere.", "Gêneros encontrados para %1$d de %2$d jogos sem gênero.",
  ptPT="Géneros encontrados para %1$d de %2$d jogos sem género.")

s("msg_genres_retry", "%1$d couldn't be checked now (the service asked to wait): they'll be retried automatically.",
  "%1$d no se pudieron consultar ahora (el servicio pidió esperar): se reintentarán solos.",
  "%1$d n'ont pas pu être vérifiés (le service a demandé d'attendre) : nouvel essai automatique plus tard.",
  "%1$d konnten gerade nicht geprüft werden (der Dienst bat zu warten): sie werden automatisch erneut versucht.",
  "%1$d non sono stati controllati ora (il servizio ha chiesto di attendere): verranno ritentati da soli.",
  "%1$d não puderam ser consultados agora (o serviço pediu para esperar): serão tentados de novo sozinhos.",
  ptPT="%1$d não puderam ser consultados agora (o serviço pediu para esperar): serão tentados de novo automaticamente.")

# ------------------------------------------------------------------ Guía de inicio (0.15.3) y tutorial
s("onb_done_body",
  "Now a quick tutorial shows you what each button does (replay it any time with the “?” in Settings).\nController: D-pad to move · A details · X play · Y favourite · B back · L1/R1 platform · Select shelves · Start settings.",
  "Ahora un tutorial rápido te enseña para qué sirve cada botón (lo puedes repetir cuando quieras con el «?» de Ajustes).\nMando: cruceta para moverte · A ficha · X jugar · Y favorito · B atrás · L1/R1 plataforma · Select repisas · Start ajustes.",
  "Un petit tutoriel vous montre maintenant à quoi sert chaque bouton (à revoir quand vous voulez avec le « ? » des Réglages).\nManette : croix pour se déplacer · A fiche · X jouer · Y favori · B retour · L1/R1 plateforme · Select étagères · Start réglages.",
  "Jetzt zeigt dir ein kurzes Tutorial, wofür jeder Knopf ist (jederzeit wieder über das „?“ in den Einstellungen).\nController: Steuerkreuz bewegen · A Details · X spielen · Y Favorit · B zurück · L1/R1 Plattform · Select Regale · Start Einstellungen.",
  "Ora un breve tutorial ti mostra a cosa serve ogni pulsante (puoi rivederlo quando vuoi con il «?» delle Impostazioni).\nController: croce per muoverti · A scheda · X gioca · Y preferito · B indietro · L1/R1 piattaforma · Select scaffali · Start impostazioni.",
  "Agora um tutorial rápido mostra para que serve cada botão (repita quando quiser com o “?” das Configurações).\nControle: direcional para mover · A ficha · X jogar · Y favorito · B voltar · L1/R1 plataforma · Select estantes · Start configurações.",
  ptPT="Agora um tutorial rápido mostra para que serve cada botão (repita quando quiser com o “?” das Definições).\nComando: direcional para mover · A ficha · X jogar · Y favorito · B voltar · L1/R1 plataforma · Select prateleiras · Start definições.")
s("onb_ra_title", "Achievements for your emulators", "Logros de tus emuladores", "Succès de vos émulateurs", "Erfolge für deine Emulatoren",
  "Obiettivi dei tuoi emulatori", "Conquistas dos seus emuladores")
s("onb_ra_body",
  "Recommended: link RetroAchievements (free) to see the achievements of your emulated games (GB, GBA, DS, N64, SNES, PS1, PS2, PSP, GameCube…). You only need your username and your “Web API Key” (retroachievements.org → Settings → Keys).",
  "Recomendado: vincula RetroAchievements (gratis) para ver los logros de tus juegos emulados (GB, GBA, DS, N64, SNES, PS1, PS2, PSP, GameCube…). Solo hace falta tu usuario y tu clave «Web API Key» (retroachievements.org → Settings → Keys).",
  "Recommandé : reliez RetroAchievements (gratuit) pour voir les succès de vos jeux émulés (GB, GBA, DS, N64, SNES, PS1, PS2, PSP, GameCube…). Il suffit de votre pseudo et de votre « Web API Key » (retroachievements.org → Settings → Keys).",
  "Empfohlen: Verknüpfe RetroAchievements (kostenlos), um die Erfolge deiner emulierten Spiele zu sehen (GB, GBA, DS, N64, SNES, PS1, PS2, PSP, GameCube…). Du brauchst nur deinen Benutzernamen und deinen „Web API Key“ (retroachievements.org → Settings → Keys).",
  "Consigliato: collega RetroAchievements (gratis) per vedere gli obiettivi dei tuoi giochi emulati (GB, GBA, DS, N64, SNES, PS1, PS2, PSP, GameCube…). Servono solo il tuo utente e la tua «Web API Key» (retroachievements.org → Settings → Keys).",
  "Recomendado: vincule o RetroAchievements (grátis) para ver as conquistas dos seus jogos emulados (GB, GBA, DS, N64, SNES, PS1, PS2, PSP, GameCube…). Só precisa do seu usuário e da sua “Web API Key” (retroachievements.org → Settings → Keys).",
  ptPT="Recomendado: ligue o RetroAchievements (grátis) para ver as conquistas dos seus jogos emulados (GB, GBA, DS, N64, SNES, PS1, PS2, PSP, GameCube…). Só precisa do seu utilizador e da sua “Web API Key” (retroachievements.org → Settings → Keys).")
s("onb_sgdb_title", "More covers", "Más carátulas", "Plus de jaquettes", "Mehr Cover", "Più copertine", "Mais capas", es419="Más portadas")
s("onb_sgdb_body",
  "Recommended: SteamGridDB is a free cover database. With its key, Repisa finds the box art of many more games (especially emulated and lesser-known ones). Create an account, copy your key from Preferences → API and paste it in Settings → Covers and data.",
  "Recomendado: SteamGridDB es una base de carátulas gratuita. Con su clave, Repisa encuentra la caja de muchos más juegos (sobre todo de emuladores y juegos poco conocidos). Crea una cuenta, copia tu clave en Preferencias → API y pégala en Ajustes → Carátulas y datos.",
  "Recommandé : SteamGridDB est une base de jaquettes gratuite. Avec sa clé, Repisa trouve la boîte de bien plus de jeux (surtout émulés et peu connus). Créez un compte, copiez votre clé dans Preferences → API et collez-la dans Réglages → Jaquettes et données.",
  "Empfohlen: SteamGridDB ist eine kostenlose Cover-Datenbank. Mit ihrem Schlüssel findet Repisa die Hülle von viel mehr Spielen (vor allem emulierten und weniger bekannten). Konto erstellen, Schlüssel unter Preferences → API kopieren und in Einstellungen → Cover und Daten einfügen.",
  "Consigliato: SteamGridDB è un archivio di copertine gratuito. Con la sua chiave, Repisa trova la custodia di molti più giochi (soprattutto emulati e poco noti). Crea un account, copia la chiave in Preferences → API e incollala in Impostazioni → Copertine e dati.",
  "Recomendado: o SteamGridDB é uma base de capas gratuita. Com a chave dele, o Repisa encontra a caixa de muitos mais jogos (sobretudo emulados e pouco conhecidos). Crie uma conta, copie sua chave em Preferences → API e cole em Configurações → Capas e dados.",
  es419="Recomendado: SteamGridDB es una base de portadas gratuita. Con su clave, Repisa encuentra la caja de muchos más juegos (sobre todo de emuladores y juegos poco conocidos). Crea una cuenta, copia tu clave en Preferencias → API y pégala en Ajustes → Portadas y datos.",
  ptPT="Recomendado: o SteamGridDB é uma base de capas gratuita. Com a chave, o Repisa encontra a caixa de muitos mais jogos (sobretudo emulados e pouco conhecidos). Crie uma conta, copie a chave em Preferences → API e cole-a em Definições → Capas e dados.")
s("onb_sgdb_done", "SteamGridDB key saved", "Clave de SteamGridDB guardada", "Clé SteamGridDB enregistrée", "SteamGridDB-Schlüssel gespeichert",
  "Chiave SteamGridDB salvata", "Chave do SteamGridDB salva", ptPT="Chave do SteamGridDB guardada")
s("onb_sgdb_paste", "Paste the key in Settings", "Pegar la clave en Ajustes", "Coller la clé dans les Réglages", "Schlüssel in den Einstellungen einfügen",
  "Incolla la chiave nelle Impostazioni", "Colar a chave nas Configurações", ptPT="Colar a chave nas Definições")
s("wrapped_soon", "Your year in Repisa · on %1$s", "Tu año en Repisa · el %1$s", "Votre année sur Repisa · le %1$s", "Dein Jahr in Repisa · am %1$s",
  "Il tuo anno su Repisa · il %1$s", "Seu ano no Repisa · em %1$s", ptPT="O seu ano no Repisa · a %1$s")
s("tour_skip", "Skip tutorial", "Saltar tutorial", "Passer le tutoriel", "Tutorial überspringen", "Salta il tutorial", "Pular tutorial", ptPT="Saltar tutorial")
s("tour_prev", "Previous", "Anterior", "Précédent", "Zurück", "Indietro", "Anterior")
s("tour_next", "Next", "Siguiente", "Suivant", "Weiter", "Avanti", "Próximo", ptPT="Seguinte")
s("tour_finish", "Let's play!", "¡A jugar!", "À vous de jouer !", "Los, spielen!", "Si gioca!", "Bora jogar!", ptPT="Vamos jogar!")
s("tour_hello_t", "A quick tour of Repisa", "Te enseño Repisa", "Petit tour de Repisa", "Kurze Tour durch Repisa", "Un giro in Repisa", "Um tour pelo Repisa")
s("tour_hello_b",
  "A quick look at every button. Use Next and Previous, or skip it whenever you want: you can replay it with the “?” button in Settings.",
  "Un repaso rápido de cada botón. Usa «Siguiente» y «Anterior», o sáltalo cuando quieras: lo puedes repetir con el botón «?» de Ajustes.",
  "Un aperçu rapide de chaque bouton. Utilisez Suivant et Précédent, ou passez quand vous voulez : vous pouvez le revoir avec le bouton « ? » des Réglages.",
  "Ein kurzer Blick auf jeden Knopf. Mit Weiter und Zurück, oder jederzeit überspringen: Mit dem „?“ in den Einstellungen siehst du es wieder.",
  "Uno sguardo veloce a ogni pulsante. Usa Avanti e Indietro, o saltalo quando vuoi: puoi rivederlo con il pulsante «?» delle Impostazioni.",
  "Uma olhada rápida em cada botão. Use Próximo e Anterior, ou pule quando quiser: dá para repetir com o botão “?” das Configurações.",
  ptPT="Uma vista rápida de cada botão. Use Seguinte e Anterior, ou salte quando quiser: pode repeti-lo com o botão “?” das Definições.")
s("tour_ach_t", "Achievements", "Logros", "Succès", "Erfolge", "Obiettivi", "Conquistas")
s("tour_ach_b",
  "Your Steam and RetroAchievements achievements and Repisa's own (53 per game), with your 💎 platinums.",
  "Tus logros de Steam y RetroAchievements, y los de Repisa (53 por juego), con tus platinos 💎.",
  "Vos succès Steam et RetroAchievements, et ceux de Repisa (53 par jeu), avec vos platines 💎.",
  "Deine Steam- und RetroAchievements-Erfolge und die von Repisa (53 pro Spiel), mit deinen 💎 Platin.",
  "I tuoi obiettivi di Steam e RetroAchievements e quelli di Repisa (53 per gioco), con i tuoi platini 💎.",
  "Suas conquistas da Steam e do RetroAchievements, e as do Repisa (53 por jogo), com suas platinas 💎.")
s("tour_stats_t", "Statistics", "Estadísticas", "Statistiques", "Statistiken", "Statistiche", "Estatísticas")
s("tour_stats_b",
  "Tap the totals for your statistics. Inside: the play calendar (what you played each day and when your wishlist games come out), “My consoles” and, every 8 October, “Your year in Repisa”.",
  "Toca los totales para ver tus estadísticas. Dentro tienes el calendario de partidas (qué jugaste cada día y cuándo salen los juegos de tu lista de deseos), «Mis consolas» y, cada 8 de octubre, «Tu año en Repisa».",
  "Touchez les totaux pour vos statistiques. Dedans : le calendrier des parties (ce que vous avez joué chaque jour et la sortie des jeux de votre liste de souhaits), « Mes consoles » et, chaque 8 octobre, « Votre année sur Repisa ».",
  "Tippe auf die Summen für deine Statistiken. Darin: der Spielkalender (was du an jedem Tag gespielt hast und wann deine Wunschlisten-Spiele erscheinen), „Meine Konsolen“ und jeden 8. Oktober „Dein Jahr in Repisa“.",
  "Tocca i totali per le statistiche. Dentro: il calendario delle partite (cosa hai giocato ogni giorno e quando escono i giochi della tua lista dei desideri), «Le mie console» e, ogni 8 ottobre, «Il tuo anno su Repisa».",
  "Toque nos totais para ver suas estatísticas. Dentro: o calendário de partidas (o que jogou cada dia e quando saem os jogos da sua lista de desejos), “Meus consoles” e, todo 8 de outubro, “Seu ano no Repisa”.",
  ptPT="Toque nos totais para ver as suas estatísticas. Dentro: o calendário de partidas (o que jogou em cada dia e quando saem os jogos da sua lista de desejos), “As minhas consolas” e, a cada 8 de outubro, “O seu ano no Repisa”.")
s("tour_search_t", "Search", "Buscar", "Rechercher", "Suchen", "Cerca", "Buscar", ptPT="Procurar")
s("tour_search_b", "Search by title (in any language), genre, studio or console.",
  "Busca por título (en español, en inglés…), género, estudio o consola.", "Cherchez par titre (dans n'importe quelle langue), genre, studio ou console.",
  "Suche nach Titel (in jeder Sprache), Genre, Studio oder Konsole.", "Cerca per titolo (in qualsiasi lingua), genere, studio o console.",
  "Busque por título (em qualquer idioma), gênero, estúdio ou console.", ptPT="Procure por título (em qualquer idioma), género, estúdio ou consola.")
s("tour_random_t", "Which game?", "¿A qué juego?", "À quel jeu ?", "Welches Spiel?", "A cosa gioco?", "Qual jogo?")
s("tour_random_b", "A cover roulette picks for you, with filters for your tastes, backlog, platform and length.",
  "Una ruleta de carátulas elige por ti, con filtros por tus gustos, pendientes, plataforma y duración.",
  "Une roulette de jaquettes choisit pour vous, avec des filtres par goûts, jeux en attente, plateforme et durée.",
  "Ein Cover-Roulette wählt für dich, mit Filtern nach Geschmack, Backlog, Plattform und Länge.",
  "Una roulette di copertine sceglie per te, con filtri per gusti, giochi in attesa, piattaforma e durata.",
  "Uma roleta de capas escolhe por você, com filtros por gostos, pendentes, plataforma e duração.",
  ptPT="Uma roleta de capas escolhe por si, com filtros por gostos, pendentes, plataforma e duração.")
s("tour_ratings_t", "My ratings", "Mis calificaciones", "Mes notes", "Meine Bewertungen", "I miei voti", "Minhas avaliações", ptPT="As minhas avaliações")
s("tour_ratings_b", "Your rated games. There you can create your own scale and your own template of criteria for rating.",
  "Tus juegos calificados. Ahí puedes crear tu propia escala y tu propia plantilla de criterios para calificar.",
  "Vos jeux notés. Vous pouvez y créer votre propre échelle et votre modèle de critères.",
  "Deine bewerteten Spiele. Dort kannst du deine eigene Skala und Kriterienvorlage erstellen.",
  "I tuoi giochi votati. Lì puoi creare la tua scala e il tuo modello di criteri.",
  "Seus jogos avaliados. Ali você cria sua própria escala e seu modelo de critérios.", ptPT="Os seus jogos avaliados. Aí pode criar a sua escala e o seu modelo de critérios.")
s("tour_sync_t", "Sync", "Sincronizar", "Synchroniser", "Synchronisieren", "Sincronizza", "Sincronizar")
s("tour_sync_b", "Brings new games and hours from Steam, Epic and your emulators.",
  "Trae los juegos y las horas nuevas de Steam, Epic y tus emuladores.", "Récupère les nouveaux jeux et heures de Steam, Epic et vos émulateurs.",
  "Holt neue Spiele und Stunden von Steam, Epic und deinen Emulatoren.", "Porta i nuovi giochi e ore da Steam, Epic e dai tuoi emulatori.",
  "Traz os jogos e as horas novas da Steam, Epic e dos seus emuladores.")
s("tour_filters_t", "Platforms", "Plataformas", "Plateformes", "Plattformen", "Piattaforme", "Plataformas")
s("tour_filters_b", "Show everything or only Steam, Epic or emulators. With the controller, L1 and R1.",
  "Muestra todo o solo Steam, Epic o emuladores. Con el mando, L1 y R1.", "Tout afficher ou seulement Steam, Epic ou les émulateurs. À la manette, L1 et R1.",
  "Alles zeigen oder nur Steam, Epic oder Emulatoren. Mit dem Controller L1 und R1.", "Mostra tutto o solo Steam, Epic o emulatori. Con il controller, L1 e R1.",
  "Mostre tudo ou só Steam, Epic ou emuladores. No controle, L1 e R1.", ptPT="Mostre tudo ou só Steam, Epic ou emuladores. No comando, L1 e R1.")
s("tour_sort_t", "Sort and shelves", "Ordenar y repisas", "Trier et étagères", "Sortieren und Regale", "Ordina e scaffali", "Ordenar e estantes", ptPT="Ordenar e prateleiras")
s("tour_sort_b", "Sort by name, hours, last played, year, rating… and group the shelves by status, genre, console and more. With the controller, Select.",
  "Ordena por nombre, horas, última partida, año, nota… y agrupa las repisas por estado, género, consola y más. Con el mando, Select.",
  "Triez par nom, heures, dernière partie, année, note… et regroupez les étagères par statut, genre, console et plus. À la manette, Select.",
  "Sortiere nach Name, Stunden, zuletzt gespielt, Jahr, Bewertung … und gruppiere die Regale nach Status, Genre, Konsole und mehr. Mit dem Controller Select.",
  "Ordina per nome, ore, ultima partita, anno, voto… e raggruppa gli scaffali per stato, genere, console e altro. Con il controller, Select.",
  "Ordene por nome, horas, última partida, ano, nota… e agrupe as estantes por status, gênero, console e mais. No controle, Select.",
  ptPT="Ordene por nome, horas, última partida, ano, nota… e agrupe as prateleiras por estado, género, consola e mais. No comando, Select.")
s("tour_shelves_t", "Your shelves", "Tus repisas", "Vos étagères", "Deine Regale", "I tuoi scaffali", "Suas estantes", ptPT="As suas prateleiras")
s("tour_shelves_b",
  "Tap a box for its details (controller: A details, X play, Y favourite). Long-press one to select several. Tap a shelf's gold plaque to fold it. “Continue playing” has your latest games.",
  "Toca una caja para ver su ficha (con el mando: A ficha, X jugar, Y favorito). Mantén pulsada una para seleccionar varias. Toca la placa dorada de una repisa para plegarla. «Seguir jugando» tiene los últimos que jugaste.",
  "Touchez une boîte pour sa fiche (manette : A fiche, X jouer, Y favori). Appui long pour en sélectionner plusieurs. Touchez la plaque dorée d'une étagère pour la replier. « Continuer » contient vos derniers jeux.",
  "Tippe auf eine Hülle für die Details (Controller: A Details, X spielen, Y Favorit). Lange drücken, um mehrere auszuwählen. Tippe auf das goldene Schild eines Regals, um es einzuklappen. „Weiterspielen“ zeigt deine letzten Spiele.",
  "Tocca una custodia per la scheda (controller: A scheda, X gioca, Y preferito). Tieni premuto per selezionarne più di una. Tocca la targa dorata di uno scaffale per chiuderlo. «Continua a giocare» ha gli ultimi giochi.",
  "Toque numa caixa para ver a ficha (controle: A ficha, X jogar, Y favorito). Segure uma para selecionar várias. Toque na placa dourada de uma estante para recolhê-la. “Continuar jogando” tem os últimos que jogou.",
  ptPT="Toque numa caixa para ver a ficha (comando: A ficha, X jogar, Y favorito). Mantenha premida uma para selecionar várias. Toque na placa dourada de uma prateleira para a recolher. “Continuar a jogar” tem os últimos que jogou.")
s("tour_scroll_t", "Quick scroll", "Barra rápida", "Défilement rapide", "Schnell scrollen", "Scorrimento rapido", "Rolagem rápida", ptPT="Deslocamento rápido")
s("tour_scroll_b", "Drag it to move up and down fast; it tells you which shelf you're reaching.",
  "Arrástrala para subir y bajar rápido; te dice a qué repisa llegas.", "Faites-la glisser pour monter et descendre vite ; elle indique l'étagère atteinte.",
  "Zieh sie, um schnell hoch und runter zu scrollen; sie zeigt, bei welchem Regal du bist.", "Trascinala per salire e scendere veloce; ti dice a quale scaffale arrivi.",
  "Arraste para subir e descer rápido; ela mostra a qual estante você chega.", ptPT="Arraste para subir e descer depressa; mostra a que prateleira chega.")
s("tour_settings_t", "Settings", "Ajustes", "Réglages", "Einstellungen", "Impostazioni", "Configurações", ptPT="Definições")
s("tour_settings_b", "Everything else lives here. Let's take a look.", "Todo lo demás está aquí. Vamos a verlo.", "Tout le reste est ici. Allons voir.",
  "Alles andere ist hier. Schauen wir es uns an.", "Tutto il resto è qui. Diamo un'occhiata.", "Todo o resto está aqui. Vamos ver.")
s("tour_accounts_t", "Your accounts", "Tus cuentas", "Vos comptes", "Deine Konten", "I tuoi account", "Suas contas", ptPT="As suas contas")
s("tour_accounts_b", "Link Steam (with your Family group), Epic Games and, below, RetroAchievements; sync or unlink them.",
  "Vincula Steam (con tu grupo familiar), Epic Games y, más abajo, RetroAchievements; sincronízalos o desvincúlalos.",
  "Reliez Steam (avec votre famille), Epic Games et, plus bas, RetroAchievements ; synchronisez-les ou déliez-les.",
  "Verknüpfe Steam (mit deiner Familie), Epic Games und weiter unten RetroAchievements; synchronisieren oder trennen.",
  "Collega Steam (con il gruppo famiglia), Epic Games e, più sotto, RetroAchievements; sincronizzali o scollegali.",
  "Vincule a Steam (com seu grupo familiar), a Epic Games e, mais abaixo, o RetroAchievements; sincronize ou desvincule.",
  ptPT="Ligue a Steam (com o seu grupo familiar), a Epic Games e, mais abaixo, o RetroAchievements; sincronize ou desligue.")
s("tour_emus_t", "Emulators", "Emuladores", "Émulateurs", "Emulatoren", "Emulatori", "Emuladores")
s("tour_emus_b", "Your ROM folders, ES-DE, RetroArch and Cocoon, and which emulator opens each console.",
  "Tus carpetas de ROMs, ES-DE, RetroArch y Cocoon, y qué emulador abre cada consola.", "Vos dossiers de ROM, ES-DE, RetroArch et Cocoon, et quel émulateur ouvre chaque console.",
  "Deine ROM-Ordner, ES-DE, RetroArch und Cocoon, und welcher Emulator welche Konsole öffnet.", "Le tue cartelle di ROM, ES-DE, RetroArch e Cocoon, e quale emulatore apre ogni console.",
  "Suas pastas de ROMs, ES-DE, RetroArch e Cocoon, e qual emulador abre cada console.", ptPT="As suas pastas de ROMs, ES-DE, RetroArch e Cocoon, e que emulador abre cada consola.")
s("tour_covers_t", "Covers and data", "Carátulas y datos", "Jaquettes et données", "Cover und Daten", "Copertine e dati", "Capas e dados", es419="Portadas y datos")
s("tour_covers_b", "Find missing covers and genres, and add your free SteamGridDB key for many more covers.",
  "Busca las carátulas y los géneros que falten, y pon tu clave gratuita de SteamGridDB para tener muchas más carátulas.",
  "Cherchez les jaquettes et genres manquants, et ajoutez votre clé SteamGridDB gratuite pour bien plus de jaquettes.",
  "Fehlende Cover und Genres suchen und deinen kostenlosen SteamGridDB-Schlüssel für viel mehr Cover eintragen.",
  "Cerca copertine e generi mancanti e aggiungi la tua chiave gratuita di SteamGridDB per molte più copertine.",
  "Busque capas e gêneros que faltam e coloque sua chave grátis do SteamGridDB para ter muito mais capas.",
  es419="Busca las portadas y los géneros que falten, y pon tu clave gratuita de SteamGridDB para tener muchas más portadas.",
  ptPT="Procure capas e géneros em falta e ponha a sua chave grátis do SteamGridDB para ter muitas mais capas.")
s("tour_time_t", "Playtime", "Tiempo de juego", "Temps de jeu", "Spielzeit", "Tempo di gioco", "Tempo de jogo")
s("tour_time_b", "Grant “Usage access” so Repisa can time your sessions. In each game's details you can add hours by hand or set the total.",
  "Da el permiso de «Acceso al uso» para que Repisa mida tus partidas. En la ficha de cada juego puedes sumar horas a mano o poner el total.",
  "Autorisez « Accès aux données d'utilisation » pour que Repisa mesure vos parties. Dans la fiche de chaque jeu, ajoutez des heures à la main ou fixez le total.",
  "Erlaube den „Nutzungszugriff“, damit Repisa deine Sitzungen misst. In den Details jedes Spiels kannst du Stunden von Hand hinzufügen oder die Summe setzen.",
  "Concedi l'«Accesso all'utilizzo» perché Repisa misuri le tue partite. Nella scheda di ogni gioco puoi aggiungere ore a mano o impostare il totale.",
  "Dê a permissão de “Acesso ao uso” para o Repisa medir suas partidas. Na ficha de cada jogo dá para somar horas à mão ou pôr o total.",
  ptPT="Dê a permissão de “Acesso à utilização” para o Repisa medir as suas partidas. Na ficha de cada jogo pode somar horas à mão ou pôr o total.")
s("tour_display_t", "Display", "Pantalla", "Affichage", "Anzeige", "Schermo", "Tela", ptPT="Ecrã")
s("tour_display_b", "The play animation (always, first time each day or never), the order of status shelves, the screensaver and the games you hid, to show them again.",
  "La animación al jugar (siempre, la primera vez del día o nunca), el orden de las repisas por estado, el salvapantallas y los juegos que ocultaste, para volver a mostrarlos.",
  "L'animation au lancement (toujours, la première fois du jour ou jamais), l'ordre des étagères par statut, l'économiseur d'écran et les jeux masqués, pour les réafficher.",
  "Die Startanimation (immer, beim ersten Mal am Tag oder nie), die Reihenfolge der Status-Regale, der Bildschirmschoner und ausgeblendete Spiele, um sie wieder zu zeigen.",
  "L'animazione all'avvio (sempre, la prima volta del giorno o mai), l'ordine degli scaffali per stato, il salvaschermo e i giochi nascosti, per mostrarli di nuovo.",
  "A animação ao jogar (sempre, a primeira vez do dia ou nunca), a ordem das estantes por status, o protetor de tela e os jogos ocultos, para mostrá-los de novo.",
  ptPT="A animação ao jogar (sempre, a primeira vez do dia ou nunca), a ordem das prateleiras por estado, a proteção de ecrã e os jogos ocultos, para os voltar a mostrar.")
s("tour_appicon_t", "App icon", "Icono de la app", "Icône de l'app", "App-Symbol", "Icona dell'app", "Ícone do app", ptPT="Ícone da app")
s("tour_appicon_b", "Pick the Repisa icon you like for the home screen: there are 23.",
  "Elige el icono de Repisa que más te guste para el escritorio: hay 23.",
  "Choisissez l'icône de Repisa que vous préférez pour l'écran d'accueil : il y en a 23.",
  "Wähle das Repisa-Symbol für den Startbildschirm, das dir am besten gefällt: Es gibt 23.",
  "Scegli l'icona di Repisa che preferisci per la schermata Home: ce ne sono 23.",
  "Escolha o ícone do Repisa que mais gosta para a tela inicial: são 23.",
  es419="Elige el icono de Repisa que más te guste para la pantalla de inicio: hay 23.",
  ptPT="Escolha o ícone do Repisa de que mais gosta para o ecrã inicial: são 23.")
s("tour_themes_t", "Themes", "Temas", "Thèmes", "Themen", "Temi", "Temas")
s("tour_themes_b", "Change the cabinet: wood, metal, glass, retro shop… or make your own theme.",
  "Cambia la vitrina: madera, metal, cristal, tienda retro… o crea tu propio tema.", "Changez la vitrine : bois, métal, verre, boutique rétro… ou créez votre thème.",
  "Ändere die Vitrine: Holz, Metall, Glas, Retro-Laden … oder erstelle dein eigenes Thema.", "Cambia la vetrina: legno, metallo, vetro, negozio retrò… o crea il tuo tema.",
  "Mude a vitrine: madeira, metal, vidro, loja retrô… ou crie seu próprio tema.", ptPT="Mude a vitrine: madeira, metal, vidro, loja retro… ou crie o seu tema.")
s("tour_colls_t", "Collections", "Colecciones", "Collections", "Sammlungen", "Collezioni", "Coleções")
s("tour_colls_b", "Create your own shelves (“To try”, “With friends”…), rename them, add games or delete them.",
  "Crea tus propias repisas («Probar», «Con amigos»…), renómbralas, añade juegos o bórralas.", "Créez vos étagères (« À essayer », « Entre amis »…), renommez-les, ajoutez des jeux ou supprimez-les.",
  "Erstelle eigene Regale („Ausprobieren“, „Mit Freunden“ …), benenne sie um, füge Spiele hinzu oder lösche sie.",
  "Crea i tuoi scaffali («Da provare», «Con amici»…), rinominali, aggiungi giochi o eliminali.",
  "Crie suas próprias estantes (“Testar”, “Com amigos”…), renomeie, adicione jogos ou apague.", ptPT="Crie as suas prateleiras (“Experimentar”, “Com amigos”…), mude o nome, junte jogos ou apague-as.")
s("tour_backup_t", "Backup", "Copia de seguridad", "Sauvegarde", "Sicherung", "Backup", "Backup", ptPT="Cópia de segurança")
s("tour_backup_b", "Important: save your statuses, notes, ratings, collections and sessions to a file, and restore them on another console or after reinstalling.",
  "Importante: guarda tus estados, notas, calificaciones, colecciones y partidas en un archivo, y recupéralos en otra consola o tras reinstalar.",
  "Important : enregistrez statuts, notes, évaluations, collections et parties dans un fichier, et restaurez-les sur une autre console ou après réinstallation.",
  "Wichtig: Speichere Status, Notizen, Bewertungen, Sammlungen und Sitzungen in einer Datei und stelle sie auf einer anderen Konsole oder nach einer Neuinstallation wieder her.",
  "Importante: salva stati, note, voti, collezioni e partite in un file e ripristinali su un'altra console o dopo una reinstallazione.",
  "Importante: salve status, notas, avaliações, coleções e partidas num arquivo e recupere em outro console ou depois de reinstalar.",
  ptPT="Importante: guarde estados, notas, avaliações, coleções e partidas num ficheiro e recupere-os noutra consola ou depois de reinstalar.")
s("tour_updates_t", "New versions", "Versiones nuevas", "Nouvelles versions", "Neue Versionen", "Nuove versioni", "Versões novas")
s("tour_updates_b", "Check whether there's a new version of Repisa (it also tells you by itself when you open it).",
  "Busca si hay una versión nueva de Repisa (también te avisa sola al abrirla).", "Vérifiez s'il existe une nouvelle version de Repisa (elle vous prévient aussi à l'ouverture).",
  "Prüfe, ob es eine neue Repisa-Version gibt (sie meldet sich auch beim Öffnen).", "Controlla se c'è una nuova versione di Repisa (ti avvisa anche da sola all'apertura).",
  "Veja se há uma versão nova do Repisa (ele também avisa sozinho ao abrir).", ptPT="Veja se há uma versão nova do Repisa (também avisa sozinho ao abrir).")
s("tour_help_t", "Replay the tutorial", "Ver el tutorial", "Revoir le tutoriel", "Tutorial erneut ansehen", "Rivedi il tutorial", "Ver o tutorial")
s("tour_help_b", "This “?” button shows you all of this again whenever you want.", "Este botón «?» te vuelve a enseñar todo esto cuando quieras.",
  "Ce bouton « ? » vous remontre tout cela quand vous voulez.", "Dieser „?“-Knopf zeigt dir das alles jederzeit wieder.",
  "Questo pulsante «?» ti mostra di nuovo tutto quando vuoi.", "Este botão “?” mostra tudo isto de novo quando quiser.")
s("tour_done_t", "All set!", "¡Todo listo!", "C’est prêt !", "Alles bereit!", "Tutto pronto!", "Tudo pronto!")
s("tour_done_b", "Now you know Repisa. Enjoy your collection!", "Ya conoces Repisa. ¡Disfruta de tu colección!", "Vous connaissez Repisa. Profitez de votre collection !",
  "Jetzt kennst du Repisa. Viel Spaß mit deiner Sammlung!", "Ora conosci Repisa. Goditi la tua collezione!", "Agora você conhece o Repisa. Aproveite sua coleção!",
  ptPT="Já conhece o Repisa. Aproveite a sua coleção!")

s("theme_image", "Background photo", "Foto de fondo", "Photo de fond", "Hintergrundfoto", "Foto di sfondo", "Foto de fundo")
s("theme_image_hint", "Any image from your gallery covers the back wall of the cabinet (your shelves and covers stay on top).",
  "Cualquier imagen de tu galería cubre la pared de la vitrina (las baldas y las carátulas quedan encima).",
  "N'importe quelle image de votre galerie couvre le fond de la vitrine (étagères et jaquettes restent devant).",
  "Ein beliebiges Bild aus deiner Galerie bedeckt die Rückwand der Vitrine (Regale und Cover bleiben davor).",
  "Qualsiasi immagine della tua galleria copre il fondo della vetrina (scaffali e copertine restano sopra).",
  "Qualquer imagem da sua galeria cobre o fundo da vitrine (as estantes e as capas ficam por cima).",
  ptPT="Qualquer imagem da sua galeria cobre o fundo da vitrine (as prateleiras e as capas ficam por cima).")
s("theme_image_pick", "Choose image", "Elegir imagen", "Choisir une image", "Bild wählen", "Scegli immagine", "Escolher imagem")
s("theme_image_change", "Change image", "Cambiar imagen", "Changer d'image", "Bild ändern", "Cambia immagine", "Trocar imagem", ptPT="Mudar imagem")
s("theme_image_remove", "Remove image", "Quitar imagen", "Retirer l'image", "Bild entfernen", "Rimuovi immagine", "Remover imagem")
s("theme_image_dim", "Darken: %1$d %%", "Oscurecer: %1$d %%", "Assombrir : %1$d %%", "Abdunkeln: %1$d %%", "Scurisci: %1$d %%", "Escurecer: %1$d %%")
s("theme_image_tint", "Light color filter: %1$d %%", "Filtro del color de la luz: %1$d %%", "Filtre couleur de la lumière : %1$d %%",
  "Lichtfarbfilter: %1$d %%", "Filtro colore della luce: %1$d %%", "Filtro da cor da luz: %1$d %%", enGB="Light colour filter: %1$d %%")
s("theme_color_plaque", "Plaque color", "Color de las placas", "Couleur des plaques", "Farbe der Schilder", "Colore delle targhe",
  "Cor das placas", enGB="Plaque colour")
s("color_hex", "Color code", "Código del color", "Code couleur", "Farbcode", "Codice colore", "Código da cor")
s("color_hex_hint", "6 digits, e.g. FF66E0", "6 cifras, p. ej. FF66E0", "6 chiffres, ex. FF66E0", "6 Stellen, z. B. FF66E0",
  "6 cifre, es. FF66E0", "6 dígitos, ex.: FF66E0")
s("color_brightness", "Brightness", "Brillo", "Luminosité", "Helligkeit", "Luminosità", "Brilho")
s("theme_image_failed", "Couldn't read that image.", "No se pudo leer esa imagen.", "Impossible de lire cette image.", "Das Bild konnte nicht gelesen werden.",
  "Impossibile leggere l'immagine.", "Não foi possível ler essa imagem.")

s("forcestop_title", "Close games completely", "Cerrar los juegos del todo", "Fermer complètement les jeux", "Spiele vollständig beenden",
  "Chiudere del tutto i giochi", "Fechar os jogos por completo")
s("forcestop_hint", "Android doesn't let an app close another one that keeps a “running” notification (like Eden). Turn on Repisa's accessibility service and the ✕ in the game panel will press “Force stop” for you, with any emulator or PC game (it opens the app info for a moment). It only acts when you close a game from Repisa. If Android says it's a restricted setting, first allow it in Repisa's app info (⋮ menu → Allow restricted settings).",
  "Android no deja a una app cerrar otra que mantiene un aviso de «se está ejecutando» (como Eden). Activa el servicio de accesibilidad de Repisa y la ✕ del panel de la partida pulsará «Forzar detención» por ti, con cualquier emulador o juego de PC (abre un instante la información de la app). Solo actúa cuando cierras un juego desde Repisa. Si Android dice que es un ajuste restringido, primero permítelo en la información de la app de Repisa (menú ⋮ → Permitir ajustes restringidos).",
  "Android ne laisse pas une app fermer une autre qui garde une notification « en cours » (comme Eden). Activez le service d'accessibilité de Repisa et le ✕ du panneau de partie appuiera sur « Forcer l'arrêt » pour vous, avec n'importe quel émulateur ou jeu PC (il ouvre un instant les infos de l'app). Il n'agit que lorsque vous fermez un jeu depuis Repisa. Si Android parle de paramètre restreint, autorisez-le d'abord dans les infos de l'app Repisa (menu ⋮ → Autoriser les paramètres restreints).",
  "Android lässt eine App keine andere beenden, die eine „läuft“-Benachrichtigung hat (wie Eden). Aktiviere den Bedienungshilfen-Dienst von Repisa, dann drückt das ✕ im Spielfeld für dich auf „Stopp erzwingen“ – bei jedem Emulator oder PC-Spiel (die App-Info öffnet sich kurz). Er handelt nur, wenn du ein Spiel aus Repisa schließt. Meldet Android eine eingeschränkte Einstellung, erlaube sie zuerst in der App-Info von Repisa (Menü ⋮ → Eingeschränkte Einstellungen zulassen).",
  "Android non permette a un'app di chiudere un'altra che mantiene una notifica «in esecuzione» (come Eden). Attiva il servizio di accessibilità di Repisa e la ✕ del pannello di gioco premerà «Termina» per te, con qualsiasi emulatore o gioco PC (apre un attimo le info dell'app). Agisce solo quando chiudi un gioco da Repisa. Se Android dice che è un'impostazione limitata, consentila prima nelle info dell'app di Repisa (menu ⋮ → Consenti impostazioni limitate).",
  "O Android não deixa um app fechar outro que mantém um aviso de “em execução” (como o Eden). Ative o serviço de acessibilidade do Repisa e o ✕ do painel da partida vai tocar em “Forçar parada” por você, com qualquer emulador ou jogo de PC (abre por um instante as informações do app). Só age quando você fecha um jogo pelo Repisa. Se o Android disser que é uma configuração restrita, primeiro permita nas informações do app Repisa (menu ⋮ → Permitir configurações restritas).",
  ptPT="O Android não deixa uma app fechar outra que mantém um aviso de “em execução” (como o Eden). Ative o serviço de acessibilidade do Repisa e o ✕ do painel da partida vai tocar em “Forçar paragem” por si, com qualquer emulador ou jogo de PC (abre por um instante as informações da app). Só atua quando fecha um jogo pelo Repisa. Se o Android disser que é uma definição restrita, permita-a primeiro nas informações da app Repisa (menu ⋮ → Permitir definições restritas).")
s("forcestop_on", "✓ On: games are force-stopped when you close them.", "✓ Activado: los juegos se fuerzan a detenerse al cerrarlos.",
  "✓ Activé : les jeux sont arrêtés de force à la fermeture.", "✓ Aktiv: Spiele werden beim Schließen zwangsweise beendet.",
  "✓ Attivo: i giochi vengono terminati alla chiusura.", "✓ Ativado: os jogos são forçados a parar ao fechar.")
s("forcestop_off", "Off: some emulators (like Eden) may keep running in the background.", "Desactivado: algunos emuladores (como Eden) pueden seguir en segundo plano.",
  "Désactivé : certains émulateurs (comme Eden) peuvent rester en arrière-plan.", "Aus: manche Emulatoren (wie Eden) laufen evtl. im Hintergrund weiter.",
  "Disattivato: alcuni emulatori (come Eden) possono restare in background.", "Desativado: alguns emuladores (como o Eden) podem continuar em segundo plano.")
s("forcestop_enable", "Turn on in Accessibility", "Activar en Accesibilidad", "Activer dans Accessibilité", "In Bedienungshilfen aktivieren",
  "Attiva in Accessibilità", "Ativar em Acessibilidade")
s("forcestop_manage", "Accessibility settings", "Ajustes de accesibilidad", "Réglages d'accessibilité", "Bedienungshilfen",
  "Impostazioni di accessibilità", "Configurações de acessibilidade", ptPT="Definições de acessibilidade")
s("forcestop_restricted", "Allow restricted settings", "Permitir ajustes restringidos", "Autoriser les paramètres restreints",
  "Eingeschränkte Einstellungen zulassen", "Consenti impostazioni limitate", "Permitir configurações restritas", ptPT="Permitir definições restritas")
s("continue_remove", "Remove from “Continue playing”", "Quitar de «Seguir jugando»", "Retirer de « Continuer »", "Aus „Weiterspielen“ entfernen",
  "Togli da «Continua a giocare»", "Tirar de “Continuar jogando”", ptPT="Tirar de “Continuar a jogar”")
s("select_several", "Select several", "Seleccionar varios", "Sélectionner plusieurs", "Mehrere auswählen", "Seleziona più giochi", "Selecionar vários")
s("forcestop_failed", "Couldn't press “Force stop” this time: the game may still be running in the background.",
  "Esta vez no se pudo pulsar «Forzar detención»: el juego puede seguir en segundo plano.",
  "Impossible d'appuyer sur « Forcer l'arrêt » cette fois : le jeu tourne peut-être encore en arrière-plan.",
  "„Stopp erzwingen“ konnte diesmal nicht gedrückt werden: Das Spiel läuft evtl. noch im Hintergrund.",
  "Questa volta non è stato possibile premere «Termina»: il gioco potrebbe essere ancora in background.",
  "Desta vez não foi possível tocar em “Forçar parada”: o jogo pode continuar em segundo plano.",
  ptPT="Desta vez não foi possível tocar em “Forçar paragem”: o jogo pode continuar em segundo plano.")
s("forcestop_service_label", "Repisa – close games and memories", "Repisa – cerrar juegos y recuerdos", "Repisa – fermer les jeux et souvenirs",
  "Repisa – Spiele beenden und Erinnerungen", "Repisa – chiudi giochi e ricordi", "Repisa – fechar jogos e lembranças")
s("forcestop_service_description", "When you close a game from Repisa: opens its app info for a moment and presses “Force stop” so it closes completely. With “Memories when you play again” on, it also takes a few screenshots of the game while you play; they stay on your console and are deleted once shown. It doesn't do anything else.",
  "Cuando cierras un juego desde Repisa: abre un instante la información de su app y pulsa «Forzar detención» para cerrarlo del todo. Con «Recuerdos al volver a jugar» activado, también hace algunas capturas del juego mientras juegas; se quedan en tu consola y se borran al enseñártelas. No hace nada más.",
  "Quand vous fermez un jeu depuis Repisa : ouvre un instant les infos de son app et appuie sur « Forcer l'arrêt » pour le fermer complètement. Avec « Souvenirs en rejouant » activé, il prend aussi quelques captures du jeu pendant que vous jouez ; elles restent sur votre console et sont effacées une fois montrées. Il ne fait rien d'autre.",
  "Wenn du ein Spiel aus Repisa schließt: öffnet kurz seine App-Info und drückt „Stopp erzwingen“, damit es ganz beendet wird. Mit „Erinnerungen beim Weiterspielen“ macht er beim Spielen auch ein paar Screenshots; sie bleiben auf deiner Konsole und werden nach dem Anzeigen gelöscht. Sonst tut er nichts.",
  "Quando chiudi un gioco da Repisa: apre per un attimo le info della sua app e preme «Arresto forzato» per chiuderlo del tutto. Con «Ricordi quando torni a giocare» attivo, fa anche alcune catture del gioco mentre giochi; restano sulla tua console e vengono cancellate dopo averle mostrate. Non fa nient'altro.",
  "Quando fechas um jogo a partir da Repisa: abre por um instante as informações da app e carrega em «Forçar paragem» para o fechar por completo. Com «Lembranças ao voltar a jogar» ativo, também tira algumas capturas do jogo enquanto jogas; ficam na tua consola e são apagadas depois de mostradas. Não faz mais nada.",
  ptBR="Quando você fecha um jogo pela Repisa: abre por um instante as informações do app e toca em «Forçar parada» para fechá-lo por completo. Com «Lembranças ao voltar a jogar» ativo, também tira algumas capturas do jogo enquanto você joga; elas ficam no seu console e são apagadas depois de mostradas. Não faz mais nada.")
s("companion_float", "Floating", "Flotante", "Flottant", "Schwebend", "Fluttuante", "Flutuante")
s("companion_close_game", "Close game", "Cerrar juego", "Fermer le jeu", "Spiel beenden", "Chiudi gioco", "Fechar jogo")
s("companion_float_permission",
  "To turn this panel into a small floating bubble (so you can use another app on this screen, like a translator, while the session keeps counting), allow Repisa to “Display over other apps”.",
  "Para convertir este panel en una burbuja flotante pequeña (y usar otra app en esta pantalla, como un traductor, mientras la sesión sigue contando), permite a Repisa «Mostrar sobre otras apps».",
  "Pour transformer ce panneau en petite bulle flottante (et utiliser une autre app sur cet écran, comme un traducteur, pendant que la session continue), autorisez Repisa à « Afficher par-dessus d'autres apps ».",
  "Um dieses Feld in eine kleine schwebende Blase zu verwandeln (und auf diesem Bildschirm eine andere App wie einen Übersetzer zu nutzen, während die Sitzung weiterläuft), erlaube Repisa „Über anderen Apps einblenden“.",
  "Per trasformare questo pannello in una piccola bolla fluttuante (e usare un'altra app su questo schermo, come un traduttore, mentre la sessione continua), consenti a Repisa «Mostra sopra altre app».",
  "Para transformar este painel numa bolha flutuante pequena (e usar outro app nesta tela, como um tradutor, enquanto a sessão continua contando), permita ao Repisa “Sobrepor a outros apps”.",
  ptPT="Para transformar este painel numa bolha flutuante pequena (e usar outra app neste ecrã, como um tradutor, enquanto a sessão continua a contar), permita ao Repisa “Sobrepor a outras apps”.")

s("closing_label", "Closing", "Cerrando", "Fermeture", "Wird beendet", "Chiusura", "Fechando", ptPT="A fechar")
s("closing_back", "Returning to your shelf…", "Volviendo a tu repisa…", "Retour à ton étagère…", "Zurück zu deinem Regal…",
  "Ritorno al tuo scaffale…", "Voltando para a sua prateleira…", ptPT="A voltar à tua prateleira…")

s("close_fade", "Fade when closing a game: %1$s s", "Desvanecimiento al cerrar un juego: %1$s s",
  "Fondu à la fermeture d’un jeu : %1$s s", "Ausblenden beim Beenden eines Spiels: %1$s s",
  "Dissolvenza alla chiusura di un gioco: %1$s s", "Esmaecimento ao fechar um jogo: %1$s s",
  ptPT="Desvanecimento ao fechar um jogo: %1$s s")
s("close_fade_hint", "How long both screens take to go from “Closing…” back to Repisa. Left is faster, right is slower (default 0.5 s).",
  "Lo que tardan las dos pantallas en pasar de «Cerrando…» a Repisa. A la izquierda, más rápido; a la derecha, más lento (normal: 0,5 s).",
  "Le temps que mettent les deux écrans pour passer de « Fermeture… » à Repisa. À gauche plus rapide, à droite plus lent (par défaut : 0,5 s).",
  "Wie lange beide Bildschirme von „Wird beendet…“ zu Repisa brauchen. Links schneller, rechts langsamer (Standard: 0,5 s).",
  "Quanto impiegano i due schermi a passare da «Chiusura…» a Repisa. A sinistra più veloce, a destra più lento (predefinito: 0,5 s).",
  "Quanto as duas telas demoram para passar de “Fechando…” para o Repisa. À esquerda mais rápido, à direita mais lento (padrão: 0,5 s).",
  ptPT="Quanto os dois ecrãs demoram a passar de “A fechar…” para o Repisa. À esquerda mais rápido, à direita mais lento (predefinido: 0,5 s).",
  es419="Lo que tardan las dos pantallas en pasar de «Cerrando…» a Repisa. A la izquierda, más rápido; a la derecha, más lento (normal: 0.5 s).",
  enGB="How long both screens take to go from “Closing…” back to Repisa. Left is faster, right is slower (default 0.5 s).")

s("crit_story_narr", "Story & narrative", "Historia y narrativa", "Histoire et narration", "Story & Erzählung",
  "Trama e narrazione", "História e narrativa")
s("crit_design", "Game design", "Diseño del juego", "Game design", "Spieldesign", "Game design", "Design do jogo")
s("crit_content", "Content & progression", "Contenido y progresión", "Contenu et progression", "Umfang & Fortschritt",
  "Contenuti e progressione", "Conteúdo e progressão")
s("crit_art", "Art direction", "Dirección artística", "Direction artistique", "Art Direction", "Direzione artistica",
  "Direção de arte", ptPT="Direção artística")
s("crit_tech", "Technical side", "Apartado técnico", "Aspect technique", "Technik", "Comparto tecnico", "Parte técnica",
  ptPT="Vertente técnica")
s("crit_personal", "Personal experience", "Experiencia personal", "Expérience personnelle", "Persönliches Erlebnis",
  "Esperienza personale", "Experiência pessoal")
s("weights_title", "Weight split", "Reparto del peso", "Répartition du poids", "Gewichtung", "Ripartizione del peso",
  "Divisão do peso")
s("weights_done", "✓ 100% split", "✓ 100 % repartido", "✓ 100 % réparti", "✓ 100 % verteilt", "✓ 100% ripartito",
  "✓ 100% dividido")
s("weights_left", "%1$d%% left to split", "Quedan %1$d %% por repartir", "Reste %1$d %% à répartir", "Noch %1$d %% zu verteilen",
  "Restano %1$d%% da ripartire", "Faltam %1$d%% para dividir", ptPT="Faltam %1$d%% por dividir")
s("weights_over", "%1$d%% too much: lower a bar", "Sobra %1$d %%: baja alguna barrita", "%1$d %% de trop : baisse une barre",
  "%1$d %% zu viel: senke einen Regler", "%1$d%% in più: abbassa una barra", "Sobram %1$d%%: baixe alguma barra")
s("weights_equal", "⚖ Split equally", "⚖ Repartir por igual", "⚖ Répartir également", "⚖ Gleich verteilen",
  "⚖ Ripartisci in parti uguali", "⚖ Dividir igualmente")
s("weights_hint", "Move each bar to give it more or less weight. The total can't go over 100%: if it's all split, lower another one before raising this one.",
  "Mueve cada barrita para darle más o menos peso. La suma nunca pasa del 100 %: si ya está todo repartido, baja otra antes de subir esta.",
  "Déplace chaque barre pour lui donner plus ou moins de poids. Le total ne dépasse jamais 100 % : si tout est réparti, baisse-en une autre d’abord.",
  "Verschiebe jeden Regler für mehr oder weniger Gewicht. Die Summe geht nie über 100 %: Ist alles verteilt, senke zuerst einen anderen.",
  "Sposta ogni barra per darle più o meno peso. Il totale non supera mai il 100%: se è tutto ripartito, abbassane prima un’altra.",
  "Mova cada barra para dar mais ou menos peso. A soma nunca passa de 100%: se já estiver tudo dividido, baixe outra antes de subir esta.")

s("ach_unlocked_toast", "Achievement unlocked!", "¡Logro conseguido!", "Succès débloqué !", "Erfolg freigeschaltet!",
  "Obiettivo sbloccato!", "Conquista desbloqueada!")
s("setting_ach_alerts", "Show new achievements after playing", "Avisar de los logros nuevos al volver de jugar",
  "Afficher les nouveaux succès après avoir joué", "Neue Erfolge nach dem Spielen anzeigen",
  "Mostra i nuovi obiettivi dopo aver giocato", "Avisar das conquistas novas ao voltar de jogar")
s("setting_ach_alerts_hint", "When you close a game, Repisa checks its achievements (Steam and RetroAchievements) and shows the ones you got in that session. Nothing runs while you play.",
  "Al cerrar un juego, Repisa mira sus logros (Steam y RetroAchievements) y te enseña los que conseguiste en esa partida. Mientras juegas no hace nada.",
  "Quand tu fermes un jeu, Repisa vérifie ses succès (Steam et RetroAchievements) et t’affiche ceux obtenus pendant la session. Rien ne tourne pendant que tu joues.",
  "Wenn du ein Spiel beendest, prüft Repisa seine Erfolge (Steam und RetroAchievements) und zeigt die in dieser Sitzung erhaltenen. Während du spielst, läuft nichts.",
  "Quando chiudi un gioco, Repisa controlla i suoi obiettivi (Steam e RetroAchievements) e ti mostra quelli ottenuti nella sessione. Mentre giochi non fa nulla.",
  "Ao fechar um jogo, o Repisa verifica as conquistas (Steam e RetroAchievements) e mostra as que você ganhou na sessão. Enquanto você joga, nada é feito.",
  ptPT="Ao fechar um jogo, o Repisa verifica as conquistas (Steam e RetroAchievements) e mostra as que obtiveste na sessão. Enquanto jogas, nada é feito.")
# ------------------------------------------------------------------ Géneros (clave interna en español → texto)
GENRES = [
    ("Acción", "Action", "Acción", "Action", "Action", "Azione", "Ação"),
    ("Aventura", "Adventure", "Aventura", "Aventure", "Adventure", "Avventura", "Aventura"),
    ("Novela visual", "Visual novel", "Novela visual", "Visual novel", "Visual Novel", "Visual novel", "Visual novel"),
    ("Rol (RPG)", "RPG", "Rol (RPG)", "RPG", "Rollenspiel", "GDR", "RPG"),
    ("Estrategia", "Strategy", "Estrategia", "Stratégie", "Strategie", "Strategia", "Estratégia"),
    ("Simulación", "Simulation", "Simulación", "Simulation", "Simulation", "Simulazione", "Simulação"),
    ("Deportes", "Sports", "Deportes", "Sport", "Sport", "Sport", "Esportes"),
    ("Carreras", "Racing", "Carreras", "Course", "Rennspiel", "Corse", "Corrida"),
    ("Plataformas", "Platformer", "Plataformas", "Plateformes", "Jump ’n’ Run", "Piattaforme", "Plataforma"),
    ("Disparos", "Shooter", "Disparos", "Tir", "Shooter", "Sparatutto", "Tiro"),
    ("Lucha", "Fighting", "Lucha", "Combat", "Kampfspiel", "Picchiaduro", "Luta"),
    ("Beat 'em up", "Beat 'em up", "Beat 'em up", "Beat 'em up", "Beat 'em up", "Picchiaduro a scorrimento", "Beat 'em up"),
    ("Puzle", "Puzzle", "Puzle", "Réflexion", "Puzzle", "Rompicapo", "Quebra-cabeça"),
    ("Música / Ritmo", "Music / Rhythm", "Música / Ritmo", "Musique / Rythme", "Musik / Rhythmus", "Musica / Ritmo", "Música / Ritmo"),
    ("Arcade", "Arcade", "Arcade", "Arcade", "Arcade", "Arcade", "Arcade"),
    ("Indie", "Indie", "Indie", "Indé", "Indie", "Indie", "Indie"),
    ("Casual", "Casual", "Casual", "Casual", "Casual", "Casual", "Casual"),
    ("Mesa y cartas", "Board & cards", "Mesa y cartas", "Société et cartes", "Brett- & Kartenspiel", "Tavolo e carte", "Tabuleiro e cartas"),
    ("MMO", "MMO", "MMO", "MMO", "MMO", "MMO", "MMO"),
    ("Free to play", "Free to play", "Free to play", "Free-to-play", "Free-to-play", "Free to play", "Free to play"),
    ("Terror", "Horror", "Terror", "Horreur", "Horror", "Horror", "Terror"),
    ("Supervivencia", "Survival", "Supervivencia", "Survie", "Survival", "Sopravvivenza", "Sobrevivência"),
    ("Mundo abierto", "Open world", "Mundo abierto", "Monde ouvert", "Open World", "Mondo aperto", "Mundo aberto"),
    ("Metroidvania", "Metroidvania", "Metroidvania", "Metroidvania", "Metroidvania", "Metroidvania", "Metroidvania"),
    ("Roguelike", "Roguelike", "Roguelike", "Roguelike", "Roguelike", "Roguelike", "Roguelike"),
    ("MOBA", "MOBA", "MOBA", "MOBA", "MOBA", "MOBA", "MOBA"),
    ("Acceso anticipado", "Early access", "Acceso anticipado", "Accès anticipé", "Early Access", "Accesso anticipato", "Acesso antecipado"),
    ("Educativo", "Educational", "Educativo", "Éducatif", "Lernspiel", "Educativo", "Educativo"),
    # 0.15.2: géneros a partir de las etiquetas de Steam y Wikidata (se añaden al final: el índice es el id del texto).
    ("FPS", "FPS", "FPS", "FPS", "Ego-Shooter", "FPS", "FPS"),
    ("Gacha", "Gacha", "Gacha", "Gacha", "Gacha", "Gacha", "Gacha"),
    ("Soulslike", "Soulslike", "Soulslike", "Soulslike", "Soulslike", "Soulslike", "Soulslike"),
    ("Hack and slash", "Hack and slash", "Hack and slash", "Hack'n'slash", "Hack and Slay", "Hack and slash", "Hack and slash"),
    ("Sigilo", "Stealth", "Sigilo", "Infiltration", "Stealth", "Stealth", "Furtividade"),
    ("Fantasía", "Fantasy", "Fantasía", "Fantasy", "Fantasy", "Fantasy", "Fantasia"),
    ("Ciencia ficción", "Sci-fi", "Ciencia ficción", "Science-fiction", "Science-Fiction", "Fantascienza", "Ficção científica"),
    ("Battle royale", "Battle royale", "Battle royale", "Battle royale", "Battle Royale", "Battle royale", "Battle royale"),
    ("Party", "Party", "Party", "Party game", "Partyspiel", "Party game", "Party"),
]
for i, (_, en, es, fr, de, it, pt) in enumerate(GENRES):
    s(f"genre_{i}", en, es, fr, de, it, pt)

PLURALS = {"games_count": ("games_count_one", "games_count_other"),
           "diag_req": ("diag_req_one", "diag_req_other"), "diag_fail": ("diag_fail_one", "diag_fail_other")}


def esc(t: str) -> str:
    t = t.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
    t = t.replace("\\", "\\\\").replace("'", "\\'").replace('"', '\\"')
    t = t.replace("\n", "\\n")
    if t.startswith("@") or t.startswith("?"):
        t = "\\" + t
    # Android quita los espacios del principio y del final de los textos: se escriben como \u0020 para conservarlos
    # (« (aprox.)» y « Para el resto…» van pegados detrás de otro texto).
    lead = len(t) - len(t.lstrip(" ")); trail = len(t) - len(t.rstrip(" "))
    if lead or trail:
        t = "\\u0020" * lead + t.strip(" ") + "\\u0020" * trail
    return t


def text(entry, lang):
    return entry.get(lang) or entry[FALLBACK.get(lang, "en")]


def main():
    root = os.path.join(os.path.dirname(__file__), "..", "..", "app", "src", "main", "res")
    for lang, folder in LOCALES.items():
        lines = ['<?xml version="1.0" encoding="utf-8"?>',
                 "<!-- Generado por tools/i18n/strings.py: no editar a mano. -->",
                 '<resources xmlns:tools="http://schemas.android.com/tools" tools:ignore="MissingTranslation,UnusedResources">']
        if lang == "en":
            lines.append('    <string name="app_name" translatable="false">Repisa</string>')
        plural_parts = {p for pair in PLURALS.values() for p in pair}
        for key, entry in S.items():
            if key in plural_parts:
                continue
            t = text(entry, lang)
            fmt = ' formatted="false"' if "%" in t and not re.search(r"%\d+\$", t) else ""
            lines.append(f'    <string name="{key}"{fmt}>{esc(t)}</string>')
        for name, (one, other) in PLURALS.items():
            lines.append(f'    <plurals name="{name}">')
            lines.append(f'        <item quantity="one">{esc(text(S[one], lang))}</item>')
            lines.append(f'        <item quantity="other">{esc(text(S[other], lang))}</item>')
            lines.append("    </plurals>")
        lines.append("    <string-array name=\"genre_keys\" translatable=\"false\">" if lang == "en" else "")
        if lang == "en":
            lines += [f"        <item>{esc(g[0])}</item>" for g in GENRES]
            lines.append("    </string-array>")
        lines.append("</resources>")
        out = os.path.join(root, folder)
        os.makedirs(out, exist_ok=True)
        with open(os.path.join(out, "strings.xml"), "w", encoding="utf-8") as f:
            f.write("\n".join(l for l in lines if l != "") + "\n")
    print(f"{len(S)} textos × {len(LOCALES)} idiomas")


if __name__ == "__main__":
    main()
