package cn.edu.whut.sept.zuul;

/**
 * 程序入口类。
 *
 * <p>创建 {@link Game} 实例并调用 {@link Game#play()} 启动文本冒险游戏。
 * 把入口与游戏逻辑分离，便于在单元测试中直接构造 Game 对象而不启动主循环。</p>
 *
 * @author  Student
 * @version  2.0
 */
public class Main
{
    /**
     * 工具类构造函数，禁止外部实例化。
     */
    private Main()
    {
    }

    /**
     * 程序主方法。
     *
     * @param args 命令行参数，本程序不使用
     */
    public static void main(String[] args)
    {
        Game game = new Game();
        game.play();
    }
}
