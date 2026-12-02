package com.bolsotranquilo.app.controller;

import java.time.Year;

import com.bolsotranquilo.app.service.ContaService;
import com.bolsotranquilo.app.service.OrcamentoService;
import com.bolsotranquilo.app.security.UsuarioAutenticado;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.security.core.Authentication;

@Controller
public class OrcamentoController {

    private final OrcamentoService orcamentoService;
    private final ContaService contaService;
    private final UsuarioAutenticado usuarioAutenticado;

    public OrcamentoController(OrcamentoService orcamentoService,
                               ContaService contaService,
                               UsuarioAutenticado usuarioAutenticado) {
        this.orcamentoService = orcamentoService;
        this.contaService = contaService;
        this.usuarioAutenticado = usuarioAutenticado;
    }

    @GetMapping("/contas/{contaId}/orcamento")
    public String consultar(@PathVariable Long contaId,
                            @RequestParam(required = false) Integer ano,
                            Model model,
                            Authentication authentication) {
        if (!podeAcessar(contaId, authentication)) {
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
                          Authentication authentication) {
        if (!podeAcessar(contaId, authentication)) {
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

    private boolean podeAcessar(Long contaId, Authentication authentication) {
        return usuarioAutenticado.isAdministrador(authentication)
                || contaService.buscarPorId(contaId).getCorrentista().getId()
                        .equals(usuarioAutenticado.getId(authentication));
    }

    private String[] nomesMeses() {
        return new String[] {
                "Janeiro", "Fevereiro", "Março", "Abril", "Maio", "Junho",
                "Julho", "Agosto", "Setembro", "Outubro", "Novembro", "Dezembro"
        };
    }
}
