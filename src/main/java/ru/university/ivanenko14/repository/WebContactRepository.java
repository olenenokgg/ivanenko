package ru.university.ivanenko14.repository;

import ru.university.ivanenko14.model.Contact;
import java.util.List;
import java.util.Optional;

public interface WebContactRepository {
    List<Contact> findAll(String query);
    Optional<Contact> findById(long id);
    Contact create(Contact contact);
    boolean update(Contact contact);
    boolean delete(long id);
}
