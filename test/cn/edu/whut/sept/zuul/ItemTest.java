package cn.edu.whut.sept.zuul;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 检查物品数据及重量边界。
 */
public class ItemTest
{
    @Test
    void storesItemInformation()
    {
        Item item = new Item("book", "一本编程书", 500);

        assertEquals("book", item.getName());
        assertEquals("一本编程书", item.getDescription());
        assertEquals(500, item.getWeight());
    }

    @Test
    void allowsZeroWeight()
    {
        Item item = new Item("note", "一张轻便纸条", 0);

        assertEquals(0, item.getWeight());
    }

    @Test
    void rejectsNegativeWeight()
    {
        assertThrows(IllegalArgumentException.class,
                () -> new Item("book", "一本编程书", -1));
    }
}