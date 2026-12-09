package com.epam.jmp.task6.serialization;

import com.epam.jmp.task6.serialization.model.BankCard;
import com.epam.jmp.task6.serialization.model.CreditBankCard;
import com.epam.jmp.task6.serialization.model.DebitBankCard;
import com.epam.jmp.task6.serialization.model.Subscription;
import com.epam.jmp.task6.serialization.model.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ObjectStreamClass;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

class SerializationTest {
    @TempDir
    Path temporaryDirectory;

    @Test
    void serializesAndRestoresDifferentHierarchyInstances() throws Exception {
        User user = new User("Ada", "Lovelace", LocalDate.of(1815, 12, 10));
        List<Object> values = List.of(
                user,
                new BankCard("CARD-01", user),
                new CreditBankCard(user),
                new DebitBankCard(user),
                new Subscription("CARD-01", LocalDate.of(2026, 1, 1)));
        Path file = temporaryDirectory.resolve("objects.bin");

        SerializationDemo.write(file, values.stream()
                .map(value -> (java.io.Serializable) value)
                .toList());
        List<Object> restored = SerializationDemo.read(file);

        assertEquals(5, restored.size());
        assertEquals(user, restored.get(0));
        BankCard baseCard = assertInstanceOf(BankCard.class, restored.get(1));
        assertEquals(user, baseCard.getUser());
        assertEquals("CARD-01", baseCard.getNumber());
        assertInstanceOf(CreditBankCard.class, restored.get(2));
        assertInstanceOf(DebitBankCard.class, restored.get(3));
        Subscription subscription = assertInstanceOf(Subscription.class, restored.get(4));
        assertEquals(LocalDate.of(2026, 1, 1), subscription.getStartDate());
    }

    @Test
    void serializableHierarchyContainsNoNumericInstanceFields() {
        for (Class<?> type : List.of(User.class, BankCard.class, CreditBankCard.class,
                DebitBankCard.class, Subscription.class)) {
            ObjectStreamClass descriptor = ObjectStreamClass.lookup(type);
            assertFalse(List.of(descriptor.getFields()).stream()
                    .anyMatch(field -> field.getType().isPrimitive()
                            && field.getType() != boolean.class && field.getType() != char.class));
        }
    }
}
