package com.bolsotranquilo.app.web;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.validation.BindException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.ModelAndView;

import java.util.NoSuchElementException;

@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(NoSuchElementException.class)
    public ModelAndView handleNotFound(NoSuchElementException exception) {
        return error(HttpStatus.NOT_FOUND, "Não encontrado", exception.getMessage());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ModelAndView handleInvalidArgument(IllegalArgumentException exception) {
        return error(HttpStatus.BAD_REQUEST, "Requisição inválida", exception.getMessage());
    }

    @ExceptionHandler({
            BindException.class,
            MethodArgumentTypeMismatchException.class,
            MissingServletRequestParameterException.class
    })
    public ModelAndView handleInvalidRequest(Exception exception) {
        return error(HttpStatus.BAD_REQUEST, "Dados inválidos",
                "Verifique os dados enviados e tente novamente.");
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ModelAndView handleConflict(DataIntegrityViolationException exception) {
        return error(HttpStatus.CONFLICT, "Operação não permitida",
                "Não foi possível concluir a operação porque os dados estão relacionados a outros registros.");
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ModelAndView handleAccessDenied() {
        return error(HttpStatus.FORBIDDEN, "Acesso negado",
                "Você não tem permissão para acessar esta página.");
    }

    @ExceptionHandler(Exception.class)
    public ModelAndView handleUnexpectedError(Exception exception, HttpServletRequest request) {
        logger.error("Erro não tratado ao processar {} {}", request.getMethod(), request.getRequestURI(), exception);
        return error(HttpStatus.INTERNAL_SERVER_ERROR, "Erro interno",
                "Ocorreu um erro inesperado. Tente novamente mais tarde.");
    }

    private ModelAndView error(HttpStatus status, String title, String message) {
        ModelAndView modelAndView = new ModelAndView("erro");
        modelAndView.setStatus(status);
        modelAndView.addObject("status", status.value());
        modelAndView.addObject("tituloErro", title);
        modelAndView.addObject("mensagemErro", message);
        return modelAndView;
    }
}
