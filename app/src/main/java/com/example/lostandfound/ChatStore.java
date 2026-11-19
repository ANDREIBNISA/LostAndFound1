package com.example.lostandfound;

import java.util.ArrayList;
import java.util.List;

/**
 * The chats, kept in memory while the app is open. It is the stand-in for the database
 * (Firestore will replace it later): the chat list, the new-message screen and the
 * conversation screens all read and write here, so a message you send shows up everywhere.
 * It starts empty, and everything is forgotten when the app closes or you log out.
 * Messages are not sent to the other person's phone yet: that needs the database.
 */
final class ChatStore {

    /** One message in a conversation. mine = you sent it (right side), otherwise it is theirs (left side). */
    static final class Message {
        final boolean mine;
        final String text;

        Message(boolean mine, String text) {
            this.mine = mine;
            this.text = text;
        }
    }

    /** A conversation with one other person. The display name comes first, then the username. */
    static final class Chat {
        final String displayName;
        final String username;
        final List<Message> messages = new ArrayList<>();
        /** True after you block this person: you cannot send them messages until you unblock. */
        boolean blocked = false;

        Chat(String displayName, String username) {
            this.displayName = displayName;
            this.username = username;
        }

        /** The latest message is the one shown in the chat list. */
        String preview() {
            if (blocked) {
                return "You blocked this user";
            }
            if (messages.isEmpty()) {
                return "";
            }
            Message latest = messages.get(messages.size() - 1);
            String who = latest.mine ? "You" : displayName.split(" ")[0];
            return who + ": " + latest.text;
        }
    }

    /** The display name that goes with a username. There is no list of people yet, so it is the username itself. */
    static String displayNameOf(String username) {
        String name = username.trim();
        return name.startsWith("@") ? name.substring(1) : name;
    }

    /** The chats started while the app is open. It starts empty: there are no example chats. */
    private static final List<Chat> CHATS = new ArrayList<>();

    private ChatStore() {
    }

    /** Forget every chat, for example when someone logs out. */
    static void clear() {
        CHATS.clear();
    }

    /** All chats, the one with the newest message first. */
    static List<Chat> all() {
        return CHATS;
    }

    /** The chat with this username, or null. Capital letters and a leading @ do not matter. */
    static Chat find(String username) {
        String wanted = clean(username);
        for (Chat chat : CHATS) {
            if (clean(chat.username).equals(wanted)) {
                return chat;
            }
        }
        return null;
    }

    /**
     * The chat with this username. A new user has no chat yet, so one is made; we only know the
     * username of a new user, so it is also shown as the display name until they reply.
     */
    static Chat findOrCreate(String username) {
        Chat existing = find(username);
        if (existing != null) {
            return existing;
        }
        String name = username.trim();
        if (name.startsWith("@")) {
            name = name.substring(1);
        }
        Chat created = new Chat(displayNameOf(name), name);
        CHATS.add(0, created);
        return created;
    }

    /** Add a message from you and move that chat to the top of the list. */
    static void send(Chat chat, String text) {
        chat.messages.add(new Message(true, text));
        CHATS.remove(chat);
        CHATS.add(0, chat);
    }

    private static String clean(String username) {
        String name = username.trim().toLowerCase();
        return name.startsWith("@") ? name.substring(1) : name;
    }
}
