package com.bolsotranquilo.app.controller;

import java.time.Year;

import com.bolsotranquilo.app.model.enums.Papel;
import com.bolsotranquilo.app.service.ContaService;
import com.bolsotranquilo.app.service.OrcamentoService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class OrcamentoController {

    private final OrcamentoService orcamentoService;
    private final ContaService contaService;

    public OrcamentoController(OrcamentoService orcamentoService, ContaService contaService) {
        this.orcamentoService = orcamentoService;
        this.contaService = contaService;
    }

    @GetMapping("/contas/{contaId}/orcamento")
    public String consultar(@PathVariable Long contaId,
                            @RequestParam(required = false) Integer ano,
                            Model model,
                            HttpSession session) {
        if (!podeAcessar(contaId, session)) {
            return "redirect:/";
        }
        int anoSelecionado = validarAno(ano);
        var relatorio = orcamentoService.gerar(contaId, anoSelecionado);
        model.addAttribute("conta", contaService.buscarPorId(contaId));
        model.addAttribute("relatorio", relatorio);
        model.addAttribute("meses", nomesMeses());
        return "orcamento/tabela";
    }

    @GetMapping("/contas/{contaId}/orcamento/grafico")
    public String grafico(@PathVariable Long contaId,
                          @RequestParam(required = false) Integer ano,
                          Model model,
                          HttpSession session) {
        if (!podeAcessar(contaId, session)) {
            return "redirect:/";
        }
        int anoSelecionado = validarAno(ano);
        var relatorio = orcamentoService.gerar(contaId, anoSelecionado);
        model.addAttribute("conta", contaService.buscarPorId(contaId));
        model.addAttribute("relatorio", relatorio);
        model.addAttribute("meses", nomesMeses());
        return "orcamento/grafico";
    }

    private int validarAno(Integer ano) {
        int selecionado = ano == null ? Year.now().getValue() : ano;
        if (selecionado < 1900 || selecionado > 2100) {
            throw new IllegalArgumentException("Informe um ano entre 1900 e 2100.");
        }
        return selecionado;
    }

    private boolean podeAcessar(Long contaId, HttpSession session) {
        return Papel.ADMINISTRADOR.equals(session.getAttribute("papel"))
                || contaService.buscarPorId(contaId).getCorrentista().getId()
                        .equals(session.getAttribute("correntistaId"));
    }

    private String[] nomesMeses() {
        return new String[] {
                "Janeiro", "Fevereiro", "Março", "Abril", "Maio", "Junho",
                "Julho", "Agosto", "Setembro", "Outubro", "Novembro", "Dezembro"
        };
    }
}
