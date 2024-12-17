package werkzeug;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.IOException;
import java.nio.channels.Selector;

@Configuration
public class SelectorConfig {
    @Bean
    public Selector selector() throws IOException {
        return Selector.open();
    }
}
