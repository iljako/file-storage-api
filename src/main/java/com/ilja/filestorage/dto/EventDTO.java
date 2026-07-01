package com.ilja.filestorage.dto;

public class EventDTO {
    private Integer id;
    private Integer userId;
    private Integer fileId;

    public EventDTO() {
    }

    public EventDTO(Integer id, Integer userId, Integer fileId) {
        this.id = id;
        this.userId = userId;
        this.fileId = fileId;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public Integer getFileId() {
        return fileId;
    }

    public void setFileId(Integer fileId) {
        this.fileId = fileId;
    }
}