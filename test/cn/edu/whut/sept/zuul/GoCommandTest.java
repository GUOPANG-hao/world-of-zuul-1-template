package cn.edu.whut.sept.zuul;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * {@link GoCommand} 的单元测试：正常移动、缺少参数、方向不存在三类场景。
 *
 * @author  Student
 * @version  1.0
 */
class GoCommandTest
{
    private Game game;
    private GoCommand command;

    @BeforeEach
    void setUp()
    {
        game = new Game();
        command = new GoCommand();
    }

    @Test
    @DisplayName("向存在出口的方向移动应到达目标房间并打印其描述")
    void shouldMoveToNeighbourRoom()
    {
        Room theater = game.getRoom("theater");

        String output = ConsoleCapture.captureText(() -> command.execute(game, new Command("go", "east")));

        assertSame(theater, game.getCurrentRoom());
        assertTrue(output.contains("in a lecture theater"), output);
        assertTrue(output.contains("Exits: west"), output);
    }

    @Test
    @DisplayName("缺少方向参数时应提示 Go where 且位置不变")
    void shouldPromptWhenDirectionMissing()
    {
        Room before = game.getCurrentRoom();

        String output = ConsoleCapture.captureText(() -> command.execute(game, new Command("go", null)));

        assertTrue(output.contains("Go where?"), output);
        assertSame(before, game.getCurrentRoom());
    }

    @Test
    @DisplayName("该方向没有出口时应提示 There is no door 且位置不变")
    void shouldRejectMissingExit()
    {
        Room before = game.getCurrentRoom();

        String output = ConsoleCapture.captureText(() -> command.execute(game, new Command("go", "north")));

        assertTrue(output.contains("There is no door!"), output);
        assertSame(before, game.getCurrentRoom());
    }

    @Test
    @DisplayName("移动命令不会结束游戏")
    void shouldNotFinishGame()
    {
        boolean finished = command.execute(game, new Command("go", "east"));

        assertFalse(finished);
    }
}
