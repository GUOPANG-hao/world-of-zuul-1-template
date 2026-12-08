package cn.edu.whut.sept.zuul;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * {@link DropCommand} 的单元测试：单件丢弃、全部丢弃、未携带物件与缺少参数。
 *
 * @author  Student
 * @version  1.0
 */
class DropCommandTest
{
    private Game game;
    private DropCommand command;

    @BeforeEach
    void setUp()
    {
        game = new Game();
        command = new DropCommand();
        new TakeCommand().execute(game, new Command("take", "map"));
    }

    @Test
    @DisplayName("丢弃指定物件后物件回到当前房间")
    void shouldReturnItemToRoom()
    {
        String output = ConsoleCapture.captureText(() -> command.execute(game, new Command("drop", "map")));

        assertTrue(output.contains("You drop the map"), output);
        assertNull(game.getPlayer().findItem("map"));
        assertNotNull(game.getCurrentRoom().findItem("map"));
    }

    @Test
    @DisplayName("drop all 应清空背包并把物件全部放回房间")
    void shouldDropAllItems()
    {
        String output = ConsoleCapture.captureText(() -> command.execute(game, new Command("drop", "all")));

        assertTrue(output.contains("You drop everything"), output);
        assertTrue(game.getPlayer().getItems().isEmpty());
        assertEquals(2, game.getCurrentRoom().getItems().size());
        assertNotNull(game.getCurrentRoom().findItem("map"));
        assertNotNull(game.getCurrentRoom().findItem("stone"));
    }

    @Test
    @DisplayName("未携带该物件时应提示，房间状态不变")
    void shouldReportItemNotCarried()
    {
        String output = ConsoleCapture.captureText(() -> command.execute(game, new Command("drop", "beer")));

        assertTrue(output.contains("You are not carrying beer."), output);
        assertEquals(1, game.getCurrentRoom().getItems().size());
    }

    @Test
    @DisplayName("空背包执行 drop all 应提示未携带任何物件")
    void shouldReportEmptyBackpack()
    {
        new DropCommand().execute(game, new Command("drop", "map"));

        String output = ConsoleCapture.captureText(() -> command.execute(game, new Command("drop", "all")));

        assertTrue(output.contains("You are not carrying anything."), output);
    }

    @Test
    @DisplayName("缺少参数时应提示 Drop what")
    void shouldPromptWhenItemMissing()
    {
        String output = ConsoleCapture.captureText(() -> command.execute(game, new Command("drop", null)));

        assertTrue(output.contains("Drop what?"), output);
    }
}
