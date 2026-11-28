package com.bolsotranquilo.app.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.bolsotranquilo.app.model.Comentario;
import com.bolsotranquilo.app.model.Transacao;
import com.bolsotranquilo.app.service.ComentarioService;
import com.bolsotranquilo.app.service.TransacaoService;
import com.bolsotranquilo.app.web.dto.ComentarioDto;
import jakarta.validation.Valid;
import org.springframework.validation.BindingResult;

@Controller
public class ComentarioController {

    private final ComentarioService comentarioService;
    private final TransacaoService transacaoService;

    public ComentarioController(ComentarioService comentarioService, TransacaoService transacaoService) {
        this.comentarioService = comentarioService;
        this.transacaoService = transacaoService;
    }

    // UC05 - Correntista adiciona comentário a uma transação
    @PostMapping("/transacoes/{transacaoId}/comentario")
    public String adicionar(@PathVariable Long transacaoId,
                             @Valid @ModelAttribute("comentario") ComentarioDto dto,
                             BindingResult bindingResult,
                             RedirectAttributes redirectAttributes) {
        Transacao transacao = transacaoService.buscarPorId(transacaoId);
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("erro",
                    bindingResult.getAllErrors().get(0).getDefaultMessage());
        } else {
            try {
                comentarioService.adicionar(transacaoId, dto.getTexto());
                redirectAttributes.addFlashAttribute("sucesso", "Comentário adicionado.");
            } catch (IllegalArgumentException exception) {
                redirectAttributes.addFlashAttribute("erro", exception.getMessage());
            }
        }
        return "redirect:/contas/" + transacao.getConta().getId() + "/transacoes";
    }

    // UC06 - Correntista edita comentário existente
    @PostMapping("/comentarios/{comentarioId}/editar")
    public String editar(@PathVariable Long comentarioId,
                          @Valid @ModelAttribute("comentario") ComentarioDto dto,
                          BindingResult bindingResult,
                          RedirectAttributes redirectAttributes) {
        Comentario comentario = comentarioService.buscarPorId(comentarioId);
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("erro",
                    bindingResult.getAllErrors().get(0).getDefaultMessage());
        } else {
            try {
                comentarioService.editar(comentarioId, dto.getTexto());
                redirectAttributes.addFlashAttribute("sucesso", "Comentário atualizado.");
            } catch (IllegalArgumentException exception) {
                redirectAttributes.addFlashAttribute("erro", exception.getMessage());
            }
        }
        return "redirect:/contas/" + comentario.getTransacao().getConta().getId() + "/transacoes";
    }

    // UC06 - Correntista exclui comentário existente
    @PostMapping("/comentarios/{comentarioId}/excluir")
    public String excluir(@PathVariable Long comentarioId, RedirectAttributes redirectAttributes) {
        Comentario comentario = comentarioService.buscarPorId(comentarioId);
        Long contaId = comentario.getTransacao().getConta().getId();
        comentarioService.excluir(comentarioId);
        redirectAttributes.addFlashAttribute("sucesso", "Comentário excluído.");
        return "redirect:/contas/" + contaId + "/transacoes";
    }
}