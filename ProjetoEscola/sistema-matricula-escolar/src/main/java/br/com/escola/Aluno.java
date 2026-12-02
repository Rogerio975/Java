package br.com.escola;

import java.time.LocalDate;
import java.time.Period;

public class Aluno {
    private final String nome;
    private final String cpf;
    private final LocalDate dataNascimento;
    private final String email;
    private final String endereco;

    public Aluno(String nome, String cpf, LocalDate dataNascimento, String email, String endereco) {
        this.nome = nome;
        this.cpf = cpf;
        this.dataNascimento = dataNascimento;
        this.email = email;
        this.endereco = endereco;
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

    public int calcularIdade(LocalDate dataReferencia) {
        return Period.between(dataNascimento, dataReferencia).getYears();
    }
}
