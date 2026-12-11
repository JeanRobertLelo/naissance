# Questions et réponses sur l’authentification

## Comment générer une paire de clés RSA et exporter les clés ?

La commande `genrsa` appartient à OpenSSL. Cette séquence reprend les noms des fichiers présents dans `src/main/resources/certs`. La taille de 2 048 bits est choisie pour l’exemple.

```powershell
openssl genrsa -out keypair.pm 2048
openssl pkcs8 -topk8 -nocrypt -in keypair.pm -out private.pm
openssl pkey -in private.pm -pubout -out public.pem
```

### 1. Générer la clé RSA avec `genrsa`

`openssl genrsa -out keypair.pm 2048` demande à OpenSSL de générer une clé RSA et d’écrire le résultat dans `keypair.pm` grâce à `-out`. Le nombre `2048` correspond à la taille en bits du **module RSA**, qui est le produit de deux grands nombres premiers générés par OpenSSL.

Le fichier contient les paramètres privés et les paramètres publics de la même clé. OpenSSL peut donc en extraire la partie publique. L’extension `.pm` reprend le nom du fichier du projet. C’est le contenu du fichier qui détermine son format.

### 2. Exporter la clé privée avec `pkcs8`

`openssl pkcs8 -topk8 -nocrypt -in keypair.pm -out private.pm` lit la clé source indiquée par `-in` et écrit le résultat dans le fichier indiqué par `-out`.

- `-topk8` demande une sortie **PKCS#8**, une structure standard capable de représenter les clés privées de plusieurs algorithmes. La conversion conserve la même clé RSA.
- `-nocrypt` enregistre la clé privée sans chiffrement par mot de passe. Toute personne qui peut lire ce fichier peut utiliser la clé.

**PEM** est la représentation textuelle du fichier. Elle contient des données encodées en Base64 entre deux lignes de délimitation. Pour cette sortie, la première ligne est `-----BEGIN PRIVATE KEY-----`. Base64 est un encodage réversible.

### 3. Extraire la clé publique avec `pkey`

`openssl pkey -in private.pm -pubout -out public.pem` lit la clé privée, en extrait le module et l’exposant publics, puis écrit uniquement ces paramètres dans `public.pem`. L’option `-pubout` sélectionne la sortie publique. Le fichier PEM commence par `-----BEGIN PUBLIC KEY-----` et peut être partagé avec les services qui doivent vérifier une signature.

Exécute ces commandes dans un dossier de travail vide pour éviter d’écraser des clés existantes. Garde `keypair.pm` et `private.pm` hors de Git. La configuration actuelle dans `ApplicationSecurity.java` utilise BCrypt pour les mots de passe et ne charge pas encore ces clés RSA.

## Comment fonctionnent les clés publique et privée ?

La **clé publique** contient le module RSA et l’exposant public. La **clé privée** contient notamment l’exposant privé et les nombres premiers utilisés pour construire le module. Ces paramètres sont reliés mathématiquement. Retrouver les paramètres privés à partir de la clé publique est considéré comme impraticable pour une clé RSA suffisamment grande et correctement générée.

| Usage | Clé utilisée au départ | Clé utilisée à l’arrivée |
| --- | --- | --- |
| Signature | L’émetteur signe avec sa clé privée. | Le destinataire utilise la clé publique de l’émetteur pour vérifier la signature et l’intégrité du message. |
| Chiffrement RSA | L’émetteur chiffre une petite donnée, par exemple une clé de session, avec la clé publique du destinataire et un schéma comme RSA-OAEP. | Le destinataire déchiffre avec sa clé privée. |

Par exemple, si l’application émet plus tard des JWT signés en RSA, elle pourra signer avec `private.pm` et les services pourront vérifier la signature avec `public.pem`. Les données du JWT signé restent lisibles. Dans la connexion actuelle, BCrypt sert à vérifier le mot de passe à partir de son empreinte stockée.

## Qu’est-ce qu’un certificat ?

Un **certificat numérique**, généralement au format X.509 pour HTTPS, associe une clé publique à une identité. Il contient notamment cette clé, les noms de domaine couverts pour un serveur web, des dates de validité et une signature de l’émetteur. Le fichier `public.pem` exporté ci-dessus contient uniquement la clé publique. Un certificat X.509 au format PEM commence par `-----BEGIN CERTIFICATE-----`.

Lors d’une connexion HTTPS, le navigateur vérifie notamment que le nom de domaine correspond au certificat, que le certificat est valide et que sa chaîne de signatures mène à une autorité de confiance. Pendant la négociation TLS, le serveur prouve qu’il possède la clé privée correspondante. Le navigateur et le serveur utilisent ensuite des clés de session symétriques pour chiffrer les échanges.

## Qu’est-ce que SSH ?

**SSH** signifie *Secure Shell*. Ce protocole permet d’ouvrir un terminal distant, d’exécuter des commandes ou de transférer des fichiers avec SFTP sur une connexion chiffrée.

1. Le client identifie le serveur à l’aide de sa **clé d’hôte**. OpenSSH mémorise généralement les clés d’hôte approuvées dans `known_hosts`.
2. Pour une authentification par clé, le serveur connaît la **clé publique de l’utilisateur**, généralement enregistrée dans `authorized_keys` pour le compte distant. Le client signe des données liées à la session avec sa clé privée et le serveur vérifie cette signature. La clé privée reste côté client.

**OpenSSH** fournit les commandes `ssh` pour se connecter et `ssh-keygen` pour générer des clés destinées à SSH. **OpenSSL** fournit les commandes `openssl genrsa`, `openssl pkcs8` et `openssl pkey` utilisées dans les exemples de ce document. Une clé publique OpenSSH destinée à `authorized_keys` est généralement sur une ligne qui commence, par exemple, par `ssh-rsa` ou `ssh-ed25519`.

## Pourquoi l’appel à `/api/sign-in` peut-il renvoyer une erreur 400 ?

Utilise `POST http://localhost:8080/api/sign-in` avec le port par défaut de Spring Boot, ou remplace `8080` par le port affiché au démarrage. Le port `80800` dépasse la limite de `65535`.

Dans Postman, sélectionne **Body → raw → JSON** et vérifie que l’en-tête `Content-Type` vaut `application/json`.

```json
{
  "email": "utilisateur@example.com",
  "password": "ton-mot-de-passe"
}
```

Le contrôleur lit les champs `email` et `password` dans une `Map<String, String>`. Un corps absent ou un JSON mal formé peut déclencher une erreur 400 avant l’authentification. Si l’erreur persiste, consulte le corps de la réponse et les logs Spring Boot associés à la requête.
