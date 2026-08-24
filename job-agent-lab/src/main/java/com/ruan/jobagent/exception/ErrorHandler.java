package com.ruan.jobagent.exception;

import com.ruan.jobagent.exception.agent.AgentChatException;
import com.ruan.jobagent.exception.agent.AgentConversationNotFoundException;
import com.ruan.jobagent.exception.agent.AgentExecutionException;
import com.ruan.jobagent.exception.auth.EmailAlreadyRegisteredException;
import com.ruan.jobagent.exception.auth.EmailDeliveryException;
import com.ruan.jobagent.exception.auth.InvalidCredentialsException;
import com.ruan.jobagent.exception.auth.LoginException;
import com.ruan.jobagent.exception.auth.RegistrationException;
import com.ruan.jobagent.exception.auth.UnsupportedEmailDomainException;
import com.ruan.jobagent.exception.auth.VerificationCodeException;
import com.ruan.jobagent.exception.auth.VerificationCodeRateLimitException;
import com.ruan.jobagent.exception.favorite.FavoriteQuestionAlreadyExistsException;
import com.ruan.jobagent.exception.favorite.FavoriteQuestionNotFoundException;
import com.ruan.jobagent.exception.favorite.FavoriteQuestionOperationException;
import com.ruan.jobagent.exception.history.HistoryNotFoundException;
import com.ruan.jobagent.exception.history.HistoryOperationException;
import com.ruan.jobagent.exception.history.HistoryValidationException;
import com.ruan.jobagent.exception.questionbank.QuestionBankConflictException;
import com.ruan.jobagent.exception.questionbank.QuestionBankAiException;
import com.ruan.jobagent.exception.questionbank.QuestionBankNotFoundException;
import com.ruan.jobagent.exception.questionbank.QuestionBankOperationException;
import com.ruan.jobagent.exception.questionbank.QuestionBankValidationException;
import com.ruan.jobagent.exception.wrongquestion.WrongQuestionAlreadyExistsException;
import com.ruan.jobagent.exception.wrongquestion.WrongQuestionNotFoundException;
import com.ruan.jobagent.exception.wrongquestion.WrongQuestionOperationException;
import com.ruan.jobagent.exception.wrongquestion.WrongQuestionValidationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ErrorHandler
{
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public String handleValidError(MethodArgumentNotValidException error)
    {
        return error.getBindingResult().getFieldError().getDefaultMessage();
    }

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(UnsupportedEmailDomainException.class)
    public String handleUnsupportedEmailDomain(UnsupportedEmailDomainException error)
    {
        return error.getMessage();
    }

    @ExceptionHandler(VerificationCodeRateLimitException.class)
    public ResponseEntity<String> handleRateLimit(VerificationCodeRateLimitException error)
    {
        return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).body(error.getMessage());
    }

    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    @ExceptionHandler(EmailDeliveryException.class)
    public String handleEmailDeliveryError(EmailDeliveryException error)
    {
        return error.getMessage();
    }

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(VerificationCodeException.class)
    public String handleVerificationCodeError(VerificationCodeException error)
    {
        return error.getMessage();
    }

    @ResponseStatus(HttpStatus.CONFLICT)
    @ExceptionHandler(EmailAlreadyRegisteredException.class)
    public String handleEmailAlreadyRegistered(EmailAlreadyRegisteredException error)
    {
        return error.getMessage();
    }

    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    @ExceptionHandler(RegistrationException.class)
    public String handleRegistrationError(RegistrationException error)
    {
        return error.getMessage();
    }

    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    @ExceptionHandler(InvalidCredentialsException.class)
    public String handleInvalidCredentials(InvalidCredentialsException error)
    {
        return error.getMessage();
    }

    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    @ExceptionHandler(LoginException.class)
    public String handleLoginError(LoginException error)
    {
        return error.getMessage();
    }
    //哦ki咯欸啊干休弄口头瓦利西鲁嘎哟
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    @ExceptionHandler(AuthenticationRequiredException.class)
    public String handleAuthenticationRequired(AuthenticationRequiredException error)
    {

        return "请先登录或登录已过期";
    }

    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    @ExceptionHandler(AgentExecutionException.class)
    public String handleAgentExecution(AgentExecutionException error)
    {
        return error.getMessage();

    }

    @ResponseStatus(HttpStatus.NOT_FOUND)
    @ExceptionHandler(AgentConversationNotFoundException.class)
    public String handleAgentConversationNotFound(AgentConversationNotFoundException error)
    {

        return "会话不存在";
    }

    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    @ExceptionHandler(AgentChatException.class)
    public String handleAgentChat(AgentChatException error)
    {

        return error.getMessage();
    }

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(HistoryValidationException.class)
    public String handleHistoryValidation(HistoryValidationException error)
    {
        return error.getMessage();

    }


    @ResponseStatus(HttpStatus.NOT_FOUND)
    @ExceptionHandler(HistoryNotFoundException.class)
    public String handleHistoryNotFound(HistoryNotFoundException error)
    {
        return "记录不存在";

    }

    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    @ExceptionHandler(HistoryOperationException.class)
    public String handleHistoryOperationError(HistoryOperationException error)
    {
        return error.getMessage();
    }

    @ResponseStatus(HttpStatus.CONFLICT)
    @ExceptionHandler(WrongQuestionAlreadyExistsException.class)
    public String handleWrongQuestionAlreadyExists(WrongQuestionAlreadyExistsException error)
    {
        return error.getMessage();
    }

    @ResponseStatus(HttpStatus.NOT_FOUND)
    @ExceptionHandler(WrongQuestionNotFoundException.class)
    public String handleWrongQuestionNotFound(WrongQuestionNotFoundException error)
    {
        return error.getMessage();
    }

    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    @ExceptionHandler(WrongQuestionOperationException.class)
    public String handleWrongQuestionOperation(WrongQuestionOperationException error)
    {
        return error.getMessage();
    }

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(WrongQuestionValidationException.class)
    public String handleWrongQuestionValidation(WrongQuestionValidationException error)
    {
        return error.getMessage();
    }

    @ResponseStatus(HttpStatus.CONFLICT)
    @ExceptionHandler(FavoriteQuestionAlreadyExistsException.class)
    public String handleFavoriteQuestionAlreadyExists(FavoriteQuestionAlreadyExistsException error)
    {
        return error.getMessage();
    }

    @ResponseStatus(HttpStatus.NOT_FOUND)
    @ExceptionHandler(FavoriteQuestionNotFoundException.class)
    public String handleFavoriteQuestionNotFound(FavoriteQuestionNotFoundException error)
    {
        return error.getMessage();
    }

    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    @ExceptionHandler(FavoriteQuestionOperationException.class)
    public String handleFavoriteQuestionOperation(FavoriteQuestionOperationException error)
    {
        return error.getMessage();
    }

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(QuestionBankValidationException.class)
    public String handleQuestionBankValidation(QuestionBankValidationException error)
    {
        return error.getMessage();
    }

    @ResponseStatus(HttpStatus.CONFLICT)
    @ExceptionHandler(QuestionBankConflictException.class)
    public String handleQuestionBankConflict(QuestionBankConflictException error)
    {
        return error.getMessage();
    }

    @ResponseStatus(HttpStatus.NOT_FOUND)
    @ExceptionHandler(QuestionBankNotFoundException.class)
    public String handleQuestionBankNotFound(QuestionBankNotFoundException error)
    {
        return error.getMessage();
    }

    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    @ExceptionHandler(QuestionBankOperationException.class)
    public String handleQuestionBankOperation(QuestionBankOperationException error)
    {
        return error.getMessage();
    }

    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    @ExceptionHandler(QuestionBankAiException.class)
    public String handleQuestionBankAi(QuestionBankAiException error)
    {
        return error.getMessage();
    }

}
