package cn.edu.whut.sept.zuul;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * {@link ItemsCommand}、{@link LookCommand}、{@link HelpCommand} 与 {@link QuitCommand}
 * 的单元测试：这些命令的输出是玩家获取信息的唯一途径，因此重点断言输出内容是否完整。
 *
 * @author  Student
 * @version  1.0
 */
class InfoCommandTest
{
    private Game game;

    @BeforeEach
    void setUp()
    {
        game = new Game();
    }

    @Test
    @DisplayName("items 应同时列出房间物件与背包物件及重量")
    void shouldItemListBothSides()
    {
        new TakeCommand().execute(game, new Command("take", "map"));

        String output = ConsoleCapture.captureText(() -> new ItemsCommand().execute(game, new Command("items", null)));

        assertTrue(output.contains("Items in this room"), output);
        assertTrue(output.contains("stone (15.0 kg)"), output);
        assertTrue(output.contains("You are carrying"), output);
        assertTrue(output.contains("map (0.2 kg)"), output);
        assertTrue(output.contains("total 0.2/10.0 kg"), output);
    }

    @Test
    @DisplayName("空房间的 items 输出应显示 none")
    void shouldShowNoneForEmptyRoom()
    {
        new GoCommand().execute(game, new Command("go", "east"));
        new TakeCommand().execute(game, new Command("take", "chalk"));

        String output = ConsoleCapture.captureText(() -> new ItemsCommand().execute(game, new Command("items", null)));

        assertTrue(output.contains("none"), output);
    }

    @Test
    @DisplayName("look 应输出当前房间的场景、出口与物件")
    void shouldLookAround()
    {
        String output = ConsoleCapture.captureText(() -> new LookCommand().execute(game, new Command("look", null)));

        assertTrue(output.contains("You are outside the main entrance"), output);
        assertTrue(output.contains("Exits: east south west"), output);
        assertTrue(output.contains("Items: map stone"), output);
    }

    @Test
    @DisplayName("help 应列出全部注册命令")
    void shouldListAllCommands()
    {
        String output = ConsoleCapture.captureText(() -> new HelpCommand().execute(game, new Command("help", null)));

        assertTrue(output.contains("Your command words are:"), output);
        for (String word : new String[] {"help", "go", "look", "back", "take", "drop", "items", "eat", "quit"}) {
            assertTrue(output.contains(word), word + " 未出现在帮助信息中");
        }
    }

    @Test
    @DisplayName("quit 直接结束游戏，带多余参数时继续游戏")
    void shouldQuitOnlyWithoutArgument()
    {
        QuitCommand quit = new QuitCommand();

        assertTrue(quit.execute(game, new Command("quit", null)));

        String output = ConsoleCapture.captureText(() -> assertFalse(quit.execute(game, new Command("quit", "now"))));
        assertTrue(output.contains("Quit what?"), output);
    }
}
