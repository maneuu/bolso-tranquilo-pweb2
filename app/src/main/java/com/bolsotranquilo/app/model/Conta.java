package com.bolsotranquilo.app.model;

import java.util.ArrayList;
import java.util.List;

import com.bolsotranquilo.app.model.enums.TipoConta;

import jakarta.persistence.Column;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(name = "conta")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(onlyExplicitlyIncluded = true)
public class Conta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @ToString.Include
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "correntista_id", nullable = false)
    private Correntista correntista;

    // Mantém os campos essenciais da conta preenchidos e dentro do limite.
    @NotBlank(message = "Informe o número da conta.")
    @Size(max = 30, message = "O número deve ter no máximo 30 caracteres.")
    private String numero;

    @NotBlank(message = "Informe a descrição.")
    @Size(max = 100, message = "A descrição deve ter no máximo 100 caracteres.")
    private String descricao;

    @NotNull(message = "Selecione o tipo da conta.")
    @Enumerated(EnumType.STRING)
    private TipoConta tipo;

    @Column(name = "dia_fechamento")
    @Min(value = 1, message = "O dia deve ser entre 1 e 31.")
    @Max(value = 31, message = "O dia deve ser entre 1 e 31.")
    private Integer diaFechamento;

    @OneToMany(mappedBy = "conta", cascade = CascadeType.REMOVE, orphanRemoval = true)
    private List<Transacao> transacoes = new ArrayList<>();

    @AssertTrue(message = "Informe o dia de fechamento para contas cartão.")
    public boolean isDiaFechamentoValido() {
        return tipo != TipoConta.CARTAO || diaFechamento != null;
    }
}
