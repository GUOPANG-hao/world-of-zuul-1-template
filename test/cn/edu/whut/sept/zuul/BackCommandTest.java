package cn.edu.whut.sept.zuul;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * {@link BackCommand} 的单元测试：单层回退、多层逐级回退、起点无法继续回退。
 *
 * @author  Student
 * @version  1.0
 */
class BackCommandTest
{
    private Game game;
    private BackCommand command;

    @BeforeEach
    void setUp()
    {
        game = new Game();
        command = new BackCommand();
    }

    @Test
    @DisplayName("移动到相邻房间后 back 应回到上一个房间")
    void shouldReturnToPreviousRoom()
    {
        Room outside = game.getRoom("outside");
        new GoCommand().execute(game, new Command("go", "east"));

        String output = ConsoleCapture.captureText(() -> command.execute(game, new Command("back", null)));

        assertSame(outside, game.getCurrentRoom());
        assertTrue(output.contains("You walk back the way you came."), output);
    }

    @Test
    @DisplayName("连续 back 应逐层回退到起点")
    void shouldBackTrackMultipleLevels()
    {
        Room outside = game.getRoom("outside");
        Room lab = game.getRoom("lab");
        Room office = game.getRoom("office");

        new GoCommand().execute(game, new Command("go", "south"));
        new GoCommand().execute(game, new Command("go", "east"));
        assertSame(office, game.getCurrentRoom());

        ConsoleCapture.captureText(() -> command.execute(game, new Command("back", null)));
        assertSame(lab, game.getCurrentRoom());

        ConsoleCapture.captureText(() -> command.execute(game, new Command("back", null)));
        assertSame(outside, game.getCurrentRoom());
    }

    @Test
    @DisplayName("在起点执行 back 应给出提示而不改变位置")
    void shouldReportNoWayBackAtStart()
    {
        Room outside = game.getRoom("outside");

        String output = ConsoleCapture.captureText(() -> command.execute(game, new Command("back", null)));

        assertSame(outside, game.getCurrentRoom());
        assertTrue(output.contains("already at the starting point"), output);
    }
}
