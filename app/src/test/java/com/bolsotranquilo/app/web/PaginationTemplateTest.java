package com.bolsotranquilo.app.web;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.mock.web.MockServletContext;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.WebContext;
import org.thymeleaf.templateresolver.ClassLoaderTemplateResolver;
import org.thymeleaf.templatemode.TemplateMode;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.thymeleaf.web.servlet.JakartaServletWebApplication;

import static org.junit.jupiter.api.Assertions.assertTrue;

class PaginationTemplateTest {

    @Test
    void paginationLinksKeepThePageSizeAndDateFilters() {
        ClassLoaderTemplateResolver resolver = new ClassLoaderTemplateResolver();
        resolver.setPrefix("templates/");
        resolver.setSuffix(".html");
        resolver.setTemplateMode(TemplateMode.HTML);
        TemplateEngine templateEngine = new SpringTemplateEngine();
        templateEngine.setTemplateResolver(resolver);

        MockServletContext servletContext = new MockServletContext();
        MockHttpServletRequest request = new MockHttpServletRequest(servletContext);
        MockHttpServletResponse response = new MockHttpServletResponse();
        var exchange = JakartaServletWebApplication.buildApplication(servletContext).buildExchange(request, response);
        WebContext context = new WebContext(exchange, Locale.ROOT);
        context.setVariable("pagina", new PageImpl<>(
                List.of(1, 2), PageRequest.of(1, 10), 22));
        context.setVariable("url", "/contas/9/transacoes");
        context.setVariable("dataInicio", LocalDate.of(2026, 1, 1));
        context.setVariable("dataFim", LocalDate.of(2026, 3, 31));

        String html = templateEngine.process("fragments/paginacao", context);

        assertTrue(html.contains("/contas/9/transacoes?page=0&amp;size=10"));
        assertTrue(html.contains("dataInicio=2026-01-01"));
        assertTrue(html.contains("dataFim=2026-03-31"));
        assertTrue(html.contains("Página 2 de 3"));
    }
}
