package com.ilja.filestorage.repository.hibernate;

import com.ilja.filestorage.model.Event;
import com.ilja.filestorage.repository.EventRepository;
import com.ilja.filestorage.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.List;
import java.util.Optional;

public class HibernateEventRepositoryImpl implements EventRepository {

    private static final String FIND_BY_ID = "SELECT DISTINCT e FROM Event e " +
            "LEFT JOIN FETCH e.user " +
            "LEFT JOIN FETCH e.file " +
            "WHERE e.id = :id";

    private static final String FIND_ALL = "SELECT DISTINCT e FROM Event e " +
            "LEFT JOIN FETCH e.user " +
            "LEFT JOIN FETCH e.file " +
            "ORDER BY e.id";

    @Override
    public Event save(Event event) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            session.saveOrUpdate(event);
            tx.commit();
            return event;
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            throw new RuntimeException("Ошибка при сохранении Event", e);
        }
    }

    @Override
    public Optional<Event> findById(Integer id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Event event = session.createQuery(FIND_BY_ID, Event.class)
                    .setParameter("id", id)
                    .uniqueResult();
            return Optional.ofNullable(event);
        }
    }

    @Override
    public List<Event> findAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(FIND_ALL, Event.class).list();
        }
    }

    @Override
    public void deleteById(Integer id) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            Event event = session.get(Event.class, id);
            if (event != null) {
                session.delete(event);
            }
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            throw new RuntimeException("Ошибка при удалении Event id=" + id, e);
        }
    }
}