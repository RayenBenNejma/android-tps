# TP 4 — Réponses et fiche de transfert

## Questions de compréhension

1. **Pourquoi Kotlin plutôt que Dart pour l'arrière-plan ? Quel est le rôle de Flutter ?**  
   Quand Android arrête le processus de l'application, le moteur Dart s'arrête avec lui. Android peut, en revanche, réveiller ses propres composants planifiés et ses services au premier plan. Le Worker et le service sont donc écrits en Kotlin pour rester exécutables indépendamment de l'interface Flutter. Flutter sert à demander les permissions, régler les seuils et commander ces composants par `MethodChannel`.

2. **Pourquoi changer l'importance d'un canal dans le code ne suffit-il pas ?**  
   Android enregistre le canal à sa création et conserve ses réglages. L'utilisateur en est ensuite propriétaire ; une nouvelle valeur d'importance fournie par l'application ne remplace pas son choix. Pour tester une nouvelle importance, il faut supprimer/réinstaller l'application ou changer le réglage du canal dans les paramètres Android.

3. **Différence entre `getActivity` pour « Voir » et `getBroadcast` pour « Ignorer » ?**  
   `getActivity` prépare un `PendingIntent` qui ouvre ou ramène `MainActivity` au premier plan avec les données de l'alerte. `getBroadcast` réveille un `BroadcastReceiver` sans ouvrir l'interface ; ici, il ferme seulement la notification.

4. **Pourquoi `actionInitiale` et `surAction` ?**  
   Au démarrage à froid, Dart n'est pas encore prêt lorsque Kotlin traite l'intent de notification. Kotlin garde alors les données et Dart les récupère ensuite par `actionInitiale`. Si l'activité existe déjà, Kotlin transmet plutôt l'événement au moteur Dart actif avec `surAction`.

5. **Pourquoi `enqueueUniquePeriodicWork` ? Que se passe-t-il après un redémarrage ou un forçage d'arrêt ?**  
   Le nom unique garantit qu'il n'y a qu'une seule vérification périodique ; la politique `UPDATE` remplace ses paramètres au lieu d'ajouter une tournée à chaque appui. WorkManager conserve le planning et le rétablit après le redémarrage du téléphone. Après **Forcer l'arrêt**, Android suspend le travail de l'application ; il ne reprend qu'après que l'utilisateur a rouvert l'application.

6. **WorkManager ou service au premier plan ?**  
   (a) Pour synchroniser des mesures toutes les heures, WorkManager convient : quelques minutes de retard sont tolérables et Android peut regrouper le travail pour économiser la batterie. (b) Pour une intrusion qui exige une alerte en quelques secondes, un service au premier plan convient mieux, car il surveille en continu. Il coûte davantage en batterie et doit afficher une notification persistante.

7. **À quoi sert `enAlerte` ?**  
   Il mémorise que le seuil a déjà été franchi. Sans lui, le service enverrait une nouvelle notification toutes les dix secondes tant que la mesure reste au-dessus du seuil. Le service réarme l'alerte lorsque la mesure repasse sous le seuil.

8. **Pourquoi la notification permanente d'un service au premier plan ?**  
   Elle informe l'utilisateur qu'une activité continue est en cours et lui permet de la repérer et de l'arrêter. Android exige cette visibilité pour limiter les services invisibles et aider à contrôler la consommation de ressources.

## Exercice 4 — Propositions de choix pour les projets

Ces choix sont des propositions prêtes à valider ou adapter par l'équipe. Pour chaque projet, le mécanisme est sélectionné selon l'urgence et la durée de surveillance requise.

| Projet | Alerte métier | Notre choix (mécanisme) | Action |
|---|---|---|---|
| Gant gestuel | Gant déconnecté ou batterie faible | Service au premier plan pour surveiller la liaison en continu | « Reconnecter » |
| Mangeoire RFID | Baisse d'appétit d'un animal | WorkManager avec vérification périodique et appel au backend | « Voir la fiche » |
| GPS bétail | Sortie de zone | Service au premier plan avec abonnement MQTT et réaction immédiate | « Voir sur la carte » |
| Ruche | Activité anormale ou essaimage | WorkManager toutes les 15 à 30 minutes | « Voir les mesures » |
| Piquet agricole | Irrigation recommandée | WorkManager avec contrainte réseau pour consulter les mesures récentes | « Irriguer » / « Plus tard » |
| Smart Home | Intrusion ou fumée | Service au premier plan avec surveillance continue (MQTT/capteur) | « Appeler » / « Ignorer » |

## Vérifications sur appareil

Le projet doit être lancé sur un téléphone ou un émulateur Android API 33+ pour vérifier la demande de permission et les notifications. Les trois captures demandées par le TP doivent être prises sur l'appareil : notification avec ses boutons, tâche `VerificationWorker` dans le Background Task Inspector, et notification permanente de la surveillance.
