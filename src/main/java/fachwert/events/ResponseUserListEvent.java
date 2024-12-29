package fachwert.events;

import material.User;

import java.util.List;

public record ResponseUserListEvent(List<User> users) implements IEvent {
}
