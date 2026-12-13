
package ru.university.ivanenko14;

import ru.university.ivanenko14.controller.CmdController;
import ru.university.ivanenko14.repository.ContactRepository;
import ru.university.ivanenko14.repository.ContactRepositoryH2Impl;
import ru.university.ivanenko14.service.ContactService;

public class Main {
    public static void main(String[] args) {

        ContactRepository repository = new ContactRepositoryH2Impl();

        ContactService service = new ContactService(repository);
        CmdController controller = new CmdController(service);

        controller.run();
    }
}
