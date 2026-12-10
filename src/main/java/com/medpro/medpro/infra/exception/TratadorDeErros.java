package com.medpro.medpro.infra.exception;

import com.medpro.medpro.model.dto.DadosErro;
import com.medpro.medpro.model.dto.DadosErroValidacao;
import jakarta.persistence.EntityNotFoundException;
import org.hibernate.ObjectNotFoundException;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;
import java.util.Map;

@RestControllerAdvice
public class TratadorDeErros {

    private static final Map<String, String> MENSAGENS_POR_CONSTRAINT = Map.of(
            "medicos_email_key", "E-mail já cadastrado",
            "medicos_crm_key", "CRM já cadastrado",
            "pacientes_email_key", "E-mail já cadastrado",
            "pacientes_cpf_key", "CPF já cadastrado");

    // O getReferenceById lança a exceção do Hibernate, que não herda da exceção do JPA
    @ExceptionHandler({EntityNotFoundException.class, ObjectNotFoundException.class})
    public ResponseEntity<Void> tratarErro404() {
        return ResponseEntity.notFound().build();
    }

    // Mesma mensagem para usuário inexistente e senha errada
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<DadosErro> tratarErroAutenticacao() {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new DadosErro("Login ou senha inválidos"));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<List<DadosErroValidacao>> tratarErro400(MethodArgumentNotValidException ex) {
        var erros = ex.getFieldErrors().stream().map(DadosErroValidacao::new).toList();
        return ResponseEntity.badRequest().body(erros);
    }

    @ExceptionHandler(ValidacaoException.class)
    public ResponseEntity<DadosErro> tratarErroRegraDeNegocio(ValidacaoException ex) {
        return ResponseEntity.badRequest().body(new DadosErro(ex.getMessage()));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<DadosErro> tratarCorpoInvalido() {
        return ResponseEntity.badRequest().body(new DadosErro("Corpo da requisição inválido"));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<DadosErro> tratarViolacaoDeIntegridade(DataIntegrityViolationException ex) {
        var mensagem = "Os dados violam uma restrição do banco";
        if (ex.getCause() instanceof ConstraintViolationException causa && causa.getConstraintName() != null) {
            mensagem = MENSAGENS_POR_CONSTRAINT.getOrDefault(causa.getConstraintName(), mensagem);
        }
        return ResponseEntity.badRequest().body(new DadosErro(mensagem));
    }
}
