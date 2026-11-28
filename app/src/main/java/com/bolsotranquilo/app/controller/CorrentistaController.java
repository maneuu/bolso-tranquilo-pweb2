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
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;

import com.bolsotranquilo.app.model.Correntista;
import com.bolsotranquilo.app.model.enums.Papel;
import com.bolsotranquilo.app.service.CorrentistaService;
import com.bolsotranquilo.app.web.PaginationSupport;
import com.bolsotranquilo.app.web.dto.CorrentistaDto;

import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/correntistas")
public class CorrentistaController {

    private final CorrentistaService correntistaService;

    public CorrentistaController(CorrentistaService correntistaService) {
        this.correntistaService = correntistaService;
    }

    // UC20 - Administrador acessa listagem de correntistas
    @GetMapping
    public String listar(@RequestParam(defaultValue = "0") int page,
                         @RequestParam(defaultValue = "10") int size,
                         Model model,
                         HttpSession session) {
        if (!isAdministrador(session)) {
            return minhasContas(session);
        }
        var pageable = PaginationSupport.pageable(page, size,
                Sort.by(Sort.Order.asc("nome"), Sort.Order.asc("id")));
        Page<Correntista> pagina = correntistaService.listarTodos(pageable);
        model.addAttribute("correntistas", pagina.getContent());
        model.addAttribute("pagina", pagina);
        return "correntista/lista";
    }

    @GetMapping("/novo")
    public String novo(Model model, HttpSession session) {
        if (!isAdministrador(session)) {
            return minhasContas(session);
        }
        model.addAttribute("correntista", new CorrentistaDto());
        model.addAttribute("papeis", Papel.values());
        return "correntista/form";
    }

    // UC21 - Administrador cadastra correntista
    @PostMapping
    public String salvar(@Valid @ModelAttribute("correntista") CorrentistaDto dto, BindingResult bindingResult,
                          Model model,
                          RedirectAttributes redirectAttributes,
                          HttpSession session) {
        if (!isAdministrador(session)) {
            return minhasContas(session);
        }
        if (bindingResult.hasErrors()) {
            model.addAttribute("papeis", Papel.values());
            return "correntista/form";
        }
        try {
            correntistaService.cadastrar(toEntity(dto));
            redirectAttributes.addFlashAttribute("sucesso", "Correntista cadastrado com sucesso.");
            return "redirect:/correntistas";
        } catch (IllegalArgumentException e) {
            // login já existe: volta pro form (não redireciona) pra manter os dados digitados
            model.addAttribute("correntista", dto);
            model.addAttribute("papeis", Papel.values());
            model.addAttribute("erro", e.getMessage());
            return "correntista/form";
        }

    }

    private Correntista toEntity(CorrentistaDto dto) {
        Correntista correntista = new Correntista();
        correntista.setNome(dto.getNome());
        correntista.setLogin(dto.getLogin());
        correntista.setSenha(dto.getSenha());
        correntista.setPapel(dto.getPapel());
        return correntista;
    }

    @PostMapping("/{id}/bloquear")
    public String bloquear(@PathVariable Long id,
                           RedirectAttributes redirectAttributes,
                           HttpSession session) {
        return alterarBloqueio(id, true, "Correntista bloqueado com sucesso.", redirectAttributes, session);
    }

    @PostMapping("/{id}/desbloquear")
    public String desbloquear(@PathVariable Long id,
                              RedirectAttributes redirectAttributes,
                              HttpSession session) {
        return alterarBloqueio(id, false, "Correntista desbloqueado com sucesso.", redirectAttributes, session);
    }

    @PostMapping("/{id}/excluir")
    public String excluir(@PathVariable Long id,
                          RedirectAttributes redirectAttributes,
                          HttpSession session) {
        if (!isAdministrador(session)) {
            return minhasContas(session);
        }
        correntistaService.excluir(id);
        redirectAttributes.addFlashAttribute("sucesso", "Correntista excluído com sucesso.");
        return "redirect:/correntistas";
    }

    private String alterarBloqueio(Long id, boolean bloqueado, String mensagem,
                                   RedirectAttributes redirectAttributes, HttpSession session) {
        if (!isAdministrador(session)) {
            return minhasContas(session);
        }
        correntistaService.alterarBloqueio(id, bloqueado);
        redirectAttributes.addFlashAttribute("sucesso", mensagem);
        return "redirect:/correntistas";
    }

    private boolean isAdministrador(HttpSession session) {
        return Papel.ADMINISTRADOR.equals(session.getAttribute("papel"));
    }

    private String minhasContas(HttpSession session) {
        return "redirect:/correntistas/" + session.getAttribute("correntistaId") + "/contas";
    }
}