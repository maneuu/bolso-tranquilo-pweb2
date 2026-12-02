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
import org.springframework.data.domain.Sort;

import com.bolsotranquilo.app.model.Transacao;
import com.bolsotranquilo.app.model.enums.Movimento;
import com.bolsotranquilo.app.service.CategoriaService;
import com.bolsotranquilo.app.service.ComentarioService;
import com.bolsotranquilo.app.service.ContaService;
import com.bolsotranquilo.app.service.TransacaoService;
import com.bolsotranquilo.app.web.dto.TransacaoDto;
import com.bolsotranquilo.app.web.dto.ComentarioDto;
import com.bolsotranquilo.app.web.PaginationSupport;
import com.bolsotranquilo.app.security.UsuarioAutenticado;

import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;

@Controller
public class TransacaoController {

    private final TransacaoService transacaoService;
    private final ContaService contaService;
    private final CategoriaService categoriaService;
    private final ComentarioService comentarioService;
    private final UsuarioAutenticado usuarioAutenticado;

    public TransacaoController(TransacaoService transacaoService,
                                ContaService contaService,
                                CategoriaService categoriaService,
                                ComentarioService comentarioService,
                                UsuarioAutenticado usuarioAutenticado) {
        this.transacaoService = transacaoService;
        this.contaService = contaService;
        this.categoriaService = categoriaService;
        this.comentarioService = comentarioService;
        this.usuarioAutenticado = usuarioAutenticado;
    }

    @GetMapping("/contas/{contaId}/transacoes")
    public String listar(@PathVariable Long contaId,
                         @RequestParam(required = false) LocalDate dataInicio,
                         @RequestParam(required = false) LocalDate dataFim,
                         @RequestParam(defaultValue = "0") int page,
                         @RequestParam(defaultValue = "10") int size,
                         Model model,
                         Authentication authentication) {
        if (!podeAcessarConta(contaId, authentication)) {
            return "redirect:/";
        }
        if (dataInicio == null && dataFim == null) {
            LocalDate hoje = LocalDate.now();
            dataInicio = hoje.withDayOfMonth(1);
            dataFim = hoje.withDayOfMonth(hoje.lengthOfMonth());
        }
        if (dataInicio != null && dataFim != null && dataInicio.isAfter(dataFim)) {
            throw new IllegalArgumentException("A data inicial não pode ser posterior à data final.");
        }
        var pageable = PaginationSupport.pageable(page, size,
                Sort.by(Sort.Order.desc("data"), Sort.Order.desc("id")));
        var pagina = transacaoService.listarPorContaEPeriodo(contaId, dataInicio, dataFim, pageable);
        var transacoes = pagina.getContent();
        model.addAttribute("conta", contaService.buscarPorId(contaId));
        model.addAttribute("transacoes", transacoes);
        model.addAttribute("pagina", pagina);
        model.addAttribute("saldo", transacaoService.calcularSaldoPorContaEPeriodo(contaId, dataInicio, dataFim));
        model.addAttribute("dataInicio", dataInicio);
        model.addAttribute("dataFim", dataFim);
        return "transacao/lista";
    }

    @GetMapping("/contas/{contaId}/transacoes/novo")
    public String novo(@PathVariable Long contaId, Model model, Authentication authentication) {
        if (!podeAcessarConta(contaId, authentication)) {
            return "redirect:/";
        }
        model.addAttribute("transacao", new TransacaoDto());
        model.addAttribute("conta", contaService.buscarPorId(contaId));
        model.addAttribute("contaId", contaId);
        model.addAttribute("categorias", categoriaService.listarAtivas());
        model.addAttribute("movimentos", Movimento.values());
        return "transacao/form";
    }

    @GetMapping("/transacoes/{id}")
    public String consultar(@PathVariable Long id, Model model, Authentication authentication) {
        Transacao transacao = transacaoService.buscarPorId(id);
        if (!podeAcessarConta(transacao.getConta().getId(), authentication)) {
            return "redirect:/";
        }
        model.addAttribute("transacao", transacao);
        model.addAttribute("comentarios", comentarioService.buscarPorTransacao(id));
        model.addAttribute("comentario", new ComentarioDto());
        return "transacao/detalhes";
    }

    // UC03 - Correntista cria transação para conta
    @PostMapping("/contas/{contaId}/transacoes")
    public String salvar(@PathVariable Long contaId,
                          @Valid @ModelAttribute("transacao") TransacaoDto dto,
                          BindingResult bindingResult,
                          Model model,
                          RedirectAttributes redirectAttributes,
                          Authentication authentication) {
        if (!podeAcessarConta(contaId, authentication)) {
            return "redirect:/";
        }
        if (bindingResult.hasErrors()) {
            prepararFormulario(model, contaId);
            return "transacao/form";
        }
        transacaoService.criar(contaId, dto.getCategoriaId(), toEntity(dto));
        redirectAttributes.addFlashAttribute("sucesso", "Transação criada com sucesso.");
        return "redirect:/contas/" + contaId + "/transacoes";
    }

    @GetMapping("/transacoes/{id}/editar")
    public String editar(@PathVariable Long id, Model model, Authentication authentication) {
        Transacao transacao = transacaoService.buscarPorId(id);
        if (!podeAcessarConta(transacao.getConta().getId(), authentication)) {
            return "redirect:/";
        }
        model.addAttribute("transacao", toDto(transacao));
        model.addAttribute("contaId", transacao.getConta().getId());
        model.addAttribute("categorias", categoriaService.listarAtivas());
        model.addAttribute("movimentos", Movimento.values());
        return "transacao/form";
    }

    // UC04 - Correntista edita transação existente
    @PostMapping("/transacoes/{id}")
    public String atualizar(@PathVariable Long id,
                             @Valid @ModelAttribute("transacao") TransacaoDto dto,
                             BindingResult bindingResult,
                             Model model,
                             RedirectAttributes redirectAttributes,
                             Authentication authentication) {
        Transacao existente = transacaoService.buscarPorId(id);
        if (!podeAcessarConta(existente.getConta().getId(), authentication)) {
            return "redirect:/";
        }
        if (bindingResult.hasErrors()) {
            dto.setId(id);
            model.addAttribute("transacao", dto);
            prepararFormulario(model, existente.getConta().getId());
            return "transacao/form";
        }
        Transacao atualizada = transacaoService.editar(id, dto.getCategoriaId(), toEntity(dto));
        redirectAttributes.addFlashAttribute("sucesso", "Transação atualizada com sucesso.");
        return "redirect:/transacoes/" + atualizada.getId();
    }

    @PostMapping("/transacoes/{id}/excluir")
    public String excluir(@PathVariable Long id,
                          RedirectAttributes redirectAttributes,
                          Authentication authentication) {
        Transacao transacao = transacaoService.buscarPorId(id);
        if (!podeAcessarConta(transacao.getConta().getId(), authentication)) {
            return "redirect:/";
        }
        Long contaId = transacao.getConta().getId();
        transacaoService.excluir(id);
        redirectAttributes.addFlashAttribute("sucesso", "Transação excluída com sucesso.");
        return "redirect:/contas/" + contaId + "/transacoes";
    }

    private boolean podeAcessarConta(Long contaId, Authentication authentication) {
        Long correntistaId = contaService.buscarPorId(contaId).getCorrentista().getId();
        return usuarioAutenticado.isAdministrador(authentication)
                || correntistaId.equals(usuarioAutenticado.getId(authentication));
    }

    private void prepararFormulario(Model model, Long contaId) {
        model.addAttribute("conta", contaService.buscarPorId(contaId));
        model.addAttribute("contaId", contaId);
        model.addAttribute("categorias", categoriaService.listarAtivas());
        model.addAttribute("movimentos", Movimento.values());
    }

    private Transacao toEntity(TransacaoDto dto) {
        Transacao transacao = new Transacao();
        transacao.setId(dto.getId());
        transacao.setData(dto.getData());
        transacao.setDescricao(dto.getDescricao());
        transacao.setValor(dto.getValor());
        transacao.setMovimento(dto.getMovimento());
        return transacao;
    }

    private TransacaoDto toDto(Transacao transacao) {
        TransacaoDto dto = new TransacaoDto();
        dto.setId(transacao.getId());
        dto.setData(transacao.getData());
        dto.setDescricao(transacao.getDescricao());
        dto.setValor(transacao.getValor());
        dto.setMovimento(transacao.getMovimento());
        dto.setCategoriaId(transacao.getCategoria().getId());
        return dto;
    }
}