package com.klef.fsad.exam;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;

import java.time.LocalDate;
import java.util.List;

public class ClientDemo {

    private static SessionFactory buildSessionFactory() {
        Configuration cfg = new Configuration();
        cfg.configure("hibernate.cfg.xml");
        cfg.addAnnotatedClass(Movie.class);
        return cfg.buildSessionFactory();
    }

    public static void main(String[] args) {
        try (SessionFactory sessionFactory = buildSessionFactory()) {
            insertSampleMovies(sessionFactory);

            // Update name and status based on ID using HQL positional parameters
            updateMovieById(sessionFactory, 1L, "Avengers: Updated", "Released");

            // Demonstrate query results
            printAllMovies(sessionFactory);
        }
    }

    private static void insertSampleMovies(SessionFactory sessionFactory) {
        try (Session session = sessionFactory.openSession()) {
            Transaction tx = session.beginTransaction();

            Movie movie1 = new Movie("Avengers: Endgame", LocalDate.of(2019, 4, 26), "Released", "Action", 181);
            Movie movie2 = new Movie("Inception", LocalDate.of(2010, 7, 16), "Released", "Sci-Fi", 148);
            Movie movie3 = new Movie("Interstellar", LocalDate.of(2014, 11, 7), "Released", "Sci-Fi", 169);

            session.persist(movie1);
            session.persist(movie2);
            session.persist(movie3);

            tx.commit();
            System.out.println("Inserted sample movies. IDs: " + movie1.getId() + ", " + movie2.getId() + ", " + movie3.getId());
        }
    }

    private static void updateMovieById(SessionFactory sessionFactory, Long id, String newName, String newStatus) {
        try (Session session = sessionFactory.openSession()) {
            Transaction tx = session.beginTransaction();

            String hql = "update Movie set name = ?1, status = ?2 where id = ?3";
            int updatedCount = session.createQuery(hql)
                    .setParameter(1, newName)
                    .setParameter(2, newStatus)
                    .setParameter(3, id)
                    .executeUpdate();

            tx.commit();
            System.out.println("Updated " + updatedCount + " row(s) for id=" + id);
        }
    }

    private static void printAllMovies(SessionFactory sessionFactory) {
        try (Session session = sessionFactory.openSession()) {
            List<Movie> movies = session.createQuery("from Movie", Movie.class).list();
            System.out.println("\nAll movies in database:");
            movies.forEach(System.out::println);
        }
    }
}
