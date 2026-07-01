package com.ilja.filestorage.repository.hibernate;

import com.ilja.filestorage.model.File;
import com.ilja.filestorage.repository.FileRepository;
import com.ilja.filestorage.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.List;
import java.util.Optional;

public class HibernateFileRepositoryImpl implements FileRepository {

    private static final String FIND_ALL = "SELECT f FROM File f ORDER BY f.name";

    @Override
    public File save(File file) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            session.saveOrUpdate(file);
            tx.commit();
            return file;
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            throw new RuntimeException("Ошибка при сохранении File", e);
        }
    }

    @Override
    public Optional<File> findById(Integer id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            File file = session.get(File.class, id);
            return Optional.ofNullable(file);
        }
    }

    @Override
    public List<File> findAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(FIND_ALL, File.class).list();
        }
    }

    @Override
    public void deleteById(Integer id) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            File file = session.get(File.class, id);
            if (file != null) {
                session.delete(file);
            }
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            throw new RuntimeException("Ошибка при удалении File id=" + id, e);
        }
    }
}