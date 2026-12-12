package com.ahinsa.toolshop.data.models;

/**
 * All values typed into the registration form. Immutable: with() returns a copy with one field
 * changed, so a negative test starts from valid data and breaks exactly one field.
 */
public record RegistrationForm(
        String firstName,
        String lastName,
        String dateOfBirth,
        String countryCode,
        String postalCode,
        String houseNumber,
        String street,
        String city,
        String state,
        String phone,
        String email,
        String password) {

    public String valueOf(RegistrationField field) {
        return switch (field) {
            case FIRST_NAME -> firstName;
            case LAST_NAME -> lastName;
            case DATE_OF_BIRTH -> dateOfBirth;
            case COUNTRY -> countryCode;
            case POSTAL_CODE -> postalCode;
            case HOUSE_NUMBER -> houseNumber;
            case STREET -> street;
            case CITY -> city;
            case STATE -> state;
            case PHONE -> phone;
            case EMAIL -> email;
            case PASSWORD -> password;
        };
    }

    /** A copy with one field replaced; an empty value means the field is left blank. */
    public RegistrationForm with(RegistrationField field, String value) {
        return new RegistrationForm(
                field == RegistrationField.FIRST_NAME ? value : firstName,
                field == RegistrationField.LAST_NAME ? value : lastName,
                field == RegistrationField.DATE_OF_BIRTH ? value : dateOfBirth,
                field == RegistrationField.COUNTRY ? value : countryCode,
                field == RegistrationField.POSTAL_CODE ? value : postalCode,
                field == RegistrationField.HOUSE_NUMBER ? value : houseNumber,
                field == RegistrationField.STREET ? value : street,
                field == RegistrationField.CITY ? value : city,
                field == RegistrationField.STATE ? value : state,
                field == RegistrationField.PHONE ? value : phone,
                field == RegistrationField.EMAIL ? value : email,
                field == RegistrationField.PASSWORD ? value : password);
    }
}
