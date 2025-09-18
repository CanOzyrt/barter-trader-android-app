package com.group16.barter_trader.user_list;

import com.group16.barter_trader.User;

import java.util.List;
import java.util.function.Consumer;

public interface IUserRepository {
    void getAllUsers(Consumer<List<User>> consumer);
}
