package org.materialu.launcher;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.List;

import org.junit.Test;

public class CategoriesTest {
    @Test
    public void defaultOrder() {
        List<String> keys = Categories.keys(Categories.ordered(Arrays.asList()));
        assertEquals("com", keys.get(0));
        assertEquals(Categories.ALL.length, keys.size());
    }

    @Test
    public void savedOrderComesFirst() {
        List<String> keys = Categories.keys(Categories.ordered(Arrays.asList("tools", "games")));
        assertEquals("tools", keys.get(0));
        assertEquals("games", keys.get(1));
        assertEquals("com", keys.get(2));
        assertEquals(Categories.ALL.length, keys.size());
    }

    @Test
    public void unknownAndDuplicateKeysAreIgnored() {
        List<String> keys = Categories.keys(Categories.ordered(Arrays.asList("zzz", "web", "web")));
        assertEquals("web", keys.get(0));
        assertTrue(!keys.contains("zzz"));
        assertEquals(Categories.ALL.length, keys.size());
    }
}
