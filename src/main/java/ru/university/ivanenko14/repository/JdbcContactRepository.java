package ru.university.ivanenko14.repository;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.BeanPropertySqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;
import ru.university.ivanenko14.model.Contact;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class JdbcContactRepository implements WebContactRepository {
    private final NamedParameterJdbcTemplate jdbc;
    private static final String SELECT = "SELECT id, last_name, first_name, phone1, phone2, phone3 FROM contacts ";
    private static final RowMapper<Contact> MAPPER = (rs, row) -> {
        var contact = new Contact(rs.getString("last_name"), rs.getString("first_name"),
                rs.getString("phone1"), rs.getString("phone2"), rs.getString("phone3"));
        contact.setId(rs.getLong("id"));
        return contact;
    };

    public JdbcContactRepository(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<Contact> findAll(String query) {
        String sql = SELECT + """
                WHERE LOWER(last_name) LIKE LOWER(:q) ESCAPE '!'
                   OR LOWER(first_name) LIKE LOWER(:q) ESCAPE '!'
                   OR phone1 LIKE :q ESCAPE '!'
                   OR phone2 LIKE :q ESCAPE '!'
                   OR phone3 LIKE :q ESCAPE '!'
                ORDER BY LOWER(last_name), LOWER(first_name), phone1, id
                """;
        String pattern = query.replace("!", "!!").replace("%", "!%").replace("_", "!_");
        return jdbc.query(sql, Map.of("q", "%" + pattern + "%"), MAPPER);
    }

    @Override
    public Optional<Contact> findById(long id) {
        return jdbc.query(SELECT + "WHERE id = :id", Map.of("id", id), MAPPER).stream().findFirst();
    }

    @Override
    public Contact create(Contact contact) {
        var keys = new GeneratedKeyHolder();
        jdbc.update("""
                INSERT INTO contacts(last_name, first_name, phone1, phone2, phone3)
                VALUES (:lastName, :firstName, :phone1, :phone2, :phone3)
                """, new BeanPropertySqlParameterSource(contact), keys, new String[]{"id"});
        contact.setId(keys.getKey().longValue());
        return contact;
    }

    @Override
    public boolean update(Contact contact) {
        return jdbc.update("""
                UPDATE contacts SET last_name = :lastName, first_name = :firstName,
                    phone1 = :phone1, phone2 = :phone2, phone3 = :phone3
                WHERE id = :id
                """, new BeanPropertySqlParameterSource(contact)) == 1;
    }

    @Override
    public boolean delete(long id) {
        return jdbc.update("DELETE FROM contacts WHERE id = :id", Map.of("id", id)) == 1;
    }
}
