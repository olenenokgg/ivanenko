package ru.university.ivanenko14;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:contacts;DB_CLOSE_DELAY=-1")
@AutoConfigureMockMvc
@Transactional
class ContactApiTest {
    @Autowired MockMvc api;

    private static final String BODY = """
            {"lastName":" Орлов ","firstName":"Иван","phone1":"111","phone2":"222","phone3":"333"}
            """;

    @Test
    void editAndDeleteOnlyOneNamesake() throws Exception {
        long first = createContact();
        long second = createContact();
        api.perform(get("/contact/all").param("q", "орл"))
                .andExpect(jsonPath("$.length()").value(2));
        for (String number : new String[]{"11", "22", "33"}) {
            api.perform(get("/contact/all").param("q", number))
                    .andExpect(jsonPath("$.length()").value(2));
        }
        api.perform(put("/contact/{id}", first).contentType(APPLICATION_JSON).content(BODY.replace("111", "999")))
                .andExpect(status().isOk());
        api.perform(get("/contact/{id}", first)).andExpect(jsonPath("$.phone1").value("999"));
        api.perform(delete("/contact/{id}", first)).andExpect(status().isNoContent());
        api.perform(get("/contact/{id}", first)).andExpect(status().isNotFound());
        api.perform(get("/contact/{id}", second)).andExpect(jsonPath("$.phone1").value("111"));
    }

    private long createContact() throws Exception {
        var response = api.perform(post("/contact").contentType(APPLICATION_JSON).content(BODY))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.lastName").value("Орлов"))
                .andReturn().getResponse();
        Number id = JsonPath.read(response.getContentAsString(), "$.id");
        return id.longValue();
    }

    @Test
    void rejectInvalidInput() throws Exception {
        api.perform(post("/contact").contentType(APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.message").exists());
        api.perform(put("/contact/42").contentType(APPLICATION_JSON).content(BODY.replace("111", " ")))
                .andExpect(status().isBadRequest());
        api.perform(delete("/contact/42")).andExpect(status().isNotFound());
    }
}
