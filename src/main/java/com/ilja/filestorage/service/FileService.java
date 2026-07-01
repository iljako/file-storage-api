package com.ilja.filestorage.service;

import com.ilja.filestorage.dto.FileDTO;
import com.ilja.filestorage.model.File;
import com.ilja.filestorage.repository.FileRepository;
import com.ilja.filestorage.repository.hibernate.HibernateFileRepositoryImpl;

import java.util.List;
import java.util.stream.Collectors;

public class FileService {
    private final FileRepository fileRepository = new HibernateFileRepositoryImpl();

    public List<FileDTO> findAll() {
        return fileRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public FileDTO findById(Integer id) {
        return fileRepository.findById(id)
                .map(this::convertToDTO)
                .orElse(null);
    }

    public FileDTO save(FileDTO fileDTO) {
        if (fileDTO.getName() == null || fileDTO.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Имя файла не может быть пустым");
        }
        if (fileDTO.getFilePath() == null || fileDTO.getFilePath().trim().isEmpty()) {
            throw new IllegalArgumentException("Путь к файлу не может быть пустым");
        }
        if (fileDTO.getName().length() > 255) {
            throw new IllegalArgumentException("Имя файла не должно превышать 255 символов");
        }
        if (fileDTO.getFilePath().length() > 500) {
            throw new IllegalArgumentException("Путь к файлу не должен превышать 500 символов");
        }

        File file = convertToEntity(fileDTO);
        File savedFile = fileRepository.save(file);
        return convertToDTO(savedFile);
    }

    public FileDTO update(Integer id, FileDTO fileDTO) {
        if (!fileRepository.findById(id).isPresent()) {
            throw new IllegalArgumentException("Файл с id=" + id + " не найден");
        }
        fileDTO.setId(id);
        return save(fileDTO);
    }

    public void delete(Integer id) {
        fileRepository.deleteById(id);
    }

    private FileDTO convertToDTO(File file) {
        return new FileDTO(file.getId(), file.getName(), file.getFilePath());
    }

    private File convertToEntity(FileDTO dto) {
        File file = new File();
        file.setId(dto.getId());
        file.setName(dto.getName());
        file.setFilePath(dto.getFilePath());
        return file;
    }
}