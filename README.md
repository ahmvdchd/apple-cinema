# Fire TV Apple Cinema

Launcher Android TV / Fire OS, style tvOS. Aucune dépendance externe, aucun accès réseau, aucun root.

## 1. Obtenir l'APK (sans rien installer)
1. Créez un dépôt GitHub (privé OK) et envoyez-y tout ce dossier (y compris `.github/`).
2. Onglet **Actions** → workflow **Build APK** → attendez ~3 min.
3. Téléchargez l'artefact **AppleCinema-apk** (zip contenant `app-release.apk`).

Alternative : Android Studio → *Open* ce dossier → *Build > Build APK(s)*.

## 2. Installer sur la Fire TV
Sur la Fire TV : Paramètres > Ma Fire TV > Options pour les développeurs
(si absent : À propos > cliquer 7 fois sur le nom de l'appareil) → activer
**Débogage ADB** et **Applications de sources inconnues**.

Méthode A – Downloader (sans PC) : installez l'app « Downloader », saisissez l'URL directe de l'APK (ex. lien d'un stockage cloud), installez.
Méthode B – ADB depuis un PC :
```
adb connect IP_DE_LA_FIRE_TV:5555
adb install app-release.apk
```
Lancement : Paramètres > Applications > Gérer les applications installées > Apple Cinema > Lancer.

## 3. L'utiliser
- Flèches : naviguer. OK : ouvrir une appli / mettre une affiche en vedette.
- Appui long sur OK, ou touche ≡ : ajouter/retirer des favoris (★).
- Retour est désactivé dans le launcher (c'est un écran d'accueil).

## 4. Écran d'accueil par défaut
Fire OS ne propose pas de réglage officiel pour changer de launcher, et le bouton Home
ouvre l'interface Amazon. Option sans root, à tester selon votre version de Fire OS :
installer **Button Mapper** (Play Store n'existe pas sur Fire TV : via Downloader / Amazon Appstore)
et attribuer « Apple Cinema » à la touche Home. Rien de système n'est modifié.

## 5. Retour à l'interface Amazon
- L'interface Amazon n'est jamais remplacée : sans remappage, Home y ramène toujours.
- Si Home est remappé : désactivez/supprimez le mappage dans Button Mapper.
- Désinstaller : Paramètres > Applications > Gérer > Apple Cinema > Désinstaller,
  ou `adb uninstall com.firetv.applecinema` depuis un PC (filet de sécurité).

## Personnaliser
- Titres, descriptions, couleurs : `Catalog.kt`.
- Affiches : `app/src/main/res/drawable-nodpi/poster_<id>.jpg` (≈ 600×900) ; bandeau : `backdrop_<id>.jpg` (1920×1080).
- « Regarder » ouvre la 1re appli de streaming détectée (Netflix, YouTube, Prime Video, Disney+).

## Depuis un téléphone uniquement (sans PC)
1. Compte GitHub + dépôt **public** vide (ex. `apple-cinema`).
2. Token : github.com/settings/tokens → *Generate new token (classic)* → cocher `repo` et `workflow`.
3. Termux (version F-Droid) :
```
pkg update && pkg install -y git unzip
termux-setup-storage
cd ~ && unzip ~/storage/downloads/FireTvAppleCinema.zip && cd FireTvAppleCinema
git config --global user.name "moi" && git config --global user.email "moi@example.com"
git init -b main && git add -A && git commit -m "init"
git remote add origin https://github.com/TON_PSEUDO/apple-cinema.git
git push -u origin main
```
(mot de passe demandé = le token)
4. Onglet Actions : le build publie l'APK ici (lien direct) :
   `https://github.com/TON_PSEUDO/apple-cinema/releases/latest/download/app-release.apk`
5. Fire TV : installer « Downloader » (Amazon Appstore), autoriser l'installation d'apps inconnues pour Downloader, saisir le lien ci-dessus avec la télécommande (ou l'app Amazon Fire TV sur le téléphone, qui fait clavier), puis Installer. Aucun ADB nécessaire.
