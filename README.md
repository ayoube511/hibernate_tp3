# Gestion des Réservations de Salles – TP JPA / Hibernate

Projet réalisé dans le cadre du TP sur JPA/Hibernate : gestion des entités `Utilisateur`, `Salle`, `Réservation` et `Équipement` avec leurs relations, cascades et orphanRemoval.

## Objectifs atteints

- Création des entités avec annotations JPA
- Relations :
  - **OneToMany** bidirectionnelle : Utilisateur ↔ Réservation (cascade ALL + orphanRemoval = true)
  - **OneToMany** bidirectionnelle : Salle ↔ Réservation (cascade ALL)
  - **ManyToMany** bidirectionnelle : Salle ↔ Équipement (cascade {PERSIST, MERGE})
- Configuration Hibernate + base H2 en mémoire
- Tests démontrant les cascades et la suppression orpheline
- Logs SQL activés pour visualiser les requêtes

## Technologies

- Java 8+
- Maven
- JPA 2.2 + Hibernate 5.6.15.Final
- H2 Database (in-memory)
- SLF4J + slf4j-simple
- Hibernate Validator

## Création des tables 
<img width="1793" height="824" alt="image" src="https://github.com/user-attachments/assets/e8f8f841-22f0-44da-adc1-5b3f3c8927ad" />
<img width="1750" height="747" alt="image" src="https://github.com/user-attachments/assets/0242c462-7944-4a9e-a8b3-afab59598349" />
<img width="1725" height="521" alt="image" src="https://github.com/user-attachments/assets/d68c9b2f-245e-476d-b363-a3110963b28b" />
<img width="1747" height="589" alt="image" src="https://github.com/user-attachments/assets/b2835eb3-aff5-4199-a129-39c3a9b03d1d" />


## Insertion de l'utilisateur et de la réservation via cascad
<img width="1754" height="723" alt="image" src="https://github.com/user-attachments/assets/42e21c5e-6873-4a5b-927d-9b538d1ad34f" />
<img width="1738" height="684" alt="image" src="https://github.com/user-attachments/assets/54b3d830-108e-4698-a9c5-245eda7f5260" />
<img width="1743" height="718" alt="image" src="https://github.com/user-attachments/assets/91be41c5-e06c-4455-8fdd-033a4d5cb92b" />

## Supression orpheline
<img width="1751" height="697" alt="image" src="https://github.com/user-attachments/assets/f88a5cc5-365d-4733-abcc-f8a4c18d69e9" />
<img width="1733" height="678" alt="image" src="https://github.com/user-attachments/assets/96a73676-33c5-49b6-a426-849497ec86b0" />
<img width="1742" height="687" alt="image" src="https://github.com/user-attachments/assets/c21a5abb-255c-4e73-8763-3d23f42ba46a" />
<img width="1744" height="356" alt="image" src="https://github.com/user-attachments/assets/55ac4e4e-24b1-4aa2-ae8f-ce7539bfcb3f" />

## Relation ManyToMany 
<img width="1752" height="705" alt="image" src="https://github.com/user-attachments/assets/cc32e59e-9edf-4bc3-b5e9-c2920c3c2c28" />
<img width="1745" height="647" alt="image" src="https://github.com/user-attachments/assets/a4e93285-033b-4853-826b-7a965d63bf20" />
<img width="1740" height="694" alt="image" src="https://github.com/user-attachments/assets/f6ceec61-def5-4562-bae5-1c46121c6f46" />
<img width="1740" height="698" alt="image" src="https://github.com/user-attachments/assets/6efc98d4-f1e5-4f39-b765-0483773a1c82" />
<img width="1755" height="686" alt="image" src="https://github.com/user-attachments/assets/0542c224-b3df-4210-9621-e4d539814c60" />
<img width="1714" height="692" alt="image" src="https://github.com/user-attachments/assets/3db49b0c-daea-4506-98ce-a3231c68e9b5" />
<img width="1714" height="692" alt="image" src="https://github.com/user-attachments/assets/f6081df4-3791-49bf-9ce9-84384637077f" />
<img width="1693" height="683" alt="image" src="https://github.com/user-attachments/assets/023b5216-d8de-43d3-a63e-3ea7999bc7ab" />
<img width="1745" height="654" alt="image" src="https://github.com/user-attachments/assets/7bbe1b47-5002-4c8d-8b39-45df5e5a8b92" />
<img width="1728" height="715" alt="image" src="https://github.com/user-attachments/assets/29cefce3-45ad-45f6-afbc-4e98df531cfe" />
<img width="1737" height="281" alt="image" src="https://github.com/user-attachments/assets/4b455568-a892-4e9a-85d8-bc2dfd2ca6b9" />





