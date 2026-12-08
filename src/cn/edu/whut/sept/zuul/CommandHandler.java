package cn.edu.whut.sept.zuul;

/**
 * 命令处理接口，是命令模式中的“抽象命令”角色。
 *
 * <p>每一种游戏命令都对应一个实现类，类中只包含该命令自身的执行逻辑。
 * 游戏主循环不再使用 if-else 链判断命令类型，而是通过
 * {@link CommandRegistry} 依据命令字查到对应的处理对象并调用
 * {@link #execute(Game, Command)}，从而满足“对扩展开放、对修改关闭”的开闭原则：
 * 新增命令时只需新增一个实现类并在 {@link Game#registerCommands()} 中注册，
 * 不必改动已有的任何处理逻辑。</p>
 *
 * @author  Student
 * @version  2.0
 */
public interface CommandHandler
{
    /**
     * 执行该命令。
     *
     * @param game 游戏上下文，提供玩家、当前房间等状态与状态变更入口
     * @param command 本次待执行的命令，包含命令字与可选参数
     * @return 若该命令要求结束游戏则返回 {@code true}，否则返回 {@code false}
     */
    boolean execute(Game game, Command command);
}
