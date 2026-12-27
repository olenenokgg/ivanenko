package ru.university.ivanenko14.api;

public record ContactRequest(String lastName, String firstName, String phone1,
                             String phone2, String phone3) {}
