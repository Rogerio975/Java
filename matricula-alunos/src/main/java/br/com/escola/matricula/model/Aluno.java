package br.com.escola.matricula.model;

import java.time.LocalDate;
import java.time.Period;

/**
 * Representa um aluno matriculado.
 * <p>
 * A idade não é armazenada: é sempre calculada a partir da data de nascimento.
 * O CPF é mantido somente com dígitos (11 caracteres).
 */
public class Aluno {

    private String matricula;
    private String nome;
    private String cpf;
    private LocalDate dataNascimento;
    private String email;
    private String endereco;
    private String cep;

    public Aluno() {
    }

    public Aluno(String nome, String cpf, LocalDate dataNascimento, String email, String endereco) {
        this(null, nome, cpf, dataNascimento, email, endereco, null);
    }

    public Aluno(String nome, String cpf, LocalDate dataNascimento, String email, String endereco, String cep) {
        this(null, nome, cpf, dataNascimento, email, endereco, cep);
    }

    public Aluno(String matricula, String nome, String cpf, LocalDate dataNascimento,
                 String email, String endereco) {
        this(matricula, nome, cpf, dataNascimento, email, endereco, null);
    }

    public Aluno(String matricula, String nome, String cpf, LocalDate dataNascimento,
                 String email, String endereco, String cep) {
        this.matricula = matricula;
        this.nome = nome;
        this.cpf = cpf;
        this.dataNascimento = dataNascimento;
        this.email = email;
        this.endereco = endereco;
        this.cep = cep;
    }

    /** Idade em anos completos, calculada em relação à data de hoje. */
    public int getIdade() {
        return getIdade(LocalDate.now());
    }

    /** Idade em anos completos, calculada em relação à data informada. */
    public int getIdade(LocalDate referencia) {
        return Period.between(dataNascimento, referencia).getYears();
    }

    public String getMatricula() {
        return matricula;
    }

    public void setMatricula(String matricula) {
        this.matricula = matricula;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getCpf() {
        return cpf;
    }

    public void setCpf(String cpf) {
        this.cpf = cpf;
    }

    public LocalDate getDataNascimento() {
        return dataNascimento;
    }

    public void setDataNascimento(LocalDate dataNascimento) {
        this.dataNascimento = dataNascimento;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getEndereco() {
        return endereco;
    }

    public void setEndereco(String endereco) {
        this.endereco = endereco;
    }

    public String getCep() {
        return cep;
    }

    public void setCep(String cep) {
        this.cep = cep;
    }
}
