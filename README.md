# ANIMALIA - jeu éducatif Android (Java + Kotlin)

## Ouvrir et lancer
1. Android Studio > File > Open > choisir le dossier "Animalia".
2. Attendre la fin du "Gradle sync" (Internet nécessaire la 1re fois).
3. Brancher un téléphone Android (débogage USB) puis Run, ou installer l'APK (étape suivante).

## Créer l'APK
Build > Build Bundle(s) / APK(s) > Build APK(s). Le fichier se trouve dans app/build/outputs/apk/debug/app-debug.apk

## Structure
- MainActivity.java : navigation entre les 20 écrans, quiz, collection, paramètres
- Animal.java, AnimalData.java, Question.java : données et questions
- Prefs.kt (Kotlin) : sauvegarde de la progression et des paramètres
- res/layout : screen_01 ... screen_20 (un fichier XML par écran)
- res/drawable : logo_animalia.png (logo officiel, non modifié), 20 animaux animal_xxx.xml (vector), icônes et fonds

## Musique (optionnel)
Ajoute un fichier res/raw/music.mp3 (crée le dossier raw) : il sera joué en boucle si "Musique" est activée.
