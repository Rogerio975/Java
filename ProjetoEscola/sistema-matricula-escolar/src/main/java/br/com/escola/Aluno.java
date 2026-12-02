package br.com.escola;

import java.time.LocalDate;
import java.time.Period;
import java.util.Objects;

public class Aluno {
    private final Integer matricula;
    private final String nome;
    private final String cpf;
    private final LocalDate dataNascimento;
    private final String email;
    private final String endereco;

    public Aluno(String nome, String cpf, LocalDate dataNascimento, String email, String endereco) {
<<<<<<< HEAD
        this.nome = textoObrigatorio(nome, "nome");
        this.cpf = ValidadorCpf.normalizar(cpf);
        this.dataNascimento = Objects.requireNonNull(dataNascimento, "dataNascimento");
        this.email = textoObrigatorio(email, "email");
        this.endereco = textoObrigatorio(endereco, "endereco");
    }

    private static String textoObrigatorio(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException(campo + " é obrigatório.");
        }
        return valor.trim();
    }

    public int calcularIdade(LocalDate dataReferencia) {
        return Period.between(dataNascimento, Objects.requireNonNull(dataReferencia)).getYears();
=======
        this(null, nome, cpf, dataNascimento, email, endereco);
    }

    public Aluno(int matricula, String nome, String cpf, LocalDate dataNascimento,
                 String email, String endereco) {
        this(Integer.valueOf(matricula), nome, cpf, dataNascimento, email, endereco);
    }

    private Aluno(Integer matricula, String nome, String cpf, LocalDate dataNascimento,
                  String email, String endereco) {
        this.matricula = matricula;
        this.nome = nome;
        this.cpf = cpf;
        this.dataNascimento = dataNascimento;
        this.email = email;
        this.endereco = endereco;
>>>>>>> 157f46afcdf3c47860cddf24c9c4d2e146c236c4
    }

    public Integer getMatricula() {
        return matricula;
    }

    public String getNome() {
        return nome;
    }

    public String getCpf() {
        return cpf;
    }

    public LocalDate getDataNascimento() {
        return dataNascimento;
    }

    public String getEmail() {
        return email;
    }

    public String getEndereco() {
        return endereco;
    }
}
