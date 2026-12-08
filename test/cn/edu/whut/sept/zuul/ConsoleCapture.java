package cn.edu.whut.sept.zuul;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

/**
 * 测试辅助类：临时接管标准输出，用于断言命令处理类打印的提示信息。
 *
 * <p>命令处理类按设计会直接向终端输出提示，测试时把 {@code System.out}
 * 替换为内存缓冲流，执行完动作后再从缓冲区读取文本，并在结束后恢复原始输出流。</p>
 *
 * @author  Student
 * @version  1.0
 */
final class ConsoleCapture
{
    private ConsoleCapture()
    {
    }

    /**
     * 执行一段动作并返回其在执行期间产生到标准输出的全部文本。
     *
     * @param action 待执行的动作，通常是某个命令处理类的 execute 调用
     * @return 捕获到的输出文本
     */
    static String captureText(Runnable action)
    {
        PrintStream original = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        try {
            System.setOut(new PrintStream(buffer, true, StandardCharsets.UTF_8));
            action.run();
        } finally {
            System.setOut(original);
        }
        return buffer.toString(StandardCharsets.UTF_8);
    }
}
