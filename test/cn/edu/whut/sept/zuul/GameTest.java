package cn.edu.whut.sept.zuul;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * {@link Game} 的单元测试：验证地图构建的完整性、初始状态以及未知命令的容错。
 *
 * @author  Student
 * @version  1.0
 */
class GameTest
{
    private Game game;

    @BeforeEach
    void setUp()
    {
        game = new Game();
    }

    @Test
    @DisplayName("游戏开始时玩家应站在学校大门外")
    void shouldStartOutside()
    {
        assertNotNull(game.getPlayer());
        assertEquals("Explorer", game.getPlayer().getName());
        assertTrue(game.getCurrentRoom().getShortDescription().contains("outside the main entrance"));
    }

    @Test
    @DisplayName("地图应包含五个房间且出口双向连通")
    void shouldBuildConnectedMap()
    {
        Room outside = game.getRoom("outside");
        Room theater = game.getRoom("theater");
        Room pub = game.getRoom("pub");
        Room lab = game.getRoom("lab");
        Room office = game.getRoom("office");

        assertNotNull(outside);
        assertNotNull(theater);
        assertNotNull(pub);
        assertNotNull(lab);
        assertNotNull(office);

        assertSame(theater, outside.getExit("east"));
        assertSame(outside, theater.getExit("west"));
        assertSame(pub, outside.getExit("west"));
        assertSame(outside, pub.getExit("east"));
        assertSame(lab, outside.getExit("south"));
        assertSame(outside, lab.getExit("north"));
        assertSame(office, lab.getExit("east"));
        assertSame(lab, office.getExit("west"));
    }

    @Test
    @DisplayName("起点房间应放置地图与石头，办公区应放置魔法饼干")
    void shouldPlaceInitialItems()
    {
        assertTrue(game.getRoom("outside").hasItem("map"));
        assertTrue(game.getRoom("outside").hasItem("stone"));
        assertTrue(game.getRoom("office").hasItem("cookie"));
        assertTrue(game.getRoom("office").findItem("cookie").isMagic());
    }

    @Test
    @DisplayName("未知命令不应改变玩家位置")
    void shouldIgnoreUnknownCommand()
    {
        Room before = game.getCurrentRoom();

        String output = ConsoleCapture.captureText(
                () -> new LookCommand().execute(game, new Command(null, "fly")));

        assertTrue(output.contains("Exits:"), output);
        assertSame(before, game.getCurrentRoom());
    }

    @Test
    @DisplayName("按标识获取不存在的房间应返回 null")
    void shouldReturnNullForUnknownRoom()
    {
        org.junit.jupiter.api.Assertions.assertNull(game.getRoom("moon"));
    }
}
