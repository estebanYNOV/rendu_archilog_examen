# Documentation d’Architecture – Projet Microservices Coworking

## 1. Introduction

Ce projet a pour objectif de concevoir une architecture microservices permettant de gérer un système de réservation de salles de coworking.

L’application est découpée en plusieurs services indépendants afin de garantir :

* une meilleure scalabilité
* une maintenabilité accrue
* une séparation claire des responsabilités

---

## 2. Choix de l’architecture microservices

L’architecture microservices a été choisie plutôt qu’un monolithe pour plusieurs raisons :

### Avantages

* **Indépendance des services** : chaque service peut évoluer séparément
* **Déploiement indépendant**
* **Meilleure résilience** : une panne n’affecte pas toute l’application
* **Scalabilité ciblée**

### Inconvénients (assumés)

* Complexité accrue
* Communication réseau (latence)
* Gestion distribuée des données

---

## 🔧 3. Description des microservices

### Room Service

Responsable de la gestion des salles de coworking.

#### Fonctionnalités :

* Création de salles
* Consultation des salles
* Gestion des informations (ville, nom, capacité…)

#### Justification :

Ce service est isolé car les salles représentent une entité centrale mais indépendante.

---

### 👤 Member Service

Responsable de la gestion des utilisateurs.

#### Fonctionnalités :

* Création de membres
* Consultation des profils
* Gestion des informations utilisateur

#### Justification :

La gestion des utilisateurs est découplée pour permettre une réutilisation future (authentification, abonnements…).

---

### Reservation Service

Responsable de la gestion des réservations.

#### Fonctionnalités :

* Création de réservations
* Vérification des disponibilités
* Lien entre membres et salles

#### Justification :

Ce service contient la logique métier principale et dépend des deux autres services.

---

## 4. Communication entre services

Les microservices communiquent via des appels HTTP REST.

### Exemple :

* Reservation Service → Room Service
* Reservation Service → Member Service

### Choix :

* **REST** a été choisi pour sa simplicité et sa compatibilité avec Spring Boot
* Communication synchrone adaptée au besoin du projet

---

## 5. Gestion des bases de données

Chaque microservice possède sa propre base de données.

### Pourquoi ?

* Respect du principe **Database per Service**
* Évite les couplages forts
* Permet une évolution indépendante

---

## Documentation API (Swagger)

Chaque microservice expose une documentation Swagger via **springdoc-openapi**.

### Avantages :

* Visualisation des endpoints
* Test direct via interface web
* Documentation automatique

---

## 7. Choix techniques

### Framework

* **Spring Boot** : simplicité et rapidité de développement

### API

* **Spring Web (REST)**

### Documentation

* **springdoc-openapi (Swagger)**

### Build

* **Maven**

---

## 8. Améliorations possibles

* Mise en place d’un **API Gateway**
* Ajout d’un **service de découverte (Eureka)**
* Implémentation de **sécurité (JWT / OAuth2)**
* Communication asynchrone (Kafka, RabbitMQ)
* Centralisation des logs

---

## 9. Conclusion

Cette architecture respecte les principes des microservices :

* découplage
* indépendance
* évolutivité

Elle permet de répondre efficacement aux besoins du système de réservation tout en restant extensible pour des évolutions futures.

---
