package ru.university.ivanenko14.service;

import org.springframework.stereotype.Service;
import ru.university.ivanenko14.api.ContactRequest;
import ru.university.ivanenko14.exception.BusinessException;
import ru.university.ivanenko14.exception.ContactNotFoundException;
import ru.university.ivanenko14.model.Contact;
import ru.university.ivanenko14.repository.WebContactRepository;

import java.util.List;

@Service
public class WebContactService {
    private final WebContactRepository repository;

    public WebContactService(WebContactRepository repository) {
        this.repository = repository;
    }

    public List<Contact> getAll(String query) {
        return repository.findAll(query.strip());
    }

    public Contact getById(long id) {
        return repository.findById(id).orElseThrow(() -> missing(id));
    }

    public Contact create(ContactRequest request) {
        return repository.create(validated(request));
    }

    public Contact update(long id, ContactRequest request) {
        Contact contact = validated(request);
        contact.setId(id);
        if (!repository.update(contact)) throw missing(id);
        return contact;
    }

    public void delete(long id) {
        if (!repository.delete(id)) throw missing(id);
    }

    private ContactNotFoundException missing(long id) {
        return new ContactNotFoundException("Контакт №" + id + " не найден.");
    }

    private Contact validated(ContactRequest request) {
        return new Contact(required(request.lastName(), "Фамилия", 100),
                required(request.firstName(), "Имя", 100),
                required(request.phone1(), "Основной телефон", 30),
                optionalPhone(request.phone2()), optionalPhone(request.phone3()));
    }

    private String required(String value, String field, int limit) {
        if (value == null || value.isBlank()) {
            throw new BusinessException("Заполните поле «" + field + "».");
        }
        if (value.strip().length() > limit) {
            throw new BusinessException("Поле «" + field + "» допускает до " + limit + " символов.");
        }
        return value.strip();
    }

    private String optionalPhone(String phone) {
        return phone == null || phone.isBlank() ? null : required(phone, "Дополнительный телефон", 30);
    }
}
