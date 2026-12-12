package dev.znecby.stellar_evolution.recipe;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import org.junit.jupiter.api.Test;

class RecipeTableTest {
    @Test
    void firstMatchKeepsTableOrder() {
        RecipeTable<String> table = new RecipeTable<>(List.of("first", "second", "third"));

        assertEquals("second", table.firstMatch(entry -> entry.endsWith("cond")));
    }

    @Test
    void noMatchReturnsNull() {
        RecipeTable<String> table = new RecipeTable<>(List.of("a", "b"));

        assertNull(table.firstMatch(entry -> entry.equals("c")));
    }

    @Test
    void entriesKeepOrderAndAreUnmodifiable() {
        RecipeTable<String> table = new RecipeTable<>(List.of("a", "b", "c"));

        assertEquals(List.of("a", "b", "c"), table.entries());
        assertThrows(UnsupportedOperationException.class, () -> table.entries().add("d"));
    }
}
