package cl.checkpoint.reservas;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** CRUD completo con persistencia y respuestas de error en JSON (400 / 404). */
@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:reservascrud;DB_CLOSE_DELAY=-1")
@AutoConfigureMockMvc
class CrudYErroresTests {
    private static final String RUTA = "/api/reservas";

    @Autowired
    MockMvc mvc;

    private static RequestPostProcessor admin() {
        return jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN"));
    }

    @Test
    void crudCompletoPersisteLosDatos() throws Exception {
        String creado = mvc.perform(post(RUTA).with(admin()).contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"clienteId":1,"espacio":"Mesa 1","fecha":"2026-12-20","horario":"18:00"}"""))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        String id = String.valueOf(com.jayway.jsonpath.JsonPath.<Number>read(creado, "$.id"));

        mvc.perform(get(RUTA + "/" + id).with(admin())).andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(Long.parseLong(id)));
        mvc.perform(put(RUTA + "/" + id).with(admin()).contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"clienteId":1,"espacio":"Mesa 2","fecha":"2026-12-20","horario":"19:00"}"""))
                .andExpect(status().isOk());
        mvc.perform(delete(RUTA + "/" + id).with(admin())).andExpect(status().isNoContent());
        mvc.perform(get(RUTA + "/" + id).with(admin())).andExpect(status().isNotFound());
    }

    @Test
    void datosInvalidosDevuelven400ConDetalleDeCampos() throws Exception {
        mvc.perform(post(RUTA).with(admin()).contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"clienteId":1,"espacio":"Mesa 1","fecha":"20-12-2026","horario":"18:00"}"""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.campos.fecha").exists());
    }

    @Test
    void jsonMalFormadoDevuelve400() throws Exception {
        mvc.perform(post(RUTA).with(admin()).contentType(MediaType.APPLICATION_JSON).content("{no es json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").exists());
    }

    @Test
    void inexistenteDevuelve404EnJson() throws Exception {
        mvc.perform(get(RUTA + "/999999").with(admin()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.path").value(RUTA + "/999999"));
    }

    @Test
    void idNoNumericoDevuelve400() throws Exception {
        mvc.perform(get(RUTA + "/abc").with(admin())).andExpect(status().isBadRequest());
    }
}
