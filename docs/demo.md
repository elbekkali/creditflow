# Démonstration en 3 minutes

**Avant de commencer :** les conteneurs, les deux services et le front sont démarrés.
Une demande à étudier est déjà déposée.

## 0:00 - Le besoin

« Une banque veut traiter vite les dossiers simples et garder un conseiller pour les autres. »

## 0:20 - Le parcours

1. Ouvrir la liste, filtrée sur « À étudier ».
2. Ouvrir un dossier : montrer le taux d'endettement, les seuils et le motif.
3. Cliquer sur « Refuser » sans motif : l'erreur s'affiche.
4. Saisir un motif et refuser : le statut change sans recharger la page.

## 1:20 - La panne

1. Arrêter `scoring-service`.
2. Déposer une demande dans Swagger : elle est acceptée, avec le statut SOUMISE.
3. Redémarrer `scoring-service` : le statut change tout seul.

« Avec un appel REST direct, le client aurait reçu une erreur. »

## 2:20 - Le code

1. Montrer `ReglesOctroi` : les règles du métier, sans Spring.
2. Montrer `ArchitectureTest` : ces limites sont vérifiées à chaque build.

## 2:50 - Les limites

« Il manque l'authentification et le pattern outbox. Ce sont mes prochaines étapes. »
