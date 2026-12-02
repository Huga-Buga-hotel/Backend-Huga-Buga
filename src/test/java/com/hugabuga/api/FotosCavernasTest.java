package com.hugabuga.api;

import com.hugabuga.api.dto.CavernaDtos.CavernaDetalheRes;
import com.hugabuga.api.dto.CavernaDtos.FotoRes;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Fotos reais das cavernas (V4): URL relativa à raiz do servidor e arquivo servido sem login. */
class FotosCavernasTest extends IntegrationTestBase {

    private static final List<String> SLUGS = List.of("toca-do-mamute", "gruta-do-casal", "covil-dos-cacadores",
            "suite-do-chefe-da-tribo", "ninho-do-pterodactilo");

    @Autowired WebApplicationContext ctx;
    MockMvc mvc;

    @BeforeEach
    void mvc() { mvc = MockMvcBuilders.webAppContextSetup(ctx).apply(springSecurity()).build(); }

    @Test
    void cadaCavernaTemTresFotosLocaisComLegenda() {
        for (String slug : SLUGS) {
            CavernaDetalheRes d = cavernaService.detalhe(slug);
            assertEquals(3, d.fotos().size(), slug);
            for (int i = 0; i < 3; i++) {
                FotoRes f = d.fotos().get(i);
                assertEquals("/fotos/cavernas/" + slug + "/" + (i + 1) + ".jpg", f.url());
                assertFalse(f.legenda().isBlank());
            }
            assertEquals(d.fotos().getFirst().url(), d.caverna().fotoUrl()); // a capa é a 1ª foto
        }
    }

    @Test
    void todasAsFotosSaoServidasSemLoginComCache() throws Exception {
        for (String slug : SLUGS) {
            for (int n = 1; n <= 3; n++) {
                mvc.perform(get("/fotos/cavernas/" + slug + "/" + n + ".jpg"))
                        .andExpect(status().isOk())
                        .andExpect(content().contentType("image/jpeg"))
                        .andExpect(header().string("Cache-Control", containsString("max-age=604800")));
            }
        }
    }

    @Test
    void fotoInexistenteDa404NoFormatoPadrao() throws Exception {
        mvc.perform(get("/fotos/cavernas/toca-do-mamute/9.jpg"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.codigo").value("NAO_ENCONTRADO"));
    }
}
