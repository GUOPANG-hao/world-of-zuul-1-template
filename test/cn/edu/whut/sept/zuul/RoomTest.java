package cn.edu.whut.sept.zuul;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * {@link Room} 的单元测试：出口连接、物件增删查、描述文本与重量统计。
 *
 * @author  Student
 * @version  1.0
 */
class RoomTest
{
    private Room outside;
    private Room lab;

    @BeforeEach
    void setUp()
    {
        outside = new Room("outside the main entrance of the university");
        lab = new Room("in a computing lab");
        outside.setExit("south", lab);
        lab.setExit("north", outside);
    }

    @Test
    @DisplayName("出口设置后应能按方向查回同一个房间对象")
    void shouldReturnNeighbourByDirection()
    {
        assertSame(lab, outside.getExit("south"));
        assertSame(outside, lab.getExit("north"));
        assertNull(outside.getExit("up"));
    }

    @Test
    @DisplayName("出口描述应包含全部已设置的方向")
    void shouldRenderExitString()
    {
        outside.setExit("east", lab);

        String exits = outside.getExitString();

        assertTrue(exits.startsWith("Exits:"), exits);
        assertTrue(exits.contains("south"), exits);
        assertTrue(exits.contains("east"), exits);
    }

    @Test
    @DisplayName("物件按名称查找时应忽略大小写")
    void shouldFindItemIgnoringCase()
    {
        Item map = new Item("map", "a campus map", 0.2);
        outside.addItem(map);

        assertSame(map, outside.findItem("MAP"));
        assertTrue(outside.hasItem("map"));
        assertNull(outside.findItem("stone"));
        assertNull(outside.findItem(null));
    }

    @Test
    @DisplayName("按名称移除物件后房间中不再存在该物件")
    void shouldRemoveItemByName()
    {
        outside.addItem(new Item("map", "a campus map", 0.2));

        Item removed = outside.removeItem("map");

        assertNotNull(removed);
        assertEquals("map", removed.getName());
        assertFalse(outside.hasItem("map"));
        assertNull(outside.removeItem("map"));
    }

    @Test
    @DisplayName("空房间的物件描述应为 none，物件总重量为 0")
    void shouldDescribeEmptyRoom()
    {
        assertEquals("Items: none", outside.getItemString());
        assertEquals(0.0, outside.getTotalWeight(), 1e-9);
    }

    @Test
    @DisplayName("房间物件总重量应为各物件重量之和")
    void shouldSumItemWeight()
    {
        outside.addItem(new Item("map", "a campus map", 0.2));
        outside.addItem(new Item("stone", "a heavy stone", 15.0));

        assertEquals(15.2, outside.getTotalWeight(), 1e-9);
    }

    @Test
    @DisplayName("完整描述应包含场景、出口与物件三部分")
    void shouldRenderLongDescription()
    {
        outside.addItem(new Item("map", "a campus map", 0.2));

        String description = outside.getLongDescription();

        assertTrue(description.contains("You are outside the main entrance"), description);
        assertTrue(description.contains("Exits:"), description);
        assertTrue(description.contains("Items: map"), description);
    }

    @Test
    @DisplayName("物件的增删应改变房间物件数量")
    void shouldTrackItemCount()
    {
        assertEquals(0, outside.getItems().size());
        outside.addItem(new Item("map", "a campus map", 0.2));
        outside.addItem(new Item("stone", "a heavy stone", 15.0));
        assertEquals(2, outside.getItems().size());
        assertThrows(UnsupportedOperationException.class, () -> outside.getItems().clear());
    }
}
