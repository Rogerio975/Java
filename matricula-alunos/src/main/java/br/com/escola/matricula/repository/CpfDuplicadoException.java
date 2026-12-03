package br.com.escola.matricula.repository;

/** Lançada quando já existe outro aluno cadastrado com o mesmo CPF. */
public class CpfDuplicadoException extends Exception {

    private static final long serialVersionUID = 1L;

    public CpfDuplicadoException(String cpf) {
        super("Já existe um aluno cadastrado com o CPF " + cpf + ".");
    }
}
