import com.fasterxml.jackson.databind.ObjectMapper;
import fachwert.Message;
import org.junit.jupiter.api.Test;

public class MessageTest {
    @Test
    public void testMessageByteStreamConstructor() {
        ObjectMapper objectMapper = new ObjectMapper();
        Message message = new Message();
    }
}
