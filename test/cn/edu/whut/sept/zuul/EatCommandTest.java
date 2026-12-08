package cn.edu.whut.sept.zuul;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * {@link EatCommand} 的单元测试：吃掉魔法饼干提升负重、普通物件不可食用、
 * 未携带物件与缺少参数的处理。
 *
 * @author  Student
 * @version  1.0
 */
class EatCommandTest
{
    private Game game;
    private EatCommand command;

    @BeforeEach
    void setUp()
    {
        game = new Game();
        command = new EatCommand();
        // 移动到大楼最深处的办公区，那里放着一块魔法饼干
        new GoCommand().execute(game, new Command("go", "south"));
        new GoCommand().execute(game, new Command("go", "east"));
    }

    @Test
    @DisplayName("吃掉魔法饼干后负重上限增加且饼干从背包移除")
    void shouldRaiseCapacityAfterEatingCookie()
    {
        new TakeCommand().execute(game, new Command("take", "cookie"));
        double before = game.getPlayer().getMaxWeight();

        String output = ConsoleCapture.captureText(() -> command.execute(game, new Command("eat", "cookie")));

        assertTrue(output.contains("carrying capacity grows"), output);
        assertEquals(before + Item.MAGIC_COOKIE_BONUS, game.getPlayer().getMaxWeight(), 1e-9);
        assertNull(game.getPlayer().findItem("cookie"));
    }

    @Test
    @DisplayName("普通物件不可食用，应从提示中体现")
    void shouldRefuseNonMagicItem()
    {
        new TakeCommand().execute(game, new Command("take", "stapler"));

        String output = ConsoleCapture.captureText(() -> command.execute(game, new Command("eat", "stapler")));

        assertTrue(output.contains("is not edible"), output);
        assertNotNull(game.getPlayer().findItem("stapler"));
    }

    @Test
    @DisplayName("未携带该物件时应给出提示")
    void shouldReportItemNotCarried()
    {
        String output = ConsoleCapture.captureText(() -> command.execute(game, new Command("eat", "cookie")));

        assertTrue(output.contains("You are not carrying cookie."), output);
    }

    @Test
    @DisplayName("缺少参数时应提示 Eat what")
    void shouldPromptWhenItemMissing()
    {
        String output = ConsoleCapture.captureText(() -> command.execute(game, new Command("eat", null)));

        assertTrue(output.contains("Eat what?"), output);
    }

    @Test
    @DisplayName("进食命令不会结束游戏")
    void shouldNotFinishGame()
    {
        new TakeCommand().execute(game, new Command("take", "cookie"));

        assertFalse(command.execute(game, new Command("eat", "cookie")));
    }
}
