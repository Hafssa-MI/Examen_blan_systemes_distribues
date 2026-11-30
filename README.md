# Système de gestion des commandes : Event Sourcing et CQRS

**Réalisé par :** Hafssa Miftah Idrissi

## 1. Présentation
Application distribuée basée sur les microservices, pilotée par les événements (Event Sourcing et CQRS), pour gérer les commandes de produits des clients.

**Technologies :** Java 21, Spring Boot 4.0.7, Spring Cloud 2025.1.2, Axon 4.13.1, Axon Server, Kafka, MySQL

## 2. Architecture technique
Frontend → Gateway → Microservices (Customer, Inventory, Order)
- Services techniques : Eureka, Config Service
- Axon Server : bus de commandes, d'événements, de requêtes et Event Store
- MySQL : une base de lecture par microservice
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

### ## 6.1 Discovery Service
Serveur Eureka qui permet aux microservices de s'enregistrer et de se découvrir.

![img.png](img.png)