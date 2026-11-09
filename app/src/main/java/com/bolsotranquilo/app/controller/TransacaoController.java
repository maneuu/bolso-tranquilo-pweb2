package com.bolsotranquilo.app.controller;

import java.time.LocalDate;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.validation.BindingResult;

import com.bolsotranquilo.app.model.Transacao;
import com.bolsotranquilo.app.model.enums.Movimento;
import com.bolsotranquilo.app.service.CategoriaService;
import com.bolsotranquilo.app.service.ComentarioService;
import com.bolsotranquilo.app.service.ContaService;
import com.bolsotranquilo.app.service.TransacaoService;
import com.bolsotranquilo.app.model.enums.Papel;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
@Controller
public class TransacaoController {

    private final TransacaoService transacaoService;
    private final ContaService contaService;
    private final CategoriaService categoriaService;
    private final ComentarioService comentarioService;

    public TransacaoController(TransacaoService transacaoService,
                                ContaService contaService,
                                CategoriaService categoriaService,
                                ComentarioService comentarioService) {
        this.transacaoService = transacaoService;
        this.contaService = contaService;
        this.categoriaService = categoriaService;
        this.comentarioService = comentarioService;
    }

    @GetMapping("/contas/{contaId}/transacoes")
        public String listar(@PathVariable Long contaId,
                             @RequestParam(required = false) LocalDate dataInicio,
                             @RequestParam(required = false) LocalDate dataFim,
                             Model model) {
        var transacoes = transacaoService.listarPorContaEPeriodo(contaId, dataInicio, dataFim);
        model.addAttribute("conta", contaService.buscarPorId(contaId));
        model.addAttribute("transacoes", transacoes);
        model.addAttribute("saldo", transacaoService.calcularSaldo(transacoes));
        model.addAttribute("dataInicio", dataInicio);
        model.addAttribute("dataFim", dataFim);
        return "transacao/lista";
    }

    @GetMapping("/contas/{contaId}/transacoes/novo")
    public String novo(@PathVariable Long contaId, Model model) {
        model.addAttribute("transacao", new Transacao());
        model.addAttribute("conta", contaService.buscarPorId(contaId));
        model.addAttribute("contaId", contaId);
        model.addAttribute("categorias", categoriaService.listarAtivas());
        model.addAttribute("movimentos", Movimento.values());
        return "transacao/form";
    }

    @GetMapping("/transacoes/{id}")
    public String consultar(@PathVariable Long id, Model model) {
        Transacao transacao = transacaoService.buscarPorId(id);
        model.addAttribute("transacao", transacao);
        model.addAttribute("comentarios", comentarioService.buscarPorTransacao(id));
        return "transacao/detalhes";
    }

    // UC03 - Correntista cria transação para conta
    @PostMapping("/contas/{contaId}/transacoes")
    public String salvar(@PathVariable Long contaId,
                          @RequestParam Long categoriaId,
                          @Valid @ModelAttribute Transacao transacao,
                          BindingResult bindingResult,
                          Model model,
                          RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            prepararFormulario(model, transacao, contaId);
            return "transacao/form";
        }
        transacaoService.criar(contaId, categoriaId, transacao);
        redirectAttributes.addFlashAttribute("sucesso", "Transação criada com sucesso.");
        return "redirect:/contas/" + contaId + "/transacoes";
    }

    @GetMapping("/transacoes/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        Transacao transacao = transacaoService.buscarPorId(id);
        model.addAttribute("transacao", transacao);
        model.addAttribute("contaId", transacao.getConta().getId());
        model.addAttribute("categorias", categoriaService.listarAtivas());
        model.addAttribute("movimentos", Movimento.values());
        model.addAttribute("comentarios", comentarioService.buscarPorTransacao(id));
        return "transacao/form";
    }

    // UC04 - Correntista edita transação existente
    @PostMapping("/transacoes/{id}")
    public String atualizar(@PathVariable Long id,
                             @RequestParam Long categoriaId,
                             @Valid @ModelAttribute Transacao transacao,
                             BindingResult bindingResult,
                             Model model,
                             RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            Transacao existente = transacaoService.buscarPorId(id);
            model.addAttribute("transacao", transacao);
            prepararFormulario(model, transacao, existente.getConta().getId());
            return "transacao/form";
        }
        Transacao atualizada = transacaoService.editar(id, categoriaId, transacao);
        redirectAttributes.addFlashAttribute("sucesso", "Transação atualizada com sucesso.");
        return "redirect:/contas/" + atualizada.getConta().getId() + "/transacoes";
    }

    @PostMapping("/transacoes/{id}/excluir")
    public String excluir(@PathVariable Long id,
                          RedirectAttributes redirectAttributes,
                          HttpSession session) {
        Transacao transacao = transacaoService.buscarPorId(id);
        if (!podeAcessar(transacao.getConta().getCorrentista().getId(), session)) {
            return "redirect:/";
        }
        Long contaId = transacao.getConta().getId();
        transacaoService.excluir(id);
        redirectAttributes.addFlashAttribute("sucesso", "Transação excluída com sucesso.");
        return "redirect:/contas/" + contaId + "/transacoes";
    }

    private boolean podeAcessar(Long correntistaId, HttpSession session) {
        return Papel.ADMINISTRADOR.equals(session.getAttribute("papel"))
                || correntistaId.equals(session.getAttribute("correntistaId"));
    }

    private void prepararFormulario(Model model, Transacao transacao, Long contaId) {
        model.addAttribute("conta", contaService.buscarPorId(contaId));
        model.addAttribute("contaId", contaId);
        model.addAttribute("categorias", categoriaService.listarAtivas());
        model.addAttribute("movimentos", Movimento.values());
        if (transacao.getId() != null) {
            model.addAttribute("comentarios", comentarioService.buscarPorTransacao(transacao.getId()));
        }
    }
}