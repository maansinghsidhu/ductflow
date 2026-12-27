# Politique de Confidentialité — DuctFlow (`com.northfield.ductflow`)

**Date d'entrée en vigueur :** 1er janvier 2026  
**Développeur :** Northfield Software LTD (Maani Singh), 89 Queens Head Road, Birmingham, R-U  
**Contact Support :** `maanindersinghsidhu@gmail.com` · `+447821354276`  
**URL de la Politique en Ligne :** [https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#ductflow](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#ductflow)

---

## 1. Architecture Hors Ligne et Stockage Local

DuctFlow fonctionne **100 % hors ligne** par défaut. Tous les plans de résidence, blocs thermiques de pièces, calculs de charge HVAC, calendriers de conduits Manual D, préférences et rapports générés (CSV, JSON et PDF de permis) sont stockés localement sur votre appareil à l'aide d'Android Room (SQLite) et de Jetpack DataStore. Nous ne collectons aucune analyse, télémétrie comportementale ou identifiant publicitaire.

## 2. Synchronisation Cloud et Authentification Optionnelles

Si vous choisissez d'activer la **Connexion Google Optionnelle** dans **Paramètres et Synchro** :
- L'authentification utilise Android Credential Manager et Firebase Identity Platform (locataire `ductflow-xfkfg`) strictement pour associer vos travaux de résidence sauvegardés à votre compte.
- Les documents de projets résidentiels synchronisés sont stockés dans une base de données Cloud Firestore isolée (`ductflow`) accessible uniquement par l'UID de votre utilisateur authentifié.
- Les outils d'ingénierie principaux Manual J et Manual D restent 100 % utilisables sans se connecter.

## 3. Scanner IA de Plans et Calendrier de Fenêtres

Lorsque vous sélectionnez explicitement une image via le **Sélecteur Photo Android** (sans permission) dans le **Scanner de Plans IA** (fonctionnalité Pro) :
- La photo du plan ou du calendrier de fenêtres sélectionnée est transmise de manière sécurisée via HTTPS à **Firebase AI Logic (`gemini-2.5-flash`)** uniquement pour extraire les dimensions structurées des pièces, les surfaces vitrées, les valeurs R et les recommandations de débit d'air.
- Les images ne sont jamais consultées en arrière-plan et aucune autorisation de stockage large (`READ_MEDIA_IMAGES`) n'est demandée.

## 4. Abonnements et Facturation Google Play

Les abonnements Pro (`ductflow_pro_monthly`, `ductflow_pro_yearly` et `ductflow_pro_lifetime`) sont traités en toute sécurité par **Google Play Billing**. DuctFlow ne voit, ne collecte ni ne stocke jamais vos coordonnées bancaires ou de carte de paiement.

## 5. Exportation de Données, Suppression et Contact

Vous pouvez exporter vos données à tout moment aux formats ouverts CSV, JSON ou PDF, ou supprimer des projets/pièces directement dans l'application. Pour demander la suppression de données de projets synchronisées dans le cloud ou poser des questions sur la confidentialité, contactez `maanindersinghsidhu@gmail.com`.
