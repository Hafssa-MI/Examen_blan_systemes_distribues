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

![img_7.png](img_7.png)
![img_8.png](img_8.png)
