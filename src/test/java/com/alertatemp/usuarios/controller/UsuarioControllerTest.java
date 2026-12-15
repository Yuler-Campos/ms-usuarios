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

// endpoints de punta a punta contra h2, con los datos iniciales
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

    @Test
    void cargaElUsuarioAdministrador() throws Exception {
        mvc.perform(get("/api/usuarios").param("rol", "ADMINISTRADOR"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].usuario").value("admin1"));
    }

    @Test
    void modificarPerfilYCambiarClave() throws Exception {
        String json = "{\"usuario\":\"operario8\",\"clave\":\"Clave123\",\"nombre\":\"Prueba\",\"rol\":\"OPERARIO\","
                + "\"telefono\":\"+56 9 0000 0000\",\"correo\":\"prueba@ejemplo.cl\"}";
        mvc.perform(post("/api/usuarios").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated());

        mvc.perform(put("/api/usuarios/operario8/perfil").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Nombre Nuevo\",\"telefono\":\"+56 9 1234 5678\",\"correo\":\"nuevo@ejemplo.cl\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Nombre Nuevo"))
                .andExpect(jsonPath("$.rol").value("OPERARIO"));
        mvc.perform(put("/api/usuarios/operario8/perfil").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"\",\"telefono\":\"+56\",\"correo\":\"malo\"}"))
                .andExpect(status().isBadRequest());

        mvc.perform(put("/api/usuarios/operario8/clave").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"claveActual\":\"mala\",\"claveNueva\":\"Nueva1234\"}"))
                .andExpect(status().isForbidden());
        mvc.perform(put("/api/usuarios/operario8/clave").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"claveActual\":\"Clave123\",\"claveNueva\":\"Nueva1234\"}"))
                .andExpect(status().isNoContent());
        mvc.perform(post("/api/usuarios/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"usuario\":\"operario8\",\"clave\":\"Nueva1234\"}"))
                .andExpect(status().isOk());

        mvc.perform(delete("/api/usuarios/operario8")).andExpect(status().isNoContent());
    }

    @Test
    void recuperarContrasenaConCodigo() throws Exception {
        String json = "{\"usuario\":\"operario6\",\"clave\":\"Clave123\",\"nombre\":\"Recupera\",\"rol\":\"OPERARIO\","
                + "\"telefono\":\"+56 9 0000 0000\",\"correo\":\"recupera@ejemplo.cl\"}";
        mvc.perform(post("/api/usuarios").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated());

        mvc.perform(post("/api/usuarios/recuperacion/solicitar").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"usuario\":\"operario6\",\"correo\":\"otro@ejemplo.cl\"}"))
                .andExpect(status().isNotFound());

        String respuesta = mvc.perform(post("/api/usuarios/recuperacion/solicitar").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"usuario\":\"operario6\",\"correo\":\"recupera@ejemplo.cl\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.minutosValidez").value(10))
                .andReturn().getResponse().getContentAsString();
        String codigo = respuesta.replaceAll(".*\"codigoSimulado\":\"(\\d{6})\".*", "$1");
        String otro = codigo.equals("000000") ? "111111" : "000000";

        mvc.perform(post("/api/usuarios/recuperacion/restablecer").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"usuario\":\"operario6\",\"codigo\":\"" + otro + "\",\"claveNueva\":\"Nueva1234\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Código incorrecto. Te quedan 4 intentos"));
        mvc.perform(post("/api/usuarios/recuperacion/restablecer").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"usuario\":\"operario6\",\"codigo\":\"" + codigo + "\",\"claveNueva\":\"Nueva1234\"}"))
                .andExpect(status().isNoContent());
        // el código ya se usó, no sirve dos veces
        mvc.perform(post("/api/usuarios/recuperacion/restablecer").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"usuario\":\"operario6\",\"codigo\":\"" + codigo + "\",\"claveNueva\":\"Otra12345\"}"))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/api/usuarios/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"usuario\":\"operario6\",\"clave\":\"Nueva1234\"}"))
                .andExpect(status().isOk());

        mvc.perform(delete("/api/usuarios/operario6")).andExpect(status().isNoContent());
    }
}
