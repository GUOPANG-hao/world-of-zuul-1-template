package cn.edu.whut.sept.zuul;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * {@link Item} 的单元测试：验证属性保存、名称规范化、非法参数校验与魔法物件工厂。
 *
 * @author  Student
 * @version  1.0
 */
class ItemTest
{
    @Test
    @DisplayName("普通物件的属性应被正确保存，名称统一为小写")
    void shouldKeepBasicAttributes()
    {
        Item item = new Item("MAP", "a campus map", 0.5);

        assertEquals("map", item.getName());
        assertEquals("a campus map", item.getDescription());
        assertEquals(0.5, item.getWeight(), 1e-9);
        assertFalse(item.isMagic());
    }

    @Test
    @DisplayName("重量为负数时应拒绝创建")
    void shouldRejectNegativeWeight()
    {
        assertThrows(IllegalArgumentException.class, () -> new Item("stone", "a stone", -1));
    }

    @Test
    @DisplayName("名称为空白时应拒绝创建")
    void shouldRejectBlankName()
    {
        assertThrows(IllegalArgumentException.class, () -> new Item("   ", "no name", 1));
        assertThrows(IllegalArgumentException.class, () -> new Item(null, "no name", 1));
    }

    @Test
    @DisplayName("魔法饼干工厂应生成带 magic 标记的物件")
    void shouldCreateMagicCookie()
    {
        Item cookie = Item.createMagicCookie();

        assertEquals("cookie", cookie.getName());
        assertTrue(cookie.isMagic());
        assertEquals(0.2, cookie.getWeight(), 1e-9);
    }

    @Test
    @DisplayName("物件信息应包含名称、重量与描述")
    void shouldRenderInfo()
    {
        Item item = new Item("map", "a campus map", 0.2);

        String info = item.getInfo();

        assertTrue(info.contains("map"), info);
        assertTrue(info.contains("0.2 kg"), info);
        assertTrue(info.contains("a campus map"), info);
    }
}
