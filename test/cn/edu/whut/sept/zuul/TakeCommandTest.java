package cn.edu.whut.sept.zuul;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * {@link TakeCommand} 的单元测试：正常拾取、物件不存在、超出负重、缺少参数。
 *
 * @author  Student
 * @version  1.0
 */
class TakeCommandTest
{
    private Game game;
    private TakeCommand command;

    @BeforeEach
    void setUp()
    {
        game = new Game();
        command = new TakeCommand();
    }

    @Test
    @DisplayName("拾取成功后物件从房间转移到玩家背包")
    void shouldMoveItemFromRoomToPlayer()
    {
        String output = ConsoleCapture.captureText(() -> command.execute(game, new Command("take", "map")));

        assertTrue(output.contains("You take the map"), output);
        assertNull(game.getCurrentRoom().findItem("map"));
        assertNotNull(game.getPlayer().findItem("map"));
    }

    @Test
    @DisplayName("物件不存在时应提示 There is no")
    void shouldReportMissingItem()
    {
        String output = ConsoleCapture.captureText(() -> command.execute(game, new Command("take", "dragon")));

        assertTrue(output.contains("There is no dragon here."), output);
        assertTrue(game.getPlayer().getItems().isEmpty());
    }

    @Test
    @DisplayName("超过负重上限时拾取失败，物件仍留在房间内")
    void shouldRefuseOverweightItem()
    {
        String output = ConsoleCapture.captureText(() -> command.execute(game, new Command("take", "stone")));

        assertTrue(output.contains("too heavy"), output);
        assertNotNull(game.getCurrentRoom().findItem("stone"));
        assertNull(game.getPlayer().findItem("stone"));
    }

    @Test
    @DisplayName("吃掉魔法饼干后同样的石头就可以被拿走")
    void shouldTakeStoneAfterEatingCookie()
    {
        new GoCommand().execute(game, new Command("go", "south"));
        new GoCommand().execute(game, new Command("go", "east"));
        new TakeCommand().execute(game, new Command("take", "cookie"));
        new EatCommand().execute(game, new Command("eat", "cookie"));
        new BackCommand().execute(game, new Command("back", null));
        new BackCommand().execute(game, new Command("back", null));

        String output = ConsoleCapture.captureText(() -> command.execute(game, new Command("take", "stone")));

        assertTrue(output.contains("You take the stone"), output);
        assertNotNull(game.getPlayer().findItem("stone"));
    }

    @Test
    @DisplayName("缺少参数时应提示 Take what")
    void shouldPromptWhenItemMissing()
    {
        String output = ConsoleCapture.captureText(() -> command.execute(game, new Command("take", null)));

        assertTrue(output.contains("Take what?"), output);
    }
}
