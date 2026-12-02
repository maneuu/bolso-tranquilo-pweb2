package com.bolsotranquilo.app.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.validation.BindingResult;
import org.springframework.data.domain.Sort;

import com.bolsotranquilo.app.model.Conta;
import com.bolsotranquilo.app.model.enums.TipoConta;
import com.bolsotranquilo.app.service.ContaService;
import com.bolsotranquilo.app.security.UsuarioAutenticado;
import com.bolsotranquilo.app.web.PaginationSupport;
import com.bolsotranquilo.app.web.dto.ContaDto;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.security.core.Authentication;

@Controller
@RequestMapping("/correntistas/{correntistaId}/contas")
public class ContaController {

    
    private final ContaService contaService;
    private final UsuarioAutenticado usuarioAutenticado;

    public ContaController(ContaService contaService, UsuarioAutenticado usuarioAutenticado) {
        this.contaService = contaService;
        this.usuarioAutenticado = usuarioAutenticado;
    }

    // UC02 - Correntista acessar contas
    @GetMapping
    public String listar(@PathVariable Long correntistaId,
                         @RequestParam(defaultValue = "0") int page,
                         @RequestParam(defaultValue = "10") int size,
                         Model model,
                         Authentication authentication) {
        if (!podeAcessar(correntistaId, authentication)) {
            return minhasContas(authentication);
        }
        var pageable = PaginationSupport.pageable(page, size,
                Sort.by(Sort.Order.asc("numero"), Sort.Order.asc("id")));
        var pagina = contaService.listarPorCorrentista(correntistaId, pageable);
        model.addAttribute("contas", pagina.getContent());
        model.addAttribute("pagina", pagina);
        model.addAttribute("correntistaId", correntistaId);
        return "conta/lista";
    }

    @GetMapping("/novo")
    public String novo(@PathVariable Long correntistaId, Model model, Authentication authentication) {
        if (!podeAcessar(correntistaId, authentication)) {
            return minhasContas(authentication);
        }
        model.addAttribute("conta", new ContaDto());
        model.addAttribute("tipos", TipoConta.values());
        model.addAttribute("correntistaId", correntistaId);
        return "conta/form";
    }

    // UC01 - Correntista cadastra conta
    @PostMapping
    public String salvar(@PathVariable Long correntistaId,
                          @Valid @ModelAttribute("conta") ContaDto dto,
                          BindingResult bindingResult,
                          Model model,
                          RedirectAttributes redirectAttributes,
                          Authentication authentication) {
        if (!podeAcessar(correntistaId, authentication)) {
            return minhasContas(authentication);
        }
        if (bindingResult.hasErrors()) {
            model.addAttribute("tipos", TipoConta.values());
            model.addAttribute("correntistaId", correntistaId);
            return "conta/form";
        }
        contaService.cadastrar(correntistaId, toEntity(dto));
        redirectAttributes.addFlashAttribute("sucesso", "Conta cadastrada com sucesso.");
        return "redirect:/correntistas/" + correntistaId + "/contas";
    }

    private Conta toEntity(ContaDto dto) {
        Conta conta = new Conta();
        conta.setNumero(dto.getNumero());
        conta.setDescricao(dto.getDescricao());
        conta.setTipo(dto.getTipo());
        conta.setDiaFechamento(dto.getDiaFechamento());
        return conta;
    }

    @PostMapping("/{contaId}/excluir")
    public String excluir(@PathVariable Long correntistaId,
                          @PathVariable Long contaId,
                          RedirectAttributes redirectAttributes,
                          Authentication authentication) {
        if (!podeAcessar(correntistaId, authentication)) {
            return minhasContas(authentication);
        }
        if (!contaService.buscarPorId(contaId).getCorrentista().getId().equals(correntistaId)) {
            return minhasContas(authentication);
        }
        contaService.excluir(contaId);
        redirectAttributes.addFlashAttribute("sucesso", "Conta excluída com sucesso.");
        return "redirect:/correntistas/" + correntistaId + "/contas";
    }

    // Admin vê contas de qualquer um; correntista só as próprias
    private boolean podeAcessar(Long correntistaId, Authentication authentication) {
        return usuarioAutenticado.isAdministrador(authentication)
                || correntistaId.equals(usuarioAutenticado.getId(authentication));
    }

    private String minhasContas(Authentication authentication) {
        return "redirect:/correntistas/" + usuarioAutenticado.getId(authentication) + "/contas";
    }
}