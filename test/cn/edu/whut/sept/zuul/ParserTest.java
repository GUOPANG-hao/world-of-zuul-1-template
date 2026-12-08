package cn.edu.whut.sept.zuul;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * {@link Parser} 的单元测试：只针对不依赖标准输入的 {@code parseLine} 方法，
 * 验证分词、大小写归一与非法命令识别。
 *
 * @author  Student
 * @version  1.0
 */
class ParserTest
{
    private Parser parser;

    @BeforeEach
    void setUp()
    {
        CommandRegistry registry = new CommandRegistry();
        registry.register("go", new GoCommand());
        registry.register("quit", new QuitCommand());
        parser = new Parser(registry.getCommandWords());
    }

    @Test
    @DisplayName("正常输入应切分出命令字与参数，且统一为小写")
    void shouldParseTwoWords()
    {
        Command command = parser.parseLine("  GO   East  ");

        assertEquals("go", command.getCommandWord());
        assertEquals("east", command.getSecondWord());
        assertFalse(command.isUnknown());
    }

    @Test
    @DisplayName("只有一个单词的命令不应带参数")
    void shouldParseSingleWord()
    {
        Command command = parser.parseLine("quit");

        assertEquals("quit", command.getCommandWord());
        assertNull(command.getSecondWord());
        assertFalse(command.hasSecondWord());
    }

    @Test
    @DisplayName("无法识别的命令应被标记为未知，但保留参数")
    void shouldMarkUnknownCommand()
    {
        Command command = parser.parseLine("dance wildly");

        assertTrue(command.isUnknown());
        assertNull(command.getCommandWord());
        assertEquals("wildly", command.getSecondWord());
    }

    @Test
    @DisplayName("空输入与 null 输入都应得到未知命令")
    void shouldHandleEmptyInput()
    {
        assertTrue(parser.parseLine("").isUnknown());
        assertTrue(parser.parseLine("     ").isUnknown());
        assertTrue(parser.parseLine(null).isUnknown());
    }
}
