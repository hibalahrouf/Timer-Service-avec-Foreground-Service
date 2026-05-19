# Application Android — Timer Service avec Foreground Service

## Présentation

Ce projet consiste à développer une application Android en Java utilisant un **Foreground Service** ainsi qu’un **Bound Service** afin de créer un chronomètre fonctionnant en arrière-plan.

Le service affiche une notification persistante contenant le temps écoulé en temps réel, même lorsque l’application est fermée.

---

# Objectifs du projet

- Comprendre le cycle de vie des Services Android
- Utiliser un Foreground Service compatible avec Android moderne
- Implémenter un Bound Service pour communiquer avec l’Activity
- Afficher une notification persistante dynamique
- Contrôler le service depuis l’interface graphique

---

# Technologies utilisées

- Java
- Android Studio
- Android SDK
- Foreground Service
- NotificationManager
- ScheduledExecutorService
- Handler

---

# Structure du projet

```text
com.example.timerserviceapp
│
├── MainActivity.java
├── TimerForegroundService.java
└── activity_main.xml
```

---

# Fonctionnement général

L’application permet :
- de démarrer un chronomètre
- d’exécuter le timer en arrière-plan
- d’afficher le temps dans l’application et dans la notification
- d’arrêter le service proprement

Le Foreground Service continue à fonctionner même après fermeture de l’application.

---

# Composants principaux

## 1. TimerForegroundService

Cette classe gère :
- le chronomètre
- la notification persistante
- l’exécution continue du service

Fonctionnalités principales :
- `startForeground()`
- `NotificationChannel`
- mise à jour automatique de la notification
- exécution périodique avec `ScheduledExecutorService`

---

## 2. MainActivity

L’interface utilisateur permet :
- de démarrer le service
- d’arrêter le service
- d’afficher le temps en temps réel

La communication avec le service est réalisée via :
- `Binder`
- `ServiceConnection`

---

# Interface graphique

L’interface contient :
- un affichage du temps
- un bouton START TIMER
- un bouton STOP TIMER

---

# Permissions utilisées

Dans le fichier `AndroidManifest.xml` :

```xml
<uses-permission android:name="android.permission.POST_NOTIFICATIONS"/>
<uses-permission android:name="android.permission.FOREGROUND_SERVICE"/>
<uses-permission android:name="android.permission.FOREGROUND_SERVICE_DATA_SYNC"/>
```

---

# Déclaration du service

```xml
<service
    android:name=".TimerForegroundService"
    android:foregroundServiceType="dataSync"
    android:exported="false" />
```

---

# Tests réalisés

## Test 1 — Démarrage du service

- lancement du chronomètre
- apparition de la notification
- mise à jour du temps

## Test 2 — Exécution en arrière-plan

- fermeture de l’application
- vérification que le service continue à fonctionner

## Test 3 — Arrêt du service

- arrêt du chronomètre
- suppression automatique de la notification



---

# Démonstration vidéo

https://github.com/user-attachments/assets/486f89ba-9cb2-45eb-8a73-ef9c5b3c1f06

---

# Résultats obtenus

- Foreground Service fonctionnel
- Notification persistante dynamique
- Communication Activity ↔ Service opérationnelle
- Mise à jour du timer en temps réel
- Compatibilité Android moderne respectée

---

