package com.bolsotranquilo.app.web;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.stereotype.Controller;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.standaloneSetup;

class GlobalExceptionHandlerTest {

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = standaloneSetup(new ExceptionTestController())
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void invalidArgumentsRenderBadRequestPage() throws Exception {
        mockMvc.perform(get("/invalid"))
                .andExpect(status().isBadRequest())
                .andExpect(view().name("erro"));
    }

    @Test
    void missingResourcesRenderNotFoundPage() throws Exception {
        mockMvc.perform(get("/missing"))
                .andExpect(status().isNotFound())
                .andExpect(view().name("erro"));
    }

    @Controller
    static class ExceptionTestController {

        @GetMapping("/invalid")
        @ResponseBody
        String invalid() {
            throw new IllegalArgumentException("Dados inválidos.");
        }

        @GetMapping("/missing")
        @ResponseBody
        String missing() {
            throw new java.util.NoSuchElementException("Registro não encontrado.");
        }
    }
}
