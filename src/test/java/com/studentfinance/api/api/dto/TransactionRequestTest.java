package com.studentfinance.api.api.dto;

import com.studentfinance.api.dal.model.TransactionType;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

// Checks the validation rules (@NotNull, @Size...) written in TransactionRequest.
// Every test starts from a valid request and breaks only one field.
class TransactionRequestTest {
    // Attributes
    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    // Method validRequest()
    private TransactionRequest validRequest() {
        TransactionRequest request = new TransactionRequest();
        request.setAmount(new BigDecimal("12.50"));
        request.setType(TransactionType.EXPENSE);
        request.setCategory("Food");
        request.setDate(LocalDateTime.of(2026, 9, 23, 19, 30));
        request.setTitle("Supermarket");
        request.setDescription("Weekly shopping");
        return request;
    }

    // Method isValid()
    private boolean isValid(TransactionRequest request) { // True when the request breaks no rule
        return validator.validate(request).isEmpty();
    }

    // Unit Tests
    @Test
    void validRequestIsAccepted() {
        assertTrue(isValid(validRequest()));
    }

    @Test
    void titleIsOptional() {
        TransactionRequest request = validRequest();
        request.setTitle(null);
        assertTrue(isValid(request));
    }

    @Test
    void descriptionIsOptional() {
        TransactionRequest request = validRequest();
        request.setDescription(null);
        assertTrue(isValid(request));
    }

    @Test
    void amountIsRequired() {
        TransactionRequest request = validRequest();
        request.setAmount(null);
        assertFalse(isValid(request));
    }

    @Test
    void amountCannotBeNegative() {
        TransactionRequest request = validRequest();
        request.setAmount(new BigDecimal("-1"));
        assertFalse(isValid(request));
    }

    @Test
    void amountCannotBeOver9999_99() {
        TransactionRequest request = validRequest();
        request.setAmount(new BigDecimal("10000"));
        assertFalse(isValid(request));
    }

    @Test
    void amountCannotHaveMoreThanTwoDecimals() {
        TransactionRequest request = validRequest();
        request.setAmount(new BigDecimal("1.234"));
        assertFalse(isValid(request));
    }

    @Test
    void typeIsRequired() {
        TransactionRequest request = validRequest();
        request.setType(null);
        assertFalse(isValid(request));
    }

    @Test
    void categoryIsRequired() {
        TransactionRequest request = validRequest();
        request.setCategory(null);
        assertFalse(isValid(request));
    }

    @Test
    void categoryCannotBeBlank() {
        TransactionRequest request = validRequest();
        request.setCategory("   ");
        assertFalse(isValid(request));
    }

    @Test
    void categoryCannotBeLongerThan30() {
        TransactionRequest request = validRequest();
        request.setCategory("a".repeat(31));
        assertFalse(isValid(request));
    }

    @Test
    void categoryIsStripped() {
        TransactionRequest request = validRequest();
        request.setCategory("  Food  ");
        assertEquals("Food", request.getCategory());
    }

    @Test
    void dateIsRequired() {
        TransactionRequest request = validRequest();
        request.setDate(null);
        assertFalse(isValid(request));
    }

    @Test
    void titleCannotBeLongerThan50() {
        TransactionRequest request = validRequest();
        request.setTitle("a".repeat(51));
        assertFalse(isValid(request));
    }

    @Test
    void descriptionCannotBeLongerThan255() {
        TransactionRequest request = validRequest();
        request.setDescription("a".repeat(256));
        assertFalse(isValid(request));
    }
}
