package com.bolsotranquilo.app.controller;

import com.bolsotranquilo.app.model.Categoria;
import com.bolsotranquilo.app.model.enums.NaturezaCategoria;
import com.bolsotranquilo.app.model.enums.Papel;
import com.bolsotranquilo.app.service.CategoriaService;
import com.bolsotranquilo.app.web.dto.CategoriaDto;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.bind.annotation.RequestParam;

import com.bolsotranquilo.app.web.PaginationSupport;

@Controller
@RequestMapping("/categorias")
public class CategoriaController {

    private final CategoriaService categoriaService;

    public CategoriaController(CategoriaService categoriaService) {
        this.categoriaService = categoriaService;
    }

    @GetMapping
    public String listar(@RequestParam(defaultValue = "0") int page,
                         @RequestParam(defaultValue = "10") int size,
                         Model model,
                         HttpSession session) {
        if (!isAdministrador(session)) {
            return minhasContas(session);
        }
        var pageable = PaginationSupport.pageable(page, size,
                Sort.by(Sort.Order.asc("natureza"), Sort.Order.asc("ordem"), Sort.Order.asc("id")));
        var pagina = categoriaService.listarTodas(pageable);
        model.addAttribute("categorias", pagina.getContent());
        model.addAttribute("pagina", pagina);
        return "categoria/lista";
    }

    @GetMapping("/nova")
    public String nova(Model model, HttpSession session) {
        if (!isAdministrador(session)) {
            return minhasContas(session);
        }
        prepararFormulario(model, new CategoriaDto());
        return "categoria/form";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model, HttpSession session) {
        if (!isAdministrador(session)) {
            return minhasContas(session);
        }
        Categoria categoria = categoriaService.buscarPorId(id);
        CategoriaDto dto = new CategoriaDto();
        dto.setNome(categoria.getNome());
        dto.setNatureza(categoria.getNatureza());
        dto.setOrdem(categoria.getOrdem());
        dto.setAtiva(categoria.isAtiva());
        model.addAttribute("categoriaId", id);
        prepararFormulario(model, dto);
        return "categoria/form";
    }

    @PostMapping
    public String salvar(@Valid @ModelAttribute("categoria") CategoriaDto dto,
                         BindingResult bindingResult,
                         Model model,
                         RedirectAttributes redirectAttributes,
                         HttpSession session) {
        if (!isAdministrador(session)) {
            return minhasContas(session);
        }
        if (bindingResult.hasErrors()) {
            prepararFormulario(model, dto);
            return "categoria/form";
        }
        categoriaService.salvar(toEntity(dto));
        redirectAttributes.addFlashAttribute("sucesso", "Categoria cadastrada com sucesso.");
        return "redirect:/categorias";
    }

    @PostMapping("/{id}")
    public String atualizar(@PathVariable Long id,
                            @Valid @ModelAttribute("categoria") CategoriaDto dto,
                            BindingResult bindingResult,
                            Model model,
                            RedirectAttributes redirectAttributes,
                            HttpSession session) {
        if (!isAdministrador(session)) {
            return minhasContas(session);
        }
        if (bindingResult.hasErrors()) {
            model.addAttribute("categoriaId", id);
            prepararFormulario(model, dto);
            return "categoria/form";
        }
        categoriaService.atualizar(id, toEntity(dto));
        redirectAttributes.addFlashAttribute("sucesso", "Categoria atualizada com sucesso.");
        return "redirect:/categorias";
    }

    private void prepararFormulario(Model model, CategoriaDto dto) {
        model.addAttribute("categoria", dto);
        model.addAttribute("naturezas", NaturezaCategoria.values());
    }

    private Categoria toEntity(CategoriaDto dto) {
        Categoria categoria = new Categoria();
        categoria.setNome(dto.getNome().trim());
        categoria.setNatureza(dto.getNatureza());
        categoria.setOrdem(dto.getOrdem());
        categoria.setAtiva(dto.isAtiva());
        return categoria;
    }

    private boolean isAdministrador(HttpSession session) {
        return Papel.ADMINISTRADOR.equals(session.getAttribute("papel"));
    }

    private String minhasContas(HttpSession session) {
        return "redirect:/correntistas/" + session.getAttribute("correntistaId") + "/contas";
    }
}
