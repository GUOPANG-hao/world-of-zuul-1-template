package cn.edu.whut.sept.zuul;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * {@link Player} 的单元测试：位置状态、负重规则、物件增删与负重上限提升。
 *
 * <p>负重规则是本项目最容易出错的部分，测试重点覆盖“刚好等于上限”和“略微超出上限”
 * 两个边界，以及吃掉魔法饼干之后上限变化对拾取结果的影响。</p>
 *
 * @author  Student
 * @version  1.0
 */
class PlayerTest
{
    private Room outside;
    private Player player;

    @BeforeEach
    void setUp()
    {
        outside = new Room("outside the main entrance of the university");
        player = new Player("Explorer", outside);
    }

    @Test
    @DisplayName("新建玩家应保存姓名、初始房间与默认负重上限")
    void shouldHoldBasicState()
    {
        assertEquals("Explorer", player.getName());
        assertSame(outside, player.getCurrentRoom());
        assertEquals(Player.DEFAULT_MAX_WEIGHT, player.getMaxWeight(), 1e-9);
        assertTrue(player.getItems().isEmpty());
    }

    @Test
    @DisplayName("切换房间应更新当前房间")
    void shouldUpdateCurrentRoom()
    {
        Room lab = new Room("in a computing lab");

        player.setCurrentRoom(lab);

        assertSame(lab, player.getCurrentRoom());
    }

    @Test
    @DisplayName("负重上限为负数时应拒绝创建")
    void shouldRejectNegativeMaxWeight()
    {
        assertThrows(IllegalArgumentException.class, () -> new Player("Explorer", outside, -1));
    }

    @Test
    @DisplayName("总重量未超上限时可以拾取物件")
    void shouldTakeItemWithinCapacity()
    {
        Item map = new Item("map", "a campus map", 0.2);

        assertTrue(player.takeItem(map));
        assertEquals(1, player.getItems().size());
        assertEquals(0.2, player.getTotalWeight(), 1e-9);
    }

    @Test
    @DisplayName("总重量超过上限时拾取失败且背包不变")
    void shouldRefuseItemOverCapacity()
    {
        Item stone = new Item("stone", "a heavy stone", 15.0);

        assertFalse(player.canCarry(stone));
        assertFalse(player.takeItem(stone));
        assertTrue(player.getItems().isEmpty());
    }

    @Test
    @DisplayName("总重量恰好等于负重上限时视为可以携带")
    void shouldAcceptItemExactlyAtCapacity()
    {
        player.takeItem(new Item("laptop", "a laptop", 2.5));
        Item notebook = new Item("notebook", "a thin notebook", 7.5);

        assertTrue(player.canCarry(notebook));
        assertTrue(player.takeItem(notebook));
        assertEquals(player.getMaxWeight(), player.getTotalWeight(), 1e-6);
    }

    @Test
    @DisplayName("轻微超出上限时应拒绝，验证浮点容差不放大判定")
    void shouldRefuseItemSlightlyOverCapacity()
    {
        Item heavy = new Item("heavy", "a heavy box", 10.001);

        assertFalse(player.canCarry(heavy));
    }

    @Test
    @DisplayName("空物件不可携带")
    void shouldNotCarryNull()
    {
        assertFalse(player.canCarry(null));
        assertFalse(player.takeItem(null));
    }

    @Test
    @DisplayName("提升负重上限后可以拾取原本过重的物件")
    void shouldTakeHeavierItemAfterEatingCookie()
    {
        Item stone = new Item("stone", "a heavy stone", 15.0);
        assertFalse(player.takeItem(stone));

        player.increaseMaxWeight(Item.MAGIC_COOKIE_BONUS);

        assertEquals(15.0, player.getMaxWeight(), 1e-9);
        assertTrue(player.takeItem(stone));
    }

    @Test
    @DisplayName("非正数的上限增量应被忽略")
    void shouldIgnoreNonPositiveIncrease()
    {
        player.increaseMaxWeight(-5);
        player.increaseMaxWeight(0);

        assertEquals(Player.DEFAULT_MAX_WEIGHT, player.getMaxWeight(), 1e-9);
    }

    @Test
    @DisplayName("按名称丢弃物件时应忽略大小写")
    void shouldDropItemByName()
    {
        player.takeItem(new Item("map", "a campus map", 0.2));

        Item dropped = player.dropItem("MAP");

        assertNotNull(dropped);
        assertEquals("map", dropped.getName());
        assertTrue(player.getItems().isEmpty());
        assertNull(player.dropItem("map"));
    }

    @Test
    @DisplayName("全部丢弃应返回被丢弃的物件并清空背包")
    void shouldDropAllItems()
    {
        player.takeItem(new Item("map", "a campus map", 0.2));
        player.takeItem(new Item("chalk", "a piece of chalk", 0.1));

        List<Item> dropped = player.dropAllItems();

        assertEquals(2, dropped.size());
        assertTrue(player.getItems().isEmpty());
        assertEquals(0.0, player.getTotalWeight(), 1e-9);
    }

    @Test
    @DisplayName("背包描述应包含总重量与负重上限")
    void shouldRenderItemString()
    {
        assertTrue(player.getItemString().contains("nothing"), player.getItemString());

        player.takeItem(new Item("map", "a campus map", 0.2));

        String text = player.getItemString();
        assertTrue(text.contains("map"), text);
        assertTrue(text.contains("0.2/10.0"), text);
    }
}
