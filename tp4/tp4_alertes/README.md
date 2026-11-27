# TP 4 — Alertes natives avec Flutter

Application Flutter/Android pour le TP « Alertes natives : notifications et arrière-plan depuis Flutter ».

## Fonctionnalités

- Notification Android avec permission, boutons **Voir** et **Ignorer**, et retour d'action vers Flutter.
- Vérification immédiate ou périodique de la batterie avec WorkManager.
- Surveillance continue de la température de la batterie par un service au premier plan, avec seuil réglable et action **Arrêter** dans sa notification.
- Le Switch de surveillance est resynchronisé avec l'état Kotlin lorsque l'application revient au premier plan.

## Lancer

Prérequis : Flutter, Android SDK, Android Studio et un téléphone ou émulateur Android API 33 ou supérieur.

```shell
flutter pub get
flutter run
```

Le projet utilise `minSdk = 26`. Après toute modification du code Kotlin ou du manifeste, arrêtez puis relancez l'application ; un hot reload Flutter ne recharge pas le code natif.

Les réponses aux questions et les propositions de fiche de transfert sont dans [REPONSES.md](REPONSES.md).
