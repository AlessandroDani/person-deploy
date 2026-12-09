package com.example.deploy.controller;

import com.example.deploy.exception.PersonNotFoundException;
import com.example.deploy.model.PersonDynamo;
import com.example.deploy.service.PersonServiceDynamo;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PersonController.class)
class PersonControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PersonServiceDynamo personServiceDynamo;

    @Test
    void putReturnsUpdatedPersonKeepingCreatedAt() throws Exception {
        when(personServiceDynamo.update(any(PersonDynamo.class)))
                .thenReturn(new PersonDynamo("abc", "Ana María", "ana@x.com", "2026-01-10T10:00:00Z"));

        mockMvc.perform(put("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":\"abc\",\"name\":\"Ana María\",\"email\":\"ana@x.com\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.name").value("Ana María"))
                .andExpect(jsonPath("$.data.createdAt").value("2026-01-10T10:00:00Z"));
    }

    @Test
    void putWithoutIdOrWithInvalidEmailReturns400() throws Exception {
        mockMvc.perform(put("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Ana\",\"email\":\"no-es-un-correo\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.email").exists());

        verifyNoInteractions(personServiceDynamo);
    }

    @Test
    void putOnMissingPersonReturns404() throws Exception {
        when(personServiceDynamo.update(any(PersonDynamo.class))).thenThrow(new PersonNotFoundException());

        mockMvc.perform(put("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":\"zzz\",\"name\":\"Nadie\",\"email\":\"nadie@x.com\"}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteOnMissingPersonReturns404() throws Exception {
        doThrow(new PersonNotFoundException()).when(personServiceDynamo).delete("zzz");

        mockMvc.perform(delete("/users/zzz"))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteExistingPersonReturns200() throws Exception {
        mockMvc.perform(delete("/users/abc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id_eliminado").value("abc"));
    }
}
