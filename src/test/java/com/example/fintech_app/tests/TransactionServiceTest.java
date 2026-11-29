package com.example.fintech_app.tests;


import com.example.fintech_app.DTO.TransactionResponseDTO;
import com.example.fintech_app.DTO.Transfer;
import com.example.fintech_app.Exceptions.InsufficientFundsException;
import com.example.fintech_app.Exceptions.UserNotFoundException;
import com.example.fintech_app.Repositories.IdempotencyRepository;
import com.example.fintech_app.Repositories.TransactionRepository;
import com.example.fintech_app.Repositories.TransactionsHRepository;
import com.example.fintech_app.Repositories.UserRepository;
import com.example.fintech_app.models.*;
import com.example.fintech_app.services.TransactionService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private TransactionRepository transactionRepository;
    @Mock
    private TransactionsHRepository transactionsHRepository;
    @Mock
    private IdempotencyRepository idempotencyRepository;
    @Mock
    private ObjectMapper mapper;

    @InjectMocks
    private TransactionService service;

    @Test
    @DisplayName("Успешный перевод")
    void transfer_Success() {

        User sender = new User();
        sender.setPhoneNumber("7 700 746 7794");
        sender.setId(1L);
        sender.setBalance(new BigDecimal("1000"));

        User receiver = new User();
        receiver.setPhoneNumber("7 754 747 3737");
        receiver.setId(2L);
        receiver.setBalance(new BigDecimal("600"));

        Transfer dto = new Transfer(receiver.getPhoneNumber(), new BigDecimal("200"));

        String senderEmail = "test@mail.com";

        when(userRepository.findByEmail(senderEmail)).thenReturn(Optional.of(sender));
        when(userRepository.findByPhoneNumber("7 754 747 3737")).thenReturn(Optional.of(receiver));
        when(userRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(sender));
        when(userRepository.findByIdForUpdate(2L)).thenReturn(Optional.of(receiver));

        when(transactionRepository.save(any(Transaction.class))).thenAnswer(inv -> inv.getArgument(0));

        TransactionResponseDTO result = service.transfer(senderEmail, dto,"");

        assertNotNull(result);

        assertEquals(0,new BigDecimal("800").compareTo(sender.getBalance()));
        assertEquals(0,new BigDecimal("800").compareTo(receiver.getBalance()));

        verify(transactionsHRepository).save(any(TransactionsHistory.class));
        verify(transactionRepository).save(any(Transaction.class));
        System.out.println("Успешный перевод");
    }

    @Test
    @DisplayName("Недостаточно средств для перевода")
    void transfer_InsufficientFunds() {
        User sender = new User();
       sender.setId(1L);
       sender.setPhoneNumber("7 700 746 7794");
       sender.setEmail("emilbejlinson@gmail.com");
       sender.setBalance(new BigDecimal(400));

        User receiver = new User();
        receiver.setId(2L);
        receiver.setPhoneNumber("7 707 746 7794");
        receiver.setBalance(new BigDecimal(600));

        Transfer dto = new Transfer(receiver.getPhoneNumber(),new BigDecimal(600));

        when(userRepository.findByEmail(sender.getEmail())).thenReturn(Optional.of(sender));

        when(userRepository.findByPhoneNumber(receiver.getPhoneNumber())).thenReturn(Optional.of(receiver));

        when(userRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(sender));
        when(userRepository.findByIdForUpdate(2L)).thenReturn(Optional.of(receiver));

        assertThrows(InsufficientFundsException.class,()-> service.transfer(sender.getEmail(),dto,""));
        assertEquals(new BigDecimal(400),sender.getBalance());
        verify(transactionRepository,never()).save(any(Transaction.class));
        System.out.println("Недостаточно средств для совершения перевода");
    }

    @Test
    @DisplayName("Пользователь не найден при переводе")
    void transfer_UserNotFound() {
        String senderEmail = "notfound@mail.com";
        Transfer dto = new Transfer("7 7700 746 7794", new BigDecimal("100"));

        when(userRepository.findByEmail(senderEmail)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> service.transfer(senderEmail, dto,"key"));

        verify(transactionRepository, never()).save(any(Transaction.class));
        System.out.println("Пользователь для совершения перевода не найден ");
    }

    @Test
    @DisplayName("Идемпотентность - возврат сохраненного ответа")
    void transfer_Idempotency_ReturnsSavedResponse() throws JsonProcessingException {
        String idempotencyKey = "test-key";
        String jsonResponse = "{\"senderId\":1,\"receiverId\":2,\"amount\":100,\"type\":\"TRANSFER\",\"timestamp\":\"2026-11-26T12:00:00\"}";

        IdempotencyRecord record = new IdempotencyRecord();
        record.setIdempotencyKey(idempotencyKey);
        record.setStatus(IdempotencyStatus.SUCCESS);
        record.setResponseBody(jsonResponse);
        when(mapper.readValue(anyString(),eq(TransactionResponseDTO.class))).thenReturn(new TransactionResponseDTO(1L,2L,new BigDecimal("100"),Type.TRANSFER, LocalDateTime.now()));

        when(idempotencyRepository.findByIdempotencyKey(idempotencyKey)).thenReturn(Optional.of(record));


        TransactionResponseDTO result = service.transfer("sender@mail.com", new Transfer("777", new BigDecimal("100")), idempotencyKey);


        assertNotNull(result);
        assertEquals(new BigDecimal("100"), result.amount());
        verify(userRepository, never()).findByEmail(anyString());
        verify(transactionRepository, never()).save(any(Transaction.class));
        System.out.println("Возврат сохраненного ответа");
    }
}