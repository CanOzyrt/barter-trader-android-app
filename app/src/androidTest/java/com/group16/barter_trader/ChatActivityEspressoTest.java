package com.group16.barter_trader;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.isRoot;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.hamcrest.core.StringContains.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.contains;

import android.content.Intent;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.View;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.espresso.UiController;
import androidx.test.espresso.ViewAction;
import androidx.test.espresso.action.ViewActions;
import androidx.test.espresso.matcher.ViewMatchers;

import com.group16.barter_trader.chat.ChatActivity;
import com.group16.barter_trader.chat.IChatRepository;
import com.group16.barter_trader.chat.models.Chat;
import com.group16.barter_trader.chat.models.Message;

import org.hamcrest.Matcher;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;

@RunWith(MockitoJUnitRunner.class)
public class ChatActivityEspressoTest {
    private ActivityScenario<ChatActivity> scenario;
    private FirebaseAuthHelper auth;
    private FirebaseDBHelper db;
    private User otherUser, currentUser;
    private IChatRepository chatRepo;
    private Intent intent;

    // Test variables
    private String otherUserExpectedText1 = "I am the other user";
    private String otherUserExpectedText2 = "This is my first message";
    private String currentUserExpectedText1 = "I am current user";
    private String currentUserExpectedText2 = "This is my first reply";

    @Before
    public void setup(){
        auth = Mockito.mock(FirebaseAuthHelper.class);
        chatRepo = Mockito.mock(IChatRepository.class);
        db = Mockito.mock(FirebaseDBHelper.class);

        currentUser = new User("currentID", "current", "current@dal.ca");

        Mockito.when(auth.getUserId()).thenReturn(currentUser.getId());

        otherUser = new User("otherID", "other", "other@dal.ca");

        Mockito.doAnswer(ans -> {
            Consumer<User> consumer = ans.getArgument(1);
            String id = ans.getArgument(0);

            if(id.equals(currentUser.getId()))
                consumer.accept(currentUser);
            else if(id.equals(otherUser.getId()))
                consumer.accept(otherUser);

            return null;
        }).when(db).getUser(any(String.class), any());

        chatRepo = new MockChatRepo();

        ((TestApplication) ApplicationProvider.getApplicationContext()).setDBHelper(db);
        ((TestApplication) ApplicationProvider.getApplicationContext()).setAuthHelper(auth);
        ((TestApplication) ApplicationProvider.getApplicationContext()).setChatRepository(chatRepo);

        intent = new Intent(ApplicationProvider.getApplicationContext(), ChatActivity.class);
        Bundle bundle = new Bundle();
        bundle.putString(ChatActivity.OTHER_USER_ID, otherUser.getId());
        intent.putExtras(bundle);
    }

    @Test
    public void testChatEmpty(){
        MockChat chat = new MockChat();
        chat.setUserIds(Arrays.asList(otherUser.getId(),currentUser.getId()));
        chat.setMessages(Arrays.asList());

        ((MockChatRepo) ((TestApplication) ApplicationProvider.getApplicationContext()).getOrCreateChatRepository()).setChat(chat);

        scenario = ActivityScenario.launch(intent);

        onView(withId(R.id.startChatMessage)).check(matches(withText("Start your chat with " + otherUser.getName() + ".")));
    }

    @Test
    public void testExistingChat() {
        MockChat chat = new MockChat();
        chat.setUserIds(Arrays.asList(otherUser.getId(), currentUser.getId()));
        List<Message> messages = new ArrayList<>();
        messages.add(new Message(otherUserExpectedText1, otherUser.getId()));
        messages.add(new Message(otherUserExpectedText2, otherUser.getId()));
        messages.add(new Message(currentUserExpectedText1, currentUser.getId()));
        messages.add(new Message(currentUserExpectedText2, currentUser.getId()));
        chat.setMessages(messages);

        ((MockChatRepo) ((TestApplication) ApplicationProvider.getApplicationContext()).getOrCreateChatRepository()).setChat(chat);

        scenario = ActivityScenario.launch(intent);

        onView(ViewMatchers.withText(containsString(otherUserExpectedText1))).check(matches(ViewMatchers.isDisplayed()));
        onView(ViewMatchers.withText(containsString(otherUserExpectedText2))).check(matches(ViewMatchers.isDisplayed()));
        onView(ViewMatchers.withText(containsString(currentUserExpectedText1))).check(matches(ViewMatchers.isDisplayed()));
        onView(ViewMatchers.withText(containsString(currentUserExpectedText2))).check(matches(ViewMatchers.isDisplayed()));
    }

    @Test
    public void testSendingMessage() {
        MockChat chat = new MockChat();
        chat.setUserIds(Arrays.asList(otherUser.getId(), currentUser.getId()));

        List<Message> messages = new ArrayList<>();
        messages.add(new Message(otherUserExpectedText1, otherUser.getId()));

        chat.setMessages(messages);

        ((MockChatRepo) ((TestApplication) ApplicationProvider.getApplicationContext()).getOrCreateChatRepository()).setChat(chat);

        scenario = ActivityScenario.launch(intent);

        onView(ViewMatchers.withText(containsString(otherUserExpectedText1))).check(matches(ViewMatchers.isDisplayed()));

        onView(ViewMatchers.withId(R.id.messageTextBox)).perform(ViewActions.typeText(currentUserExpectedText1), closeSoftKeyboard());
        onView(ViewMatchers.withId(R.id.sendButton)).perform(ViewActions.click());

        onView(ViewMatchers.withText(containsString(currentUserExpectedText1))).check(matches(ViewMatchers.isDisplayed()));

        Message newMessage = new Message(otherUserExpectedText2, otherUser.getId());
        messages.add(newMessage);
        chat.setMessages(messages);

        ((MockChatRepo) ((TestApplication) ApplicationProvider.getApplicationContext()).getOrCreateChatRepository()).consumer.accept(chat);

        onView(ViewMatchers.withText(containsString(otherUserExpectedText2))).check(matches(ViewMatchers.isDisplayed()));
    }
}


// Mock classes
class MockChat extends Chat{
    private MockChatRepo chatRepo;

    public void setChatRepo(MockChatRepo chatRepo) {
        this.chatRepo = chatRepo;
    }

    @Override
    public void sendMessage(String senderUserId, String content) {
        Message message = new Message(content, senderUserId);
        messages.add(message);
        chatRepo.consumer.accept(this);
    }
}

class MockChatRepo implements IChatRepository{
    public Consumer<Chat> consumer;
    private MockChat chat;
    public MockChatRepo(){}

    public void setChat(MockChat chat) {
        this.chat = chat;
        chat.setChatRepo(this);
    }

    @Override
    public void getOrCreateChatBetween(String userId1, String userId2, Consumer<Chat> consumer) {
        this.consumer = consumer;
        consumer.accept(chat);
    }
}




