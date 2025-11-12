package com.finan.orcamento.controller;

import com.finan.orcamento.model.ClienteModel;
import com.finan.orcamento.repositories.ClienteRepository;
import com.finan.orcamento.service.ClienteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/clientes")
public class ClienteController {
    @Autowired
    private ClienteService clienteService;

    @Autowired
    private ClienteRepository clienteRepository;

    @GetMapping
    public String getClientePage(Model model) {
        List<ClienteModel> clientes = clienteService.buscarClientes();
        model.addAttribute("clientes", clientes);
        model.addAttribute("clienteModel", new ClienteModel());
        if(!model.containsAttribute("clienteParaAtualizar")){
            model.addAttribute("clienteParaAtualizar", null);
        }
        return "clientePage";
    }

    @PostMapping
    public String cadastraCliente(@ModelAttribute ClienteModel clienteModel, RedirectAttributes redirectAttributes) {
        clienteService.cadastrarCliente(clienteModel);
        redirectAttributes.addFlashAttribute("mensagem", "Cliente cadastrado com sucesso!");
        return "redirect:/clientes";
    }

    @PostMapping("/buscar")
    public String buscarClientePorNome(@RequestParam("nomeBusca") String nomeBusca, RedirectAttributes redirectAttributes) {
        Optional<ClienteModel> clienteEncontrado = clienteRepository.findByNomeCliente(nomeBusca);
        if (clienteEncontrado.isPresent()) {
            redirectAttributes.addFlashAttribute("clienteParaAtualizar", clienteEncontrado.get());
        } else {
            redirectAttributes.addFlashAttribute("erroBusca", "Cliente com o nome '" + nomeBusca + "' não encontrado.");
        }
        return "redirect:/clientes";
    }

    @PostMapping("/atualizar")
    public String atualizarCliente(@ModelAttribute("clienteParaAtualizar") ClienteModel clienteParaAtualizar, RedirectAttributes redirectAttributes) {
        // Corrigindo para usar o service que busca antes de salvar
        clienteService.atualizaCliente(clienteParaAtualizar, clienteParaAtualizar.getId());
        redirectAttributes.addFlashAttribute("mensagem", "Cliente atualizado com sucesso!");
        return "redirect:/clientes";
    }

    @GetMapping("/deletar/{id}")
    public String deletarCliente(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        clienteService.deletaCliente(id);
        redirectAttributes.addFlashAttribute("mensagem", "Cliente deletado com sucesso!");
        return "redirect:/clientes";
    }
}