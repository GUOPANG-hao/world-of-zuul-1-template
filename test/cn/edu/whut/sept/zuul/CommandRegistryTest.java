package cn.edu.whut.sept.zuul;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * {@link CommandRegistry} 与 {@link CommandWords} 的单元测试：
 * 验证“命令字表”与“处理对象映射”始终同步，以及重复注册与非法注册的行为。
 *
 * @author  Student
 * @version  1.0
 */
class CommandRegistryTest
{
    private CommandRegistry registry;

    @BeforeEach
    void setUp()
    {
        registry = new CommandRegistry();
    }

    @Test
    @DisplayName("注册后应能按命令字查到同一个处理对象，且命令字进入合法命令字表")
    void shouldRegisterHandler()
    {
        CommandHandler handler = new GoCommand();

        registry.register("go", handler);

        assertSame(handler, registry.getHandler("go"));
        assertTrue(registry.isRegistered("go"));
        assertTrue(registry.getCommandWords().isCommand("go"));
    }

    @Test
    @DisplayName("命令字查找应忽略大小写")
    void shouldIgnoreCaseWhenLookingUp()
    {
        registry.register("GO", new GoCommand());

        assertTrue(registry.isRegistered("go"));
        assertTrue(registry.isRegistered("Go"));
        assertTrue(registry.getCommandWords().isCommand("GO"));
    }

    @Test
    @DisplayName("未注册的命令字应查不到处理对象")
    void shouldReturnNullForUnknownWord()
    {
        assertFalse(registry.isRegistered("dance"));
        org.junit.jupiter.api.Assertions.assertNull(registry.getHandler("dance"));
        org.junit.jupiter.api.Assertions.assertNull(registry.getHandler(null));
    }

    @Test
    @DisplayName("命令字或处理对象为空时应拒绝注册")
    void shouldRejectInvalidRegistration()
    {
        assertThrows(IllegalArgumentException.class, () -> registry.register("  ", new GoCommand()));
        assertThrows(IllegalArgumentException.class, () -> registry.register(null, new GoCommand()));
        assertThrows(IllegalArgumentException.class, () -> registry.register("go", null));
    }

    @Test
    @DisplayName("同一命令字重复注册时以最后一次为准，且命令字表不重复")
    void shouldReplaceExistingHandler()
    {
        CommandHandler first = new GoCommand();
        CommandHandler second = new LookCommand();

        registry.register("go", first);
        registry.register("go", second);

        assertSame(second, registry.getHandler("go"));
        assertEquals(1, registry.getRegisteredWords().size());
        assertEquals(1, registry.getCommandWords().getValidCommands().size());
    }

    @Test
    @DisplayName("命令字表应能输出全部命令，并在标准输出中体现")
    void shouldShowAllCommandWords()
    {
        registry.register("go", new GoCommand());
        registry.register("quit", new QuitCommand());

        String output = ConsoleCapture.captureText(() -> registry.getCommandWords().showAll());

        assertTrue(output.contains("go"), output);
        assertTrue(output.contains("quit"), output);
    }
}
