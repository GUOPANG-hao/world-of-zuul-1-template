package cn.edu.whut.sept.zuul;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * 命令注册表，是命令模式中的“调用者—登记中心”。
 *
 * <p>注册表维护两张表：命令字到处理对象的映射，以及合法命令字集合。
 * 两者在 {@link #register(String, CommandHandler)} 中同时更新，避免出现
 * “解析器认识某个命令却没有对应处理逻辑”这类不一致。</p>
 *
 * <p>映射使用 {@link LinkedHashMap} 保证注册顺序稳定，帮助信息的输出顺序因此固定不变。</p>
 *
 * @author  Student
 * @version  2.0
 */
public class CommandRegistry
{
    private final Map<String, CommandHandler> handlers;
    private final CommandWords commandWords;

    /**
     * 创建一个空的命令注册表。
     */
    public CommandRegistry()
    {
        handlers = new LinkedHashMap<>();
        commandWords = new CommandWords();
    }

    /**
     * 注册一个命令。命令字会统一转为小写，重复注册同一命令字时以最后一次为准，
     * 这样在调试阶段替换某个命令的实现不会引起冲突。
     *
     * @param word 命令字
     * @param handler 该命令的处理对象
     * @throws IllegalArgumentException 命令字或处理对象为空时抛出
     */
    public void register(String word, CommandHandler handler)
    {
        if (word == null || word.trim().isEmpty()) {
            throw new IllegalArgumentException("command word must not be empty");
        }
        if (handler == null) {
            throw new IllegalArgumentException("command handler must not be null");
        }
        handlers.put(word.trim().toLowerCase(Locale.ROOT), handler);
        commandWords.add(word.trim());
    }

    /**
     * 按命令字查找处理对象。
     *
     * @param word 命令字，可以为 {@code null}
     * @return 对应的处理对象；未注册时返回 {@code null}
     */
    public CommandHandler getHandler(String word)
    {
        if (word == null) {
            return null;
        }
        return handlers.get(word.trim().toLowerCase(Locale.ROOT));
    }

    /**
     * 判断命令字是否已注册。
     *
     * @param word 命令字
     * @return 已注册返回 {@code true}
     */
    public boolean isRegistered(String word)
    {
        return getHandler(word) != null;
    }

    /**
     * 获取全部已注册的命令字，返回集合不可修改。
     *
     * @return 命令字集合
     */
    public Set<String> getRegisteredWords()
    {
        return java.util.Collections.unmodifiableSet(handlers.keySet());
    }

    /**
     * 获取供解析器使用的合法命令字集合。
     *
     * @return 合法命令字集合
     */
    public CommandWords getCommandWords()
    {
        return commandWords;
    }
}
