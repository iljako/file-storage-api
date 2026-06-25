package com.ilja.filestorage.dao;

import com.ilja.filestorage.model.User;

public class UserDAO extends GenericDAO<User> {
    public UserDAO() {
        super(User.class);
    }
}