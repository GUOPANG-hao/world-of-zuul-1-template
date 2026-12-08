package cn.edu.whut.sept.zuul;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * {@link Command} 的单元测试：命令字与参数的读取、非法命令与参数存在性判断。
 *
 * @author  Student
 * @version  1.0
 */
class CommandTest
{
    @Test
    @DisplayName("带参数的合法命令应能读回命令字与参数")
    void shouldExposeBothWords()
    {
        Command command = new Command("go", "east");

        assertEquals("go", command.getCommandWord());
        assertEquals("east", command.getSecondWord());
        assertFalse(command.isUnknown());
        assertTrue(command.hasSecondWord());
    }

    @Test
    @DisplayName("不带参数的合法命令 hasSecondWord 为 false")
    void shouldReportMissingSecondWord()
    {
        Command command = new Command("quit", null);

        assertEquals("quit", command.getCommandWord());
        assertNull(command.getSecondWord());
        assertFalse(command.hasSecondWord());
        assertFalse(command.isUnknown());
    }

    @Test
    @DisplayName("命令字为 null 时视为无法识别的命令，但参数仍被保留")
    void shouldMarkUnknownCommand()
    {
        Command command = new Command(null, "east");

        assertTrue(command.isUnknown());
        assertEquals("east", command.getSecondWord());
    }
}
