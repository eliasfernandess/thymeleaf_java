package com.finan.orcamento.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name="cliente")
public class ClienteModel implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(name="nome_cliente")
    private String nomeCliente;

    @NotBlank
    @Column(name="rg")
    private String rg;

    @NotBlank
    @Column(name="cpf")
    private String cpf;

    @NotBlank
    @Column(name="nomeMae")
    private String nomeMae;

    @JsonIgnore
    @OneToMany(mappedBy = "cliente") // Aponta para o campo "cliente" em OrcamentoModel
    private List<OrcamentoModel> orcamentos = new ArrayList<>();

    public ClienteModel(){}

    public ClienteModel(Long id, String nomeCliente, String rg, String cpf, String nomeMae, List<OrcamentoModel> orcamentos) {
        this.id = id;
        this.nomeCliente = nomeCliente;
        this.rg = rg;
        this.cpf = cpf;
        this.nomeMae = nomeMae;
        this.orcamentos = orcamentos;
    }

    // Getters e Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNomeCliente() {
        return nomeCliente;
    }

    public void setNomeCliente(String nomeCliente) {
        this.nomeCliente = nomeCliente;
    }

    public String getRg() {
        return rg;
    }

    public void setRg(String rg) {
        this.rg = rg;
    }

    public String getCpf() {
        return cpf;
    }

    public void setCpf(String cpf) {
        this.cpf = cpf;
    }

    public String getNomeMae() {
        return nomeMae;
    }

    public void setNomeMae(String nomeMae) {
        this.nomeMae = nomeMae;
    }

    public List<OrcamentoModel> getOrcamentos() {
        return orcamentos;
    }

    public void setOrcamentos(List<OrcamentoModel> orcamentos) {
        this.orcamentos = orcamentos;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ClienteModel that = (ClienteModel) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}