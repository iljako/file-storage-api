package com.ilja.filestorage.dao;

import com.ilja.filestorage.model.Event;

public class EventDAO extends GenericDAO<Event> {
    public EventDAO() {
        super(Event.class);
    }
}