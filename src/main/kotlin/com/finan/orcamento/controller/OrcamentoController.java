package com.finan.orcamento.controller;

import com.finan.orcamento.model.ClienteModel;
import com.finan.orcamento.model.OrcamentoModel;
import com.finan.orcamento.model.UsuarioModel;
import com.finan.orcamento.repositories.ClienteRepository;
import com.finan.orcamento.repositories.UsuarioRepository;
import com.finan.orcamento.service.ClienteService;
import com.finan.orcamento.service.OrcamentoService;
import com.finan.orcamento.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

@Controller
@RequestMapping("/orcamentos")
public class OrcamentoController {

    @Autowired
    private OrcamentoService orcamentoService;

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private ClienteService clienteService; // Adicionado ClienteService

    @Autowired
    private ClienteRepository clienteRepository; // Adicionado ClienteRepository

    @GetMapping
    public String getOrcamentoPage(Model model) {
        model.addAttribute("orcamentos", orcamentoService.buscarCadastro());
        model.addAttribute("orcamentoModel", new OrcamentoModel());

        // Atributos para os resultados das buscas
        if (!model.containsAttribute("usuarioEncontrado")) {
            model.addAttribute("usuarioEncontrado", null);
        }
        if (!model.containsAttribute("clienteEncontrado")) {
            model.addAttribute("clienteEncontrado", null);
        }

        if (!model.containsAttribute("orcamentoParaAtualizar")) {
            model.addAttribute("orcamentoParaAtualizar", null);
        }
        return "orcamentoPage";
    }

    @PostMapping
    public String cadastrarOrcamento(@ModelAttribute OrcamentoModel orcamentoModel,
                                     @RequestParam(value = "usuarioId", required = false) Long usuarioId,
                                     @RequestParam(value = "clienteId", required = false) Long clienteId,
                                     RedirectAttributes redirectAttributes) {
        
        if (usuarioId != null) {
            try {
                UsuarioModel usuario = usuarioService.buscaId(usuarioId);
                orcamentoModel.setUsuario(usuario);
                orcamentoModel.setCliente(null); // Garante que apenas um esteja setado
            } catch (RuntimeException e) {
                redirectAttributes.addFlashAttribute("erro", "Usuário não encontrado!");
                return "redirect:/orcamentos";
            }
        } else if (clienteId != null) {
            try {
                ClienteModel cliente = clienteService.buscaId(clienteId);
                orcamentoModel.setCliente(cliente);
                orcamentoModel.setUsuario(null); // Garante que apenas um esteja setado
            } catch (RuntimeException e) {
                redirectAttributes.addFlashAttribute("erro", "Cliente não encontrado!");
                return "redirect:/orcamentos";
            }
        } else {
            redirectAttributes.addFlashAttribute("erro", "Nenhum usuário ou cliente foi selecionado para o orçamento.");
            return "redirect:/orcamentos";
        }

        orcamentoService.cadastrarOrcamento(orcamentoModel);
        redirectAttributes.addFlashAttribute("mensagem", "Orçamento cadastrado com sucesso!");
        return "redirect:/orcamentos";
    }

    @PostMapping("/buscar-usuario")
    public String buscarUsuarioPorNome(@RequestParam("nomeBusca") String nomeBusca, RedirectAttributes redirectAttributes) {
        Optional<UsuarioModel> usuarioEncontrado = usuarioRepository.findByNomeUsuario(nomeBusca);
        if (usuarioEncontrado.isPresent()) {
            redirectAttributes.addFlashAttribute("usuarioEncontrado", usuarioEncontrado.get());
        } else {
            redirectAttributes.addFlashAttribute("erro", "Usuário com o nome '" + nomeBusca + "' não encontrado.");
        }
        return "redirect:/orcamentos";
    }

    @PostMapping("/buscar-cliente")
    public String buscarClientePorNome(@RequestParam("nomeBusca") String nomeBusca, RedirectAttributes redirectAttributes) {
        Optional<ClienteModel> clienteEncontrado = clienteRepository.findByNomeCliente(nomeBusca);
        if (clienteEncontrado.isPresent()) {
            redirectAttributes.addFlashAttribute("clienteEncontrado", clienteEncontrado.get());
        } else {
            redirectAttributes.addFlashAttribute("erro", "Cliente com o nome '" + nomeBusca + "' não encontrado.");
        }
        return "redirect:/orcamentos";
    }

    @GetMapping("/editar/{id}")
    public String editarOrcamento(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            OrcamentoModel orcamento = orcamentoService.buscaId(id);
            redirectAttributes.addFlashAttribute("orcamentoParaAtualizar", orcamento);
            // Se o orçamento for de um usuário, pré-carrega ele na busca
            if (orcamento.getUsuario() != null) {
                redirectAttributes.addFlashAttribute("usuarioEncontrado", orcamento.getUsuario());
            }
            // Se for de um cliente, pré-carrega
            if (orcamento.getCliente() != null) {
                redirectAttributes.addFlashAttribute("clienteEncontrado", orcamento.getCliente());
            }
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/orcamentos";
    }

    @PostMapping("/atualizar")
    public String atualizarOrcamento(@ModelAttribute OrcamentoModel orcamentoModel, RedirectAttributes redirectAttributes) {
        // A lógica de atualização no service já recalcula o ICMS
        orcamentoService.atualizaCadastro(orcamentoModel, orcamentoModel.getId());
        redirectAttributes.addFlashAttribute("mensagem", "Orçamento atualizado com sucesso!");
        return "redirect:/orcamentos";
    }

    @GetMapping("/deletar/{id}")
    public String deletarOrcamento(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        orcamentoService.deletaOrcamento(id);
        redirectAttributes.addFlashAttribute("mensagem", "Orçamento deletado com sucesso!");
        return "redirect:/orcamentos";
    }
}