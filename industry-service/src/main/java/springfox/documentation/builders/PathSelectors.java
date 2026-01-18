package springfox.documentation.builders;

/**
 * 空的PathSelectors类，用于避免NoClassDefFoundError
 */
public class PathSelectors {
    public static Object any() {
        return new Object();
    }
}
