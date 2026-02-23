

import com.example.model.Equipement;
import com.example.model.Reservation;
import com.example.model.Salle;
import com.example.model.Utilisateur;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;
import java.time.LocalDateTime;

public class App {

    public static void main(String[] args) {
        EntityManagerFactory emf = null;
        try {
            emf = Persistence.createEntityManagerFactory("gestion-reservations");
            System.out.println("EntityManagerFactory créé avec succès !");

            System.out.println("\n=== TEST 1 : Relations + Cascade PERSIST/MERGE ===");
            testRelationsEtCascade(emf);

            System.out.println("\n=== TEST 2 : Suppression orpheline (orphanRemoval) ===");
            testSuppressionOrpheline(emf);

            System.out.println("\n=== TEST 3 : Relation ManyToMany Salle ↔ Equipement ===");
            testRelationManyToMany(emf);

        } catch (Exception e) {
            System.err.println("Erreur globale dans le main : ");
            e.printStackTrace();
        } finally {
            if (emf != null && emf.isOpen()) {
                emf.close();
                System.out.println("EntityManagerFactory fermé.");
            }
        }
    }

    private static void testRelationManyToMany(EntityManagerFactory emf) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();

            // Création des équipements (pas encore persistés)
            Equipement projecteur = new Equipement("Projecteur HD", "Projecteur Full HD avec HDMI");
            Equipement ecran = new Equipement("Écran interactif 75\"", "Écran tactile 4K");
            Equipement visio = new Equipement("Système visioconférence", "Caméra HD + micro intégré");

            // Création des salles
            Salle salleReunion = new Salle("Salle Réunion D104", 25);
            salleReunion.setDescription("Salle pour réunions d'équipe");

            Salle salleFormation = new Salle("Salle Formation E205", 40);
            salleFormation.setDescription("Salle équipée pour formations");

            // Ajout bidirectionnel des équipements aux salles
            salleReunion.addEquipement(projecteur);
            salleReunion.addEquipement(visio);

            salleFormation.addEquipement(projecteur);
            salleFormation.addEquipement(ecran);

            // Persistance : on persiste les salles → cascade PERSIST vers les équipements
            em.persist(salleReunion);
            em.persist(salleFormation);

            em.getTransaction().commit();
            System.out.println("→ Salles et équipements créés et liés (cascade PERSIST OK)");

            // --------------------------------------------------------------------
            // Vérification des relations après commit
            // --------------------------------------------------------------------
            em.clear();

            // Recharger une salle pour voir ses équipements
            Salle salleReunionPersistee = em.find(Salle.class, salleReunion.getId());
            System.out.println("\nSalle : " + salleReunionPersistee.getNom());
            System.out.println("Équipements associés :");
            for (Equipement eq : salleReunionPersistee.getEquipements()) {
                System.out.println("  - " + eq.getNom() + " (" + eq.getDescription() + ")");
            }

            // Recharger une salle pour voir ses équipements
            Salle salleFormationPersistee = em.find(Salle.class, salleFormation.getId());
            System.out.println("\nSalle : " + salleFormationPersistee.getNom());
            System.out.println("Équipements associés :");
            for (Equipement eq : salleFormationPersistee.getEquipements()) {
                System.out.println("  - " + eq.getNom() + " (" + eq.getDescription() + ")");
            }

            // Recharger un équipement et voir les salles associées
            Equipement projecteurPersist = em.createQuery(
                            "SELECT e FROM Equipement e WHERE e.nom = :nom", Equipement.class)
                    .setParameter("nom", "Projecteur HD")
                    .getSingleResult();

            System.out.println("\nÉquipement : " + projecteurPersist.getNom());
            System.out.println("Présent dans les salles :");
            for (Salle s : projecteurPersist.getSalles()) {
                System.out.println("  - " + s.getNom());
            }

            // --------------------------------------------------------------------
            // Test de suppression d'un lien ManyToMany (sans supprimer l'entité)
            // --------------------------------------------------------------------
            em.getTransaction().begin();

            // Re-merge pour être sûr d'avoir l'entité gérée
            salleReunionPersistee = em.merge(salleReunionPersistee);

            // Retrait du projecteur de la salle de réunion
            salleReunionPersistee.removeEquipement(projecteurPersist);

            em.getTransaction().commit();
            System.out.println("→ Lien Projecteur ↔ Salle Réunion supprimé (ManyToMany OK)");

            em.clear();

            // Vérification finale
            Salle salleApres = em.find(Salle.class, salleReunion.getId());
            System.out.println("\nSalle Réunion après retrait : " + salleApres.getNom());
            System.out.println("Équipements restants :");
            for (Equipement eq : salleApres.getEquipements()) {
                System.out.println("  - " + eq.getNom());
            }

            Equipement projecteurApres = em.find(Equipement.class, projecteurPersist.getId());
            System.out.println("Le projecteur existe toujours ? " + (projecteurApres != null ? "OUI" : "NON"));

        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            System.err.println("Erreur dans testRelationManyToMany :");
            e.printStackTrace();
        } finally {
            em.close();
        }

    }

    private static void testRelationsEtCascade(EntityManagerFactory emf) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();

            Salle salle = new Salle("Salle A101", 30);
            salle.setDescription("Salle de réunion avec projecteur");

            Utilisateur utilisateur = new Utilisateur("Dupont", "Jean", "jean.dupont@example.com");


            Reservation reservation = new Reservation(
                    LocalDateTime.now().plusDays(1),
                    LocalDateTime.now().plusDays(1).plusHours(2),
                    "Réunion hebdomadaire"
            );

            // Liaison bidirectionnelle
            reservation.getSalle(salle);
            reservation.setUtilisateur(utilisateur);

            reservation.setSalle(salle);
            reservation.setUtilisateur(utilisateur);

            // 3. Associer les côtés OneToMany (bidirectionnel)
            utilisateur.getReservations().add(reservation);
            salle.getReservations().add(reservation);

            // 4. Persister les parents d'abord → cascade va marcher
            em.persist(salle);           // important : d'abord la salle
            em.persist(utilisateur);     // ensuite l'utilisateur + ses reservations

            em.getTransaction().commit();
            System.out.println("→ Création et persistance OK");

            // Vérification
            em.clear();

            Utilisateur u = em.find(Utilisateur.class, utilisateur.getId());
            System.out.println("Utilisateur : " + u);
            System.out.println("Réservations : " + u.getReservations().size());

            Salle s = em.find(Salle.class, salle.getId());
            System.out.println("Salle : " + s);
            System.out.println("Réservations : " + s.getReservations().size());

        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            e.printStackTrace();
        } finally {
            em.close();
        }}
    private static void testSuppressionOrpheline(EntityManagerFactory emf) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();

            // Création des entités parentes d'abord (salles + utilisateur)
            Salle salle1 = new Salle("Salle B202", 20);
            Salle salle2 = new Salle("Salle C303", 15);

            Utilisateur user = new Utilisateur("Martin", "Sophie", "sophie.martin@example.com");

            // Persistance des entités sans dépendances problématiques
            em.persist(salle1);
            em.persist(salle2);
            em.persist(user);

            // Création des réservations (après que utilisateur et salles existent)
            Reservation r1 = new Reservation(
                    LocalDateTime.now().plusDays(2),
                    LocalDateTime.now().plusDays(2).plusHours(1),
                    "Entretien annuel"
            );

            Reservation r2 = new Reservation(
                    LocalDateTime.now().plusDays(3),
                    LocalDateTime.now().plusDays(3).plusHours(2),
                    "Formation sécurité"
            );

            // Liaison des deux côtés
            user.addReservation(r1);
            user.addReservation(r2);

            salle1.addReservation(r1);
            salle2.addReservation(r2);

            // Pas besoin de em.persist(r1) ou r2 grâce au cascade ALL sur Utilisateur
            // Mais Hibernate va les persister via le cascade quand on commit

            em.getTransaction().commit();
            System.out.println("→ Utilisateur + 2 réservations créés avec succès");

            // --------------------------------------------------------------------
            // Deuxième transaction : test de la suppression orpheline
            // --------------------------------------------------------------------
            em.getTransaction().begin();

            // Recharger l'utilisateur pour travailler sur une entité gérée
            Utilisateur userReload = em.find(Utilisateur.class, user.getId());

            System.out.println("Avant suppression : " + userReload.getReservations().size() + " réservations");

            // On retire la première réservation de la collection
            Reservation aSupprimer = userReload.getReservations().get(0);

            // Méthode utilitaire qui retire de la liste ET met utilisateur à null
            userReload.removeReservation(aSupprimer);

            em.getTransaction().commit();
            System.out.println("→ Réservation retirée → orphanRemoval devrait la supprimer en base");

            // Vérification finale
            em.clear();

            Utilisateur userApres = em.find(Utilisateur.class, user.getId());
            System.out.println("Après suppression : " + userApres.getReservations().size() + " réservations restantes");

            Reservation verif = em.find(Reservation.class, aSupprimer.getId());
            System.out.println("La réservation supprimée existe-t-elle encore ? " + (verif != null ? "OUI (problème !)" : "NON → orphanRemoval OK"));

        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            System.err.println("Erreur dans testSuppressionOrpheline :");
            e.printStackTrace();
        } finally {
            em.close();
        }
    }
    }