package werkzeug;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import fachwert.Header;
import fachwert.IMessage;
import fachwert.IPayload;
import fachwert.Message;

public class MessageFactory {

    private static final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * Erstellt eine neue Message mit Header und Payload.
     *
     * @param header  Der Header der Nachricht.
     * @param payload Der Payload der Nachricht.
     * @return Eine neue Instanz von Message.
     */
    public static Message createMessage(Header header, IPayload payload) {
        return new Message(header, payload);
    }

    /**
     * Deserialisiert eine JSON-String-Repräsentation in eine Message-Instanz.
     *
     * @param json Der JSON-String der Nachricht.
     * @return Eine Instanz von Message.
     * @throws JsonProcessingException Wenn die Deserialisierung fehlschlägt.
     */
    public static Message fromJson(String json) throws JsonProcessingException {
        return Message.deserializeJson(json);
    }

    /**
     * Serialisiert eine Message-Instanz in einen JSON-String.
     *
     * @param message Die Nachricht, die serialisiert werden soll.
     * @return Ein JSON-String der Nachricht.
     * @throws JsonProcessingException Wenn die Serialisierung fehlschlägt.
     */
    public static String toJson(IMessage message) throws JsonProcessingException {
        return objectMapper.writeValueAsString(message);
    }
}