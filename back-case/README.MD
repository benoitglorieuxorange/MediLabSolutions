## Mode de fonctionnement

L'application lit facultativement le fichier `.env` situé dans son répertoire de
travail (format `CLE=valeur`). Ajoutez-y :

```properties
APP_MODE=MOCKUP
```

Au démarrage, `MOCKUP` crée quatre dossiers de patients fictifs uniquement si
la table des dossiers est vide. Si elle contient déjà des dossiers, aucun
dossier n'est ajouté ni modifié.
Utilisez `APP_MODE=PROD` pour désactiver ce peuplement. Si la variable est
absente, le mode `PROD` est utilisé par défaut. Une variable d'environnement
`APP_MODE` définie dans le processus prévaut sur celle du fichier `.env`.
Dans Docker, transmettez-la par exemple avec `--env-file .env` ; le fichier
local n'est pas copié dans l'image.

Pour réinitialiser les données de démonstration, ajoutez dans `.env` :

```properties
SEEDER_RESET=true
```

**Attention :** en mode `MOCKUP`, cette option supprime tous les dossiers et
leurs adresses associées, puis recrée les quatre patients à **chaque démarrage**.
Elle est désactivée par défaut ; remettez `SEEDER_RESET=false` après utilisation
pour conserver les modifications. Elle n'a aucun effet en mode `PROD`.

## Requetes Curl

authentification sur back-user et tocken sur back-case

# Login (le token est dans la réponse), la requete de login sur back-user est la suivante :
```bash
curl -i -X POST localhost:8081/auth/login -H "Content-Type: application/json" -d '{"email":"ben@exemple.com","password":"Motdepasse1!"}'
```
# Utiliser le token (jq doit être installé, sinon copie le token à la main)
```bash
TOKEN=$(curl -s -X POST localhost:8081/auth/login -H "Content-Type: application/json" -d '{"email":"ben@exemple.com","password":"Motdepasse1!"}' | jq -r .token)
````

### Récupérer tous les dossiers

```bash
curl -i -X GET http://localhost:8082/api/cases \
-H "Authorization: Bearer $TOKEN" \
-H "Accept: application/json"
```

### Créer un dossier

```bash
curl -i -X POST http://localhost:8082/api/cases \
-H "Authorization: Bearer $TOKEN" \
-H "Content-Type: application/json" \
-H "Accept: application/json" \
-d '{
"firstName": "Marie",
"lastName": "Dupont",
"dateNaissance": "1980-05-12",
"sexe": "F",
"adresse": {
"numero": 10,
"line1": "rue de la Paix",
"line2": "",
"ville": "Paris",
"codePostal": "75002",
"pays": "France"
},
"phoneNumber": "0600000000"
}'
```# MEDILABO-CASE
