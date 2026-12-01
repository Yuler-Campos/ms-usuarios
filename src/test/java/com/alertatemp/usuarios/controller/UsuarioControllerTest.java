package com.alertatemp.usuarios.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Prueba de punta a punta de los endpoints contra H2 (con los datos iniciales cargados). */
@SpringBootTest
@AutoConfigureMockMvc
class UsuarioControllerTest {

    @Autowired
    MockMvc mvc;

    @Test
    void loginCorrectoNoDevuelveLaClave() throws Exception {
        mvc.perform(post("/api/usuarios/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"usuario\":\"jefatura1\",\"clave\":\"Galpon123\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rol").value("JEFATURA"))
                .andExpect(jsonPath("$.clave").doesNotExist());
    }

    @Test
    void loginIncorrectoDevuelve401() throws Exception {
        mvc.perform(post("/api/usuarios/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"usuario\":\"jefatura1\",\"clave\":\"mala\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void listarSupervisores() throws Exception {
        mvc.perform(get("/api/usuarios").param("rol", "SUPERVISOR"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void crudCompleto() throws Exception {
        String json = "{\"usuario\":\"operario9\",\"clave\":\"Clave123\",\"nombre\":\"Prueba\",\"rol\":\"OPERARIO\","
                + "\"telefono\":\"+56 9 0000 0000\",\"correo\":\"prueba@ejemplo.cl\"}";
        mvc.perform(post("/api/usuarios").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated());
        mvc.perform(post("/api/usuarios").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isConflict());
        mvc.perform(put("/api/usuarios/operario9").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Editado\",\"rol\":\"OPERARIO\",\"telefono\":\"+56\",\"correo\":\"e@ejemplo.cl\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Editado"));
        mvc.perform(delete("/api/usuarios/operario9")).andExpect(status().isNoContent());
        mvc.perform(get("/api/usuarios/operario9")).andExpect(status().isNotFound());
    }

    @Test
    void crearConDatosInvalidosDevuelve400() throws Exception {
        mvc.perform(post("/api/usuarios").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"usuario\":\"x\",\"clave\":\"1\",\"nombre\":\"\",\"rol\":\"OPERARIO\",\"telefono\":\"\",\"correo\":\"malo\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.correo").exists());
    }
}
