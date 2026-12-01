package coffeemanagement.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ThreadLocalRandom;

public final class CodeGenerator {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyMMddHHmmss");

    private CodeGenerator() {}

    public static String generate(String prefix) {
        int rand = ThreadLocalRandom.current().nextInt(100);
        return prefix + LocalDateTime.now().format(FMT) + String.format("%02d", rand);
    }
}
