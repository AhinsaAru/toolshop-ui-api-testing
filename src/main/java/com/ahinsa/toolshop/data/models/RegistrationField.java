package com.ahinsa.toolshop.data.models;

/**
 * The 12 fields of the registration form (all required on the live site).
 * Test data names a field with this enum; only RegisterPage knows how to locate it.
 */
public enum RegistrationField {
    FIRST_NAME,
    LAST_NAME,
    DATE_OF_BIRTH,
    COUNTRY,
    POSTAL_CODE,
    HOUSE_NUMBER,
    STREET,
    CITY,
    STATE,
    PHONE,
    EMAIL,
    PASSWORD
}
