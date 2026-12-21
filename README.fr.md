<div align="center">

<img src="app/src/main/res/drawable-nodpi/brand_logo.png" width="120" alt="A-Legado" />

# A-Legado

**Un lecteur qui apaise la lecture**

Sources de livres · Flux · Lecture audio · Lecture locale · Synchronisation et sauvegarde

[![License](https://img.shields.io/badge/license-GPL--3.0-4a6fa5?style=flat-square)](LICENSE)
[![Platform](https://img.shields.io/badge/platform-Android%205.0%2B-3c8d5a?style=flat-square)](#téléchargement)
[![Version](https://img.shields.io/badge/version-3.4.3-c08a3e?style=flat-square)](https://github.com/looomix/A-Legado)
[![Build](https://img.shields.io/badge/build-GitHub%20Actions-6e6e6e?style=flat-square)](../../actions)

<sub>[简体中文](README.md) | [English](README.en.md) | [繁體中文](README.zh-TW.md) | **Français** | [Deutsch](README.de.md) | [Español](README.es.md) | [Português](README.pt.md) | [日本語](README.ja.md) | [한국어](README.ko.md) | [Русский](README.ru.md) | [हिन्दी](README.hi.md)</sub>

</div>

---

## Présentation

A-Legado est un lecteur Android local-first, optimisé à partir de l'architecture du projet open source [gedoor/legado](https://github.com/gedoor/legado). L'application ne fournit ni livres ni contenus audiovisuels : elle apporte uniquement l'analyse des règles, la mise en page, la lecture audio et la gestion des données. Les sources de livres et les flux sont importés par l'utilisateur, le contenu provient de sites tiers configurés par l'utilisateur, et toutes les données restent sur l'appareil.

L'interface suit un système visuel « papier chaud + nuit d'encre + doré », intègre plusieurs polices open source et utilise la police du système par défaut.

## Fonctionnalités

**Sources de livres et flux**

- Sources de livres et de flux personnalisées : groupes, tri, recherche et gestion multi-sélection, import/export avec déduplication automatique
- Débogage des sources pas à pas, copie des réponses brutes et des journaux de débogage, avec le temps de chaque étape
- Règles de sommaire, règles de remplacement/nettoyage et règles de dictionnaire configurables, exportées avec les sauvegardes

**Vérification par lot**

- Dans la gestion des sources, passez en multi-sélection (tout sélectionner inclus) puis appuyez sur « Vérifier la sélection » pour contrôler en lot domaine / recherche / découverte / détails / sommaire / contenu
- Délai d'expiration par source et « ignorer en cas de vérification web » (activé par défaut) ; la vérification bloque l'audio/vidéo web, aucune vidéo ne surgit
- Après une vérification réussie, la source est conservée et les anciennes erreurs dans les commentaires sont nettoyées ; avec l'option « Demander le sort des sources invalides après vérification », un bilan classé par cause d'échec s'affiche à la fin
- La page « Rapport de vérification » filtre par cause, désactive ou supprime en lot, exporte le rapport ; chaque action est annulable
- Le filtre « Invalide » ne porte que sur le groupe de la source : un nom, une URL ou un commentaire contenant ce mot n'est pas signalé à tort

**Lecture et lecture audio**

- Animations de page, polices et tailles, interligne et espacement des paragraphes, fonds et mode nuit ; livres locaux epub / txt / umd et cache hors ligne
- TTS système et TTS HTTP en ligne ; le TTS en ligne gère plusieurs voix (variable `speakVoice`, correspondance voix-par-personnage) et un nombre de paragraphes pré-cachés pour le chapitre suivant
- Les touches multimédias du casque / Bluetooth contrôlent lecture-pause, paragraphe précédent / suivant et chapitre précédent / suivant

**Statistiques, notes et thèmes**

- La page d'historique affiche la lecture du jour, la progression de l'objectif quotidien, un graphique sur 7 jours, les jours actifs et la série en cours, et le top 5 des livres par durée
- Notes de lecture : extraits et annotations, consultation par livre, partage, modification/suppression, export en Markdown
- 10 thèmes prédéfinis, couleurs et images de fond personnalisables ; les packs de thèmes s'exportent / s'importent

**Typographie et polices**

- La police de l'interface suit le système par défaut (changer la police de la ROM modifie toute l'interface) ; possibilité de passer à l'Inter intégrée avec graisses normale / semi-grasse
- Titres et chiffres en Newsreader / JetBrains Mono ; la police chinoise intégrée est LXGW WenKai, décompressée automatiquement au premier lancement

**Langues**

- Changement de langue à tout moment, effet immédiat : suivre le système + anglais, chinois simplifié, chinois traditionnel, français, allemand, espagnol, portugais, japonais, coréen, russe et hindi — 11 langues au total
- En mode « suivre le système », les variantes régionales sont reconnues automatiquement (chinois simplifié / traditionnel, portugais du Brésil / d'Europe) ; les langues non prises en charge reviennent à l'anglais

**Données et sécurité**

- Aucun serveur, aucune télémétrie, aucune publicité ni SDK d'analyse
- Sauvegarde WebDAV et locale ; aperçu du nombre d'enregistrements avant restauration ; écritures en base dans une transaction unique avec annulation
- Sur tablette (sw600dp), bibliothèque et panneau de réglages en deux colonnes ; la bibliothèque propose une grille compacte

## Téléchargement

| Paquet | Architecture | Appareils |
| --- | --- | --- |
| `A-Legado_app_3.4.3_universal.apk` | toutes | À choisir en cas de doute — le plus volumineux |
| `A-Legado_app_3.4.3_arm64-v8a.apk` | arm64-v8a | Téléphones récents courants |
| `A-Legado_app_3.4.3_armeabi-v7a.apk` | armeabi-v7a | Appareils 32 bits anciens |
| `A-Legado_app_3.4.3_x86_64.apk` | x86_64 | Émulateurs, quelques tablettes |
| `A-Legado_app_3.4.3_x86.apk` | x86 | Anciens émulateurs |

Les paquets sont publiés dans les Assets de la page de version du dépôt GitHub et nécessitent Android 5.0 ou plus. Chaque version fournit aussi `SHA256SUMS.txt` et la table de correspondance d'obfuscation `mapping-appRelease.zip` ; les notes de version indiquent l'empreinte SHA-256 du certificat de signature pour vérifier la source du téléchargement.

Au premier lancement, la liste des sources de livres est vide : ajoutez des sources que vous avez le droit d'utiliser via « Moi → Sources de livres → Importer ».

## Journal des modifications

| Version | Résumé |
| --- | --- |
| **Non publiée** | Changement de langue dans l'application : suivre le système + anglais, chinois simplifié, chinois traditionnel, français, allemand, espagnol, portugais, japonais, coréen, russe, hindi (11 langues), traductions complétées ; nouvelles entrées page de versions officielle et e-mail de contact dans « À propos » |
| **3.4.3** | Avertissement complet bilingue chinois–anglais ; suppression des entrées intégrées d'abonnement et de partage tiers ; README réorganisé |
| **3.4.2** | Correction des faux positifs du filtre « Invalide » (correspondance par groupe uniquement) ; nettoyage des anciennes notes d'erreur après vérification réussie ; icône de lancement revenue au design classique « lecture » |
| **3.4.1** | Bilan de santé des sources transformé en page dédiée : filtre par cause, désactivation / suppression en lot, export et annulation |
| **3.4** | Police de l'interface suivant le système et bascule vers l'Inter intégrée ; vérification ignorant la validation web et bloquant l'audio/vidéo web ; statistiques de lecture et objectifs quotidiens ; notes de lecture ; import/export de packs de thèmes ; lecture audio multi-voix et touches multimédias ; sauvegarde en transaction unique et aperçu avant restauration |
| **3.3** | Refonte de l'interface « papier chaud + nuit d'encre + doré » ; polices open source intégrées ; vérification des sources par lot ; publications automatiques par CI |

## Compilation

Prérequis : JDK 17, Android SDK Platform 36, Gradle 8.14.4 (le wrapper est inclus).

```bash
# 1. Indiquer le chemin du SDK
echo "sdk.dir=/path/to/Android/Sdk" > local.properties

# 2. Configurer la signature (facultatif ; sans cela, paquets non signés)
#    keystore.properties :
#      storeFile=../keystore/a-legado.jks
#      storePassword=******
#      keyAlias=alegado
#      keyPassword=******

# 3. Compiler (produit 5 paquets : par ABI et universel)
./gradlew :app:assembleAppRelease
```

Si le téléchargement des dépendances est lent en Chine continentale, définissez la variable `GRADLE_CN_MIRROR=1` avant de compiler pour privilégier les miroirs locaux (la CI utilise toujours les sources officielles). Compilation locale en une commande avec sommes de contrôle : `powershell -File scripts\build-release.ps1`.

La source unique des versions est `version.properties` (`versionName` / `versionCode`), lu par Gradle et la CI.

## Intégration continue

| Workflow | Déclencheur | Contenu |
| --- | --- | --- |
| `CI` | push, pull request | Compilation de la variante release → tests unitaires → analyse des traces de marque ; vérifications statiques à titre indicatif |
| `Release` | push de tags `v*` | Restauration de la signature → compilation de 5 paquets → collecte des sommes de contrôle → création d'une Release et envoi des fichiers |

`Release` requiert les secrets du dépôt : `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`.

## Structure du projet

```text
app/                Module principal (Kotlin, paquet com.alegado.reader)
modules/book/       Analyse de livres numériques (epub / umd)
modules/rhino/      Enveloppe du moteur JS Rhino
modules/web/        Bibliothèque web (facultatif)
scripts/            Scripts de publication
```

Les licences et sources des polices intégrées figurent dans `app/src/main/assets/字体说明.md` ; toutes sont sous SIL Open Font License 1.1.

## Conformité et avertissement

- Ce projet est un **outil de lecture local** : il ne fournit, ne stocke et ne distribue aucun livre ni contenu audiovisuel, et n'a aucun serveur de contenu ; l'auteur ne peut ni contrôler ni vérifier le contenu des sites tiers.
- Toutes les sources et règles de flux sont importées ou écrites par l'utilisateur, qui doit s'assurer de leur légalité et de celle de ses actes, et en assume les conséquences.
- Merci de soutenir les éditions légales. Il est interdit d'utiliser ce logiciel pour obtenir ou diffuser des contenus contrefaits, contourner des mesures techniques de protection, ou collecter ou attaquer des sites tiers.
- Les ayants droit estimant que du code, de la documentation ou des ressources de ce dépôt portent atteinte à leurs droits peuvent soumettre via une Issue une preuve de propriété et une localisation ; l'auteur agira conformément à la loi.

Les conditions complètes (indemnisation de l'utilisateur, limitation de responsabilité, licence open source et exigences de notification) figurent dans l'**[Avertissement (chinois–anglais)](app/src/main/assets/disclaimer.md)**, également accessible dans l'application via « Moi → À propos → Avertissement ». Cet avertissement ne constitue pas un avis juridique.

## Remerciements

Ce projet est optimisé à partir du projet open source [gedoor/legado](https://github.com/gedoor/legado). Merci à l'auteur original et aux contributeurs de la communauté, ainsi qu'aux auteurs de toutes les polices open source intégrées.

## Licence

Ce projet contient du code dérivé d'un projet open source sous GPL-3.0 et est distribué dans son ensemble sous **GPL-3.0**. Les mentions originales de copyright et de licence sont conservées dans `LICENSE` et `app/src/main/assets/LICENSE.md` et ne doivent pas être supprimées ; toute redistribution doit respecter les obligations de la GPL-3.0.