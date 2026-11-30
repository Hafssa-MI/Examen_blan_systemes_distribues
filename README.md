# Système de gestion des commandes : Event Sourcing et CQRS

**Réalisé par :** Hafssa Miftah Idrissi

## 1. Présentation
Application distribuée basée sur les microservices, pilotée par les événements (Event Sourcing et CQRS), pour gérer les commandes de produits des clients.

**Technologies :** Java 21, Spring Boot 4.0.7, Spring Cloud 2025.1.2, Axon 4.13.1, Axon Server, Kafka, H2

## 2. Architecture technique
Frontend → Gateway → Microservices (Customer, Inventory, Order)
- Services techniques : Eureka, Config Service
- Axon Server : bus de commandes, d'événements, de requêtes et Event Store
- H2 : une base de lecture par microservice
- Kafka : analyse en temps réel (Analytics Service)

## 3. Diagramme de classes
![Diagramme de classes](captures/diagramme-classes.png)

## 4. Structure du projet
| Module | Rôle | Port |
|---|---|---|
| commonApi | Commands, events, DTOs, enums | - |
| discovery-service | Annuaire Eureka | 8761 |
| config-service | Configuration centralisée | 8888 |
| gateway-service | Point d'entrée | 9999 |
| customer-service | Gestion des clients | 8081 |
| inventory-service | Gestion des produits | 8082 |
| order-service | Gestion des commandes | 8083 |
| analytics-service | Kafka Streams | 8084 |

## 5. Configuration Maven
Un projet parent centralise les versions, et chaque module en hérite.


---

## 6. Réalisations :

---

### 6.1 Discovery Service
- Serveur Eureka qui permet aux microservices de s'enregistrer et de se découvrir.

![img.png](img.png)

### 6.2. Config Service
- Serveur de configuration centralisée (mode natif). Chaque microservice y récupère ses propriétés.
  * http://localhost:8888/customer-service/default
        ![img_1.png](img_1.png)
        ![img_2.png](img_2.png)

### 6.2 Gateway Service

- La gateway (port 9999) est le point d'entrée unique du système : elle reçoit les requêtes du frontend et les route vers les microservices en les retrouvant par leur nom grâce à Eureka.
- Sa configuration (routes vers customer, inventory, order et analytics) est fournie par le Config Service.
 ![img_3.png](img_3.png)
 ![img_4.png](img_4.png)

### 6.3 Axon Server

- Axon Server est déployé avec Docker. Il assure le routage des commandes, des événements et des requêtes, ainsi que le stockage des événements (Event Store).
- docker run -d --name axonserver -p 8024:8024 -p 8124:8124 axoniq/axonserver
 ![img_5.png](img_5.png)

### 6.4 CommonApi

- Module partagé par tous les microservices (librairie Maven, sans application). Il contient les éléments communs du modèle CQRS : les énumérations (`ProductState`, `OrderStatus`), les commandes, les événements, les requêtes et les DTOs des trois domaines (Customer, Inventory, Order).
- Les services Command et Query communiquent uniquement à travers ces classes, ce qui garantit leur découplage.
  ![img_6.png](img_6.png)


### 6.5 Customer service
- Ce microservice gère les clients (id, nom, adresse, email, téléphone). Il applique les patterns **CQRS** et **Event Sourcing** :
- **Partie Command** : reçoit les demandes d'écriture, les traite dans l'Aggregate et publie des événements, conservés dans Axon Server.
- **Partie Query** : écoute ces événements, met à jour la base H2 et répond aux requêtes de consultation.

![img_7.png](img_7.png)
![img_8.png](img_8.png)
![img_9.png](img_9.png)

### 6.6 Inventory service 
- Ce microservice gère les catégories et les produits. Chaque produit appartient à une catégorie et possède un nom, un prix, une quantité en stock et un état.
- **Commandes :** créer une catégorie, créer un produit, mettre à jour le stock, changer l'état d'un produit.
- **Requêtes :** lister les catégories, lister les produits, consulter un produit par son id.

Chaque modification produit un événement enregistré dans l'Event Store, à partir duquel la base de lecture H2 est mise à jour.

![img_10.png](img_10.png)
![img_11.png](img_11.png)
![img_12.png](img_12.png)
![img_13.png](img_13.png)
![img_14.png](img_14.png)
![img_15.png](img_15.png)
![img_16.png](img_16.png)

### 6.7 Order service
- Ce microservice gère les commandes. Chaque commande concerne un client et contient une ou plusieurs lignes, chacune liée à un produit.
- **Commandes :** créer une commande et changer son statut.
- **Statuts :** Créée → Activée → En préparation → Expédiée → Livrée. Une commande peut être abandonnée avant son expédition.
- **Règles métier :** une commande doit contenir au moins une ligne, et les transitions de statut invalides sont refusées.

Les événements `OrderCreatedEvent` et `OrderStatusChangedEvent` sont enregistrés dans Axon Server.

![img_17.png](img_17.png)
![img_18.png](img_18.png)
![img_19.png](img_19.png)
![img_20.png](img_20.png)

    * http://localhost:8083/api/order/queries/all
![img_21.png](img_21.png)

### 6.8 Analytics Service ( kafka Streams)
- Ce microservice analyse les commandes en temps réel.
- **Publication :** à chaque nouvelle commande, Order Service envoie son montant dans le topic Kafka `orders-topic`.
- **Traitement :** Kafka Streams regroupe les messages en fenêtres de **5 secondes** et calcule le **nombre** de commandes et leur **montant total**.
- **Consultation :** les résultats sont accessibles via `http://localhost:8084/api/analytics/orders` (fenêtres des 10 dernières minutes).
**Test :** création de plusieurs commandes successives, puis vérification des résultats dans la console et dans le navigateur.
![img_22.png](img_22.png)


### 6.9 Gateway Service

- Le Gateway (port 9999) est le point d'entrée unique de l'application. Il redirige chaque requête vers le microservice concerné, trouvé grâce à Eureka, et autorise les appels du frontend (CORS).

| Chemin | Microservice |
|---|---|
| `/api/customers/**` | Customer Service |
| `/api/inventory/**` | Inventory Service |
| `/api/order/**` | Order Service |
| `/api/analytics/**` | Analytics Service |

Les routes sont définies en Java avec `RouteLocator`.

### 6.10 Frontend (React)

Interface web développée avec React et Vite, qui communique avec les microservices à travers le Gateway. Elle permet de :

- gérer les clients, les catégories et les produits ;
- passer des commandes et faire évoluer leur statut ;
- consulter les statistiques en temps réel.

![img_23.png](img_23.png)
![img_24.png](img_24.png)
![img_25.png](img_25.png)

## Lancement de l'application

1. Démarrer Axon Server et Kafka (Docker)
2. Démarrer discovery-service puis config-service
3. Démarrer les microservices métier et analytics-service
4. Démarrer gateway-service
5. Dans `frontend` : `npm install` puis `npm run dev`, et ouvrir `http://localhost:5173`