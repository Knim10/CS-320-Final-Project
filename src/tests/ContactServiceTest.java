package tests;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import home.*;

/** Tests ID-based operations, unique IDs, and validation through the service. */
public class ContactServiceTest {
    private ContactService service;

    @BeforeEach
    void setUp() {
        service = new ContactService();
        service.addContact(new Contact("ID1", "John", "Smith", "1234567890", "123 Main Street"));
        service.addContact(new Contact("ID2", "Mary", "Jones", "9876543210", "456 Oak Avenue"));
    }

    @Test
    void addsContactsWithDifferentIds() {
        assertFirstContactUnchanged();
        assertSecondContactUnchanged();
    }

    @Test
    void duplicateIdIsRejectedWithoutReplacingExistingContact() {
        Contact duplicate = new Contact(new String("ID1"), "Other", "Person",
                "1111111111", "Other Address");
        assertThrows(IllegalArgumentException.class, () -> service.addContact(duplicate));
        assertFirstContactUnchanged();
        assertSecondContactUnchanged();
    }

    @Test
    void addingSameContactTwiceIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> service.addContact(service.getContact("ID1")));
        assertFirstContactUnchanged();
    }

    @Test
    void nullContactIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> service.addContact(null));
        assertFirstContactUnchanged();
        assertSecondContactUnchanged();
    }

    @Test
    void deletionRemovesOnlySelectedContact() {
        service.deleteContact("ID1");
        assertThrows(IllegalArgumentException.class, () -> service.getContact("ID1"));
        assertSecondContactUnchanged();
    }

    @Test
    void deletedIdCanBeUsedAgain() {
        service.deleteContact("ID1");
        service.addContact(new Contact("ID1", "New", "Person", "0000000000", "New Address"));
        assertContact(service.getContact("ID1"), "ID1", "New", "Person", "0000000000", "New Address");
        assertSecondContactUnchanged();
    }

    @Test
    void serviceInstancesHaveIndependentStorage() {
        ContactService otherService = new ContactService();
        assertThrows(IllegalArgumentException.class, () -> otherService.getContact("ID1"));
        otherService.addContact(new Contact("ID1", "Other", "Person", "0000000000", "Other Address"));
        assertFirstContactUnchanged();
        assertEquals("Other", otherService.getContact("ID1").getFirstName());
    }
    
    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"MISSING"})
    void operationsRejectNullOrUnknownIdWithoutChangingContacts(String id) {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class, () -> service.getContact(id)),
                () -> assertThrows(IllegalArgumentException.class, () -> service.deleteContact(id)),
                () -> assertThrows(IllegalArgumentException.class, () -> service.updateFirstName(id, "Jane")),
                () -> assertThrows(IllegalArgumentException.class, () -> service.updateLastName(id, "Jones")),
                () -> assertThrows(IllegalArgumentException.class, () -> service.updatePhone(id, "0000000000")),
                () -> assertThrows(IllegalArgumentException.class, () -> service.updateAddress(id, "New Address")));
        assertFirstContactUnchanged();
        assertSecondContactUnchanged();
    }

    @Test
    void updatesFirstNameOnlyForSelectedId() {
        service.updateFirstName(new String("ID1"), "1234567890");
        assertContact(service.getContact("ID1"), "ID1", "1234567890", "Smith", "1234567890", "123 Main Street");
        assertSecondContactUnchanged();
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"12345678901"})
    void rejectsInvalidFirstNameWithoutChangingContacts(String invalid) {
        assertThrows(IllegalArgumentException.class,
                () -> service.updateFirstName("ID1", invalid));
        assertFirstContactUnchanged();
        assertSecondContactUnchanged();
    }

    @Test
    void updatesLastNameOnlyForSelectedId() {
        service.updateLastName(new String("ID1"), "1234567890");
        assertContact(service.getContact("ID1"), "ID1", "John", "1234567890", "1234567890", "123 Main Street");
        assertSecondContactUnchanged();
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"12345678901"})
    void rejectsInvalidLastNameWithoutChangingContacts(String invalid) {
        assertThrows(IllegalArgumentException.class,
                () -> service.updateLastName("ID1", invalid));
        assertFirstContactUnchanged();
        assertSecondContactUnchanged();
    }

    @Test
    void updatesPhoneOnlyForSelectedId() {
        service.updatePhone(new String("ID1"), "0123456789");
        assertContact(service.getContact("ID1"), "ID1", "John", "Smith", "0123456789", "123 Main Street");
        assertSecondContactUnchanged();
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "123456789", "12345678901", "12345abcde", "123-456789", "123 456789", "+123456789", "123456789\n", "１２３４５６７８９０"})
    void rejectsInvalidPhoneWithoutChangingContacts(String invalid) {
        assertThrows(IllegalArgumentException.class,
                () -> service.updatePhone("ID1", invalid));
        assertFirstContactUnchanged();
        assertSecondContactUnchanged();
    }

    @Test
    void updatesAddressOnlyForSelectedId() {
        service.updateAddress(new String("ID1"), "123456789012345678901234567890");
        assertContact(service.getContact("ID1"), "ID1", "John", "Smith", "1234567890", "123456789012345678901234567890");
        assertSecondContactUnchanged();
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"1234567890123456789012345678901"})
    void rejectsInvalidAddressWithoutChangingContacts(String invalid) {
        assertThrows(IllegalArgumentException.class,
                () -> service.updateAddress("ID1", invalid));
        assertFirstContactUnchanged();
        assertSecondContactUnchanged();
    }

    private void assertFirstContactUnchanged() {
        assertContact(service.getContact("ID1"), "ID1", "John", "Smith", "1234567890", "123 Main Street");
    }

    private void assertSecondContactUnchanged() {
        assertContact(service.getContact("ID2"), "ID2", "Mary", "Jones", "9876543210", "456 Oak Avenue");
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
