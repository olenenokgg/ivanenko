
package ru.university.ivanenko14;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import ru.university.ivanenko14.model.Contact;
import ru.university.ivanenko14.repository.ContactRepository;
import ru.university.ivanenko14.repository.ContactRepositoryH2Impl;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ContactRepositoryH2Test {

    @TempDir
    Path tempDir;

    private ContactRepository repository;
    private String url;

    @BeforeEach
    void setUp() {
        url = "jdbc:h2:file:" +
                tempDir.resolve("test_contacts")
                        .toAbsolutePath()
                        .toString()
                        .replace('\\', '/');

        repository = new ContactRepositoryH2Impl(url);
    }

    @Test
    void testAdd() {
        Contact contact = new Contact(
                "Иванов", "Иван",
                "+79991112233", null, null
        );

        repository.add(contact);

        List<Contact> contacts = repository.findAll();

        assertEquals(1, contacts.size());
        assertEquals("Иванов", contacts.get(0).getLastName());
        assertEquals("Иван", contacts.get(0).getFirstName());
        assertEquals("+79991112233", contacts.get(0).getPhone1());
    }


    @Test
    void testSorting() {
        repository.add(new Contact(
                "Сидоров", "Иван", "111", null, null
        ));

        repository.add(new Contact(
                "Алексеев", "Петр", "222", null, null
        ));

        repository.add(new Contact(
                "Борисов", "Антон", "333", null, null
        ));

        List<Contact> contacts = repository.findAll();

        assertEquals(3, contacts.size());
        assertEquals("Алексеев", contacts.get(0).getLastName());
        assertEquals("Борисов", contacts.get(1).getLastName());
        assertEquals("Сидоров", contacts.get(2).getLastName());
    }


    @Test
    void testFindByLastName() {
        repository.add(new Contact(
                "Петров", "Алексей", "123456", null, null
        ));

        List<Contact> found =
                repository.findByLastName("Петров");

        assertEquals(1, found.size());
        assertEquals("Петров", found.get(0).getLastName());
    }


    @Test
    void testFindByPhone() {
        repository.add(new Contact(
                "Смирнов", "Олег",
                "111111", "222222", null
        ));

        List<Contact> found =
                repository.findByPhone("222");

        assertEquals(1, found.size());
        assertEquals("Смирнов", found.get(0).getLastName());
    }


    @Test
    void testUpdate() {
        repository.add(new Contact(
                "Иванов", "Иван", "123456", null, null
        ));

        Contact updatedContact = new Contact(
                "Иванов", "Иван", "987654", null, null
        );

        boolean updated = repository.update(
                "Иванов", "Иван", updatedContact
        );

        assertTrue(updated);
        assertEquals(
                "987654",
                repository.findAll().get(0).getPhone1()
        );
    }


    @Test
    void testDelete() {
        repository.add(new Contact(
                "Кузнецов", "Денис", "123456", null, null
        ));

        boolean deleted = repository.delete(
                "Кузнецов", "Денис"
        );

        assertTrue(deleted);
        assertEquals(0, repository.findAll().size());
    }

    @Test
    void testDeleteNotFound() {
        boolean deleted = repository.delete(
                "Несуществующий", "Абонент"
        );

        assertFalse(deleted);
    }


    @Test
    void testPersistence() {
        repository.add(new Contact(
                "Орлов", "Андрей", "555555", null, null
        ));

        ContactRepository newRepository =
                new ContactRepositoryH2Impl(url);

        List<Contact> contacts = newRepository.findAll();

        assertEquals(1, contacts.size());
        assertEquals("Орлов", contacts.get(0).getLastName());
        assertEquals("555555", contacts.get(0).getPhone1());
    }
}
