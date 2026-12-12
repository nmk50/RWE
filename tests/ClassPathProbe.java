import java.net.URL;
import java.security.CodeSource;

/** 打印类实际来自哪个目录或 jar，用来确认脚本加载到了预期的版本。 */
public final class ClassPathProbe {
    public static void main(String[] args) {
        for (String name : args) {
            try {
                Class<?> type = Class.forName(name, false, ClassPathProbe.class.getClassLoader());
                CodeSource source = type.getProtectionDomain().getCodeSource();
                URL location = source == null ? null : source.getLocation();
                System.out.println(name + "=" + (location == null ? "<unknown>" : location));
            } catch (Throwable error) {
                System.out.println(name + "=<error:" + error.getClass().getSimpleName() + ">");
            }
        }
    }
}
