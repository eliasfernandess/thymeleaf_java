package com.finan.orcamento.controller;

import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import com.finan.orcamento.model.UsuarioModel;
import com.finan.orcamento.repositories.UsuarioRepository;
import com.finan.orcamento.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/usuarios")
public class UsuarioController {
    @Autowired
    private UsuarioService usuarioService;
    @Autowired
    private UsuarioRepository usuarioRepository;

    @GetMapping
    public String getUsuarioPage(Model model) {
        List<UsuarioModel> usuarios = usuarioService.buscarUsuario();
        model.addAttribute("usuarios", usuarios);
        model.addAttribute("usuarioModel", new UsuarioModel());
        if(!model.containsAttribute("usuarioParaAtualizar")){
            model.addAttribute("usuarioParaAtualizar", null);
        }
        return "usuarioPage";
    }

    @PostMapping
    public String cadastraUsuario(@ModelAttribute UsuarioModel usuarioModel, RedirectAttributes redirectAttributes) {
        usuarioService.cadastrarUsuario(usuarioModel);
        redirectAttributes.addFlashAttribute("mensagem", "Usuário cadastrado com sucesso!");
        return "redirect:/usuarios";
    }

    @PostMapping("/buscar")
    public String buscarUsuarioPorNome(@RequestParam("nomeBusca") String nomeBusca, RedirectAttributes redirectAttributes) {
        Optional<UsuarioModel> usuarioEncontrado = usuarioRepository.findByNomeUsuario(nomeBusca);
        if (usuarioEncontrado.isPresent()) {
            redirectAttributes.addFlashAttribute("usuarioParaAtualizar", usuarioEncontrado.get());
        } else {
            redirectAttributes.addFlashAttribute("erroBusca", "Usuário com o nome '" + nomeBusca + "' não encontrado.");
        }
        return "redirect:/usuarios";
    }

    @PostMapping("/atualizar")
    public String atualizarUsuario(@ModelAttribute UsuarioModel usuarioParaAtualizar, RedirectAttributes redirectAttributes) {
        usuarioRepository.save(usuarioParaAtualizar);
        redirectAttributes.addFlashAttribute("mensagem", "Usuário atualizado com sucesso!");
        return "redirect:/usuarios";
    }

    @GetMapping("/deletar/{id}")
    public String deletarUsuario(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        usuarioService.deletaUsuario(id);
        redirectAttributes.addFlashAttribute("mensagem", "Usuário deletado com sucesso!");
        return "redirect:/usuarios";
    }
}