package tests;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import home.*;

/** Tests construction, boundary values, and validation of contact updates. */
public class ContactTest {
    private Contact contact;

    @BeforeEach
    void setUp() {
        contact = new Contact("ID1", "John", "Smith", "1234567890", "123 Main Street");
    }

    @Test
    void constructorStoresAllFields() {
        assertContact(contact, "ID1", "John", "Smith", "1234567890", "123 Main Street");
    }

    @Test
    void constructorAcceptsMaximumLengthsAndLeadingZeroPhone() {
        Contact maximum = new Contact("1234567890", "1234567890", "1234567890",
                "0123456789", "123456789012345678901234567890");
        assertContact(maximum, "1234567890", "1234567890", "1234567890",
                "0123456789", "123456789012345678901234567890");
    }

    @Test
    void constructorAcceptsShortValues() {
        Contact shortValues = new Contact("1", "A", "B", "0000000000", "C");
        assertContact(shortValues, "1", "A", "B", "0000000000", "C");
    }

    @Test
    void constructorAllowsEmptyTextBecauseNoMinimumLengthIsSpecified() {
        Contact emptyText = new Contact("", "", "", "0000000000", "");
        assertContact(emptyText, "", "", "", "0000000000", "");
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"12345678901"})
    void constructorRejectsInvalidId(String invalid) {
        assertThrows(IllegalArgumentException.class,
                () -> new Contact(invalid, "John", "Smith", "1234567890", "123 Main Street"));
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"12345678901"})
    void constructorRejectsInvalidFirstName(String invalid) {
        assertThrows(IllegalArgumentException.class,
                () -> new Contact("ID1", invalid, "Smith", "1234567890", "123 Main Street"));
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"12345678901"})
    void invalidFirstNameUpdateLeavesContactUnchanged(String invalid) {
        assertThrows(IllegalArgumentException.class, () -> contact.setFirstName(invalid));
        assertContact(contact, "ID1", "John", "Smith", "1234567890", "123 Main Street");
    }
    
    @Test
    void updatesFirstNameAtBoundaryWithoutChangingOtherFields() {
        contact.setFirstName("1234567890");
        assertContact(contact, "ID1", "1234567890", "Smith", "1234567890", "123 Main Street");
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"12345678901"})
    void constructorRejectsInvalidLastName(String invalid) {
        assertThrows(IllegalArgumentException.class,
                () -> new Contact("ID1", "John", invalid, "1234567890", "123 Main Street"));
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"12345678901"})
    void invalidLastNameUpdateLeavesContactUnchanged(String invalid) {
        assertThrows(IllegalArgumentException.class, () -> contact.setLastName(invalid));
        assertContact(contact, "ID1", "John", "Smith", "1234567890", "123 Main Street");
    }

    @Test
    void updatesLastNameAtBoundaryWithoutChangingOtherFields() {
        contact.setLastName("1234567890");
        assertContact(contact, "ID1", "John", "1234567890", "1234567890", "123 Main Street");
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "123456789", "12345678901", "12345abcde", "123-456789", "123 456789", "+123456789", "123456789\n", "１２３４５６７８９０"})
    void constructorRejectsInvalidPhone(String invalid) {
        assertThrows(IllegalArgumentException.class,
                () -> new Contact("ID1", "John", "Smith", invalid, "123 Main Street"));
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "123456789", "12345678901", "12345abcde", "123-456789", "123 456789", "+123456789", "123456789\n", "１２３４５６７８９０"})
    void invalidPhoneUpdateLeavesContactUnchanged(String invalid) {
        assertThrows(IllegalArgumentException.class, () -> contact.setPhone(invalid));
        assertContact(contact, "ID1", "John", "Smith", "1234567890", "123 Main Street");
    }

    @Test
    void updatesPhoneAtBoundaryWithoutChangingOtherFields() {
        contact.setPhone("0123456789");
        assertContact(contact, "ID1", "John", "Smith", "0123456789", "123 Main Street");
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"1234567890123456789012345678901"})
    void constructorRejectsInvalidAddress(String invalid) {
        assertThrows(IllegalArgumentException.class,
                () -> new Contact("ID1", "John", "Smith", "1234567890", invalid));
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"1234567890123456789012345678901"})
    void invalidAddressUpdateLeavesContactUnchanged(String invalid) {
        assertThrows(IllegalArgumentException.class, () -> contact.setAddress(invalid));
        assertContact(contact, "ID1", "John", "Smith", "1234567890", "123 Main Street");
    }

    @Test
    void updatesAddressAtBoundaryWithoutChangingOtherFields() {
        contact.setAddress("123456789012345678901234567890");
        assertContact(contact, "ID1", "John", "Smith", "1234567890", "123456789012345678901234567890");
    }

    @Test
    void idRemainsUnchangedAfterEveryUpdatableFieldChanges() {
        contact.setFirstName("Jane");
        contact.setLastName("Jones");
        contact.setPhone("9876543210");
        contact.setAddress("456 Oak Avenue");
        assertContact(contact, "ID1", "Jane", "Jones", "9876543210", "456 Oak Avenue");
    }

    private static void assertContact(Contact actual, String id, String firstName,
                                      String lastName, String phone, String address) {
        assertAll(
                () -> assertEquals(id, actual.getContactId()),
                () -> assertEquals(firstName, actual.getFirstName()),
                () -> assertEquals(lastName, actual.getLastName()),
                () -> assertEquals(phone, actual.getPhone()),
                () -> assertEquals(address, actual.getAddress()));
    }
}