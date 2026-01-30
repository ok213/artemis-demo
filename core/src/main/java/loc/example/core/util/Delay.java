package loc.example.core.util;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public final class Delay {

    private Delay() {
    }

    public static void bySeconds(long seconds) {
        try {
            Thread.sleep(seconds);
        } catch (Exception e) {
            log.error("Delay error!");
        }
    }

}
