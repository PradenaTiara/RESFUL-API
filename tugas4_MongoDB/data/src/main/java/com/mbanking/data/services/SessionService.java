package com.mbanking.data.services;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Service;

@Service
public class SessionService {
    private final Set<String> loginSessions = ConcurrentHashMap.newKeySet();

    public boolean isLoggedIn(String username) {
        return loginSessions.contains(username);
    }

    public void login(String username) {
        loginSessions.add(username);
    }

    public void logout(String username) {
        loginSessions.remove(username);
    }
}
