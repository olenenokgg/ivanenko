package ru.university.ivanenko14.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ru.university.ivanenko14.api.CreateContactRequest;
import ru.university.ivanenko14.api.UpdateContactRequest;
import ru.university.ivanenko14.model.Contact;
import ru.university.ivanenko14.service.WebContactService;

import java.util.List;

@RestController
@RequestMapping("/contact")
public class ContactController {
    private final WebContactService service;

    public ContactController(WebContactService service) {
        this.service = service;
    }

    @GetMapping("/all")
    public List<Contact> getAll(@RequestParam(defaultValue = "") String q) {
        return service.getAll(q);
    }

    @GetMapping("/{id}")
    public Contact getById(@PathVariable long id) {
        return service.getById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Contact create(@RequestBody CreateContactRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public Contact update(@PathVariable long id, @RequestBody UpdateContactRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long id) {
        service.delete(id);
    }
}
