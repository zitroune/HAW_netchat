package fachwert;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import service.JsonSerializable;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;

public interface IPayload extends JsonSerializable {}
