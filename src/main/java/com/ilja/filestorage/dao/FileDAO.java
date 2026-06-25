package com.ilja.filestorage.dao;

import com.ilja.filestorage.model.File;

public class FileDAO extends GenericDAO<File> {
    public FileDAO() {
        super(File.class);
    }
}