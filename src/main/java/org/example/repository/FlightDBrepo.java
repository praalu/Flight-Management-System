package org.example.repository;

import org.example.model.Flight;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.boot.MetadataSources;
import org.hibernate.boot.registry.StandardServiceRegistry;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class FlightDBrepo implements FlightRepo {

    private static final Logger logger = LogManager.getLogger(FlightDBrepo.class);
    private static SessionFactory sessionFactory;

    public FlightDBrepo() {
        logger.info("Initializing FlightDBrepo with Hibernate");
        // Initializing the Hibernate SessionFactory
        final StandardServiceRegistry registry = new StandardServiceRegistryBuilder()
                .configure()
                .build();
        try {
            sessionFactory = new MetadataSources(registry).buildMetadata().buildSessionFactory();
        } catch (Exception e) {
            logger.error("Hibernate SessionFactory initialization failed", e);
            StandardServiceRegistryBuilder.destroy(registry);
        }
    }

    @Override
    public Optional<Flight> findOne(Long id) {
        logger.traceEntry("Searching flight with id: {}", id);
        try (Session session = sessionFactory.openSession()) {
            Flight flight = session.get(Flight.class, id); // Hibernate automatically maps the ID
            return logger.traceExit(Optional.ofNullable(flight));
        } catch (Exception e) {
            logger.error("Error finding flight with id: {}", id, e);
            return logger.traceExit(Optional.empty());
        }
    }

    @Override
    public List<Flight> findAll() {
        logger.traceEntry("Retrieving all flights");
        try (Session session = sessionFactory.openSession()) {
            List<Flight> flights = session.createQuery("from Flight", Flight.class).list();
            return logger.traceExit(flights);
        } catch (Exception e) {
            logger.error("Error retrieving all flights", e);
            return logger.traceExit(new ArrayList<>());
        }
    }

    @Override
    public void save(Flight entity) {
        logger.traceEntry("Saving flight: {}", entity);
        Transaction tx = null;
        try (Session session = sessionFactory.openSession()) {
            tx = session.beginTransaction();
            session.persist(entity);
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            logger.error("Error saving flight: {}", entity, e);
        }
        logger.traceExit();
    }

    @Override
    public void update(Flight entity) {
        logger.traceEntry("Updating flight: {}", entity);
        Transaction tx = null;
        try (Session session = sessionFactory.openSession()) {
            tx = session.beginTransaction();
            session.merge(entity);
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            logger.error("Error updating flight: {}", entity, e);
        }
        logger.traceExit();
    }

    @Override
    public void delete(Long id) {
        logger.traceEntry("Deleting flight with id: {}", id);
        Transaction tx = null;
        try (Session session = sessionFactory.openSession()) {
            tx = session.beginTransaction();
            Flight flight = session.get(Flight.class, id);
            if (flight != null) {
                session.remove(flight);
            }
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            logger.error("Error deleting flight with id: {}", id, e);
        }
        logger.traceExit();
    }

    @Override
    public List<Flight> findByDestinationAndDate(String destination, LocalDate date) {
        logger.traceEntry("Searching flights by destination: {} and date: {}", destination, date);
        try (Session session = sessionFactory.openSession()) {
            String hql = "FROM Flight WHERE destination = :dest AND date(departureTime) = :date";
            List<Flight> flights = session.createQuery(hql, Flight.class)
                    .setParameter("dest", destination)
                    .setParameter("date", date)
                    .list();
            return logger.traceExit(flights);
        } catch (Exception e) {
            logger.error("Error finding flights by destination: {} and date: {}", destination, date, e);
            return logger.traceExit(new ArrayList<>());
        }
    }
}