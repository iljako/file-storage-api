package com.ilja.filestorage.service;

import com.ilja.filestorage.dto.EventDTO;
import com.ilja.filestorage.model.Event;
import com.ilja.filestorage.model.File;
import com.ilja.filestorage.model.User;
import com.ilja.filestorage.repository.EventRepository;
import com.ilja.filestorage.repository.FileRepository;
import com.ilja.filestorage.repository.UserRepository;
import com.ilja.filestorage.repository.hibernate.HibernateEventRepositoryImpl;
import com.ilja.filestorage.repository.hibernate.HibernateFileRepositoryImpl;
import com.ilja.filestorage.repository.hibernate.HibernateUserRepositoryImpl;

import java.util.List;
import java.util.stream.Collectors;

public class EventService {
    private final EventRepository eventRepository = new HibernateEventRepositoryImpl();
    private final UserRepository userRepository = new HibernateUserRepositoryImpl();
    private final FileRepository fileRepository = new HibernateFileRepositoryImpl();

    public List<EventDTO> findAll() {
        return eventRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public EventDTO findById(Integer id) {
        return eventRepository.findById(id)
                .map(this::convertToDTO)
                .orElse(null);
    }

    public EventDTO save(EventDTO eventDTO) {
        if (eventDTO.getUserId() == null) {
            throw new IllegalArgumentException("userId обязателен");
        }
        if (eventDTO.getFileId() == null) {
            throw new IllegalArgumentException("fileId обязателен");
        }

        User user = userRepository.findById(eventDTO.getUserId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Пользователь с id=" + eventDTO.getUserId() + " не найден"));

        File file = fileRepository.findById(eventDTO.getFileId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Файл с id=" + eventDTO.getFileId() + " не найден"));

        Event event = new Event();
        event.setUser(user);
        event.setFile(file);

        Event savedEvent = eventRepository.save(event);
        return convertToDTO(savedEvent);
    }

    public EventDTO update(Integer id, EventDTO eventDTO) {
        Event existingEvent = eventRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Событие с id=" + id + " не найдено"));

        if (eventDTO.getUserId() != null) {
            User user = userRepository.findById(eventDTO.getUserId())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Пользователь с id=" + eventDTO.getUserId() + " не найден"));
            existingEvent.setUser(user);
        }

        if (eventDTO.getFileId() != null) {
            File file = fileRepository.findById(eventDTO.getFileId())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Файл с id=" + eventDTO.getFileId() + " не найден"));
            existingEvent.setFile(file);
        }

        Event updatedEvent = eventRepository.save(existingEvent);
        return convertToDTO(updatedEvent);
    }

    public void delete(Integer id) {
        eventRepository.deleteById(id);
    }

    private EventDTO convertToDTO(Event event) {
        Integer userId = event.getUser() != null ? event.getUser().getId() : null;
        Integer fileId = event.getFile() != null ? event.getFile().getId() : null;
        return new EventDTO(event.getId(), userId, fileId);
    }
}