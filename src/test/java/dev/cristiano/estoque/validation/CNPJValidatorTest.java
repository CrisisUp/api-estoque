package dev.cristiano.estoque.validation;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class CNPJValidatorTest {

    private final CNPJValidator validator = new CNPJValidator();

    @Test
    void shouldAcceptValidCNPJ() {
        assertTrue(validator.isValid("11222333000181", null));
    }

    @Test
    void shouldAcceptValidCNPJWithFormatting() {
        assertTrue(validator.isValid("11.222.333/0001-81", null));
    }

    @Test
    void shouldAcceptAnotherValidCNPJ() {
        assertTrue(validator.isValid("44556393101549", null));
    }

    @Test
    void shouldRejectNull() {
        assertFalse(validator.isValid(null, null));
    }

    @Test
    void shouldRejectEmptyString() {
        assertFalse(validator.isValid("", null));
    }

    @Test
    void shouldRejectLessThan14Digits() {
        assertFalse(validator.isValid("1122233300018", null));
    }

    @Test
    void shouldRejectMoreThan14Digits() {
        assertFalse(validator.isValid("112223330001819", null));
    }

    @Test
    void shouldRejectAllSameDigits() {
        assertFalse(validator.isValid("00000000000000", null));
        assertFalse(validator.isValid("11111111111111", null));
        assertFalse(validator.isValid("99999999999999", null));
    }

    @Test
    void shouldRejectInvalidCheckDigits() {
        assertFalse(validator.isValid("11222333000182", null));
    }

    @Test
    void shouldRejectInvalidCheckDigitsWithFormatting() {
        assertFalse(validator.isValid("11.222.333/0001-82", null));
    }

    @Test
    void shouldRejectRandomString() {
        assertFalse(validator.isValid("abcdefghijklmn", null));
    }

    @Test
    void shouldRejectLettersInCNPJ() {
        assertFalse(validator.isValid("11.222.333/0001-ab", null));
    }

    @Test
    void shouldAcceptValidCNPJFromRealCompany() {
        assertTrue(validator.isValid("98804267987143", null));
    }
}