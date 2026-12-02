package br.com.escola;

import java.time.LocalDate;
import java.time.Period;

public class Aluno {
    private final Integer matricula;
    private final String nome;
    private final String cpf;
    private final LocalDate dataNascimento;
    private final String email;
    private final String endereco;

    public Aluno(String nome, String cpf, LocalDate dataNascimento, String email, String endereco) {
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

    public int calcularIdade(LocalDate dataReferencia) {
        return Period.between(dataNascimento, dataReferencia).getYears();
    }
}
