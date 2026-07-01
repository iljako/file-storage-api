package com.ilja.filestorage.service;

import com.ilja.filestorage.dto.FileDTO;
import com.ilja.filestorage.model.File;
import com.ilja.filestorage.repository.FileRepository;
import com.ilja.filestorage.repository.hibernate.HibernateFileRepositoryImpl;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public class FileService {
    private final FileRepository fileRepository = new HibernateFileRepositoryImpl();
    private final Path storagePath = Paths.get("/uploads");

    public FileService() {
        try {
            Files.createDirectories(storagePath);
        } catch (IOException e) {
            throw new RuntimeException("Не удалось создать директорию хранения файлов: " + storagePath, e);
        }
    }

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

    public FileDTO uploadFile(String fileName, InputStream inputStream) {
        if (fileName == null || fileName.trim().isEmpty()) {
            throw new IllegalArgumentException("Имя файла не может быть пустым");
        }

        String uniqueName = UUID.randomUUID().toString() + "_" + sanitizeFileName(fileName);
        Path targetPath = storagePath.resolve(uniqueName);

        try {
            Files.copy(inputStream, targetPath, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new RuntimeException("Ошибка при сохранении файла на диск", e);
        }

        File file = new File(fileName, targetPath.toString());
        File savedFile = fileRepository.save(file);
        return convertToDTO(savedFile);
    }

    public InputStream downloadFile(Integer id) {
        File file = fileRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Файл с id=" + id + " не найден"));

        Path filePath = Paths.get(file.getFilePath());
        if (!Files.exists(filePath)) {
            throw new IllegalStateException("Файл отсутствует на диске: " + file.getFilePath());
        }

        try {
            return new BufferedInputStream(Files.newInputStream(filePath));
        } catch (IOException e) {
            throw new RuntimeException("Ошибка при чтении файла", e);
        }
    }

    public String getOriginalFileName(Integer id) {
        return fileRepository.findById(id)
                .map(File::getName)
                .orElseThrow(() -> new IllegalArgumentException("Файл с id=" + id + " не найден"));
    }

    public void deleteFile(Integer id) {
        File file = fileRepository.findById(id).orElse(null);
        if (file != null) {
            try {
                Files.deleteIfExists(Paths.get(file.getFilePath()));
            } catch (IOException e) {
                System.err.println("Не удалось удалить файл с диска: " + e.getMessage());
            }
        }
        fileRepository.deleteById(id);
    }

    private String sanitizeFileName(String fileName) {
        return fileName.replaceAll("[^a-zA-Z0-9а-яА-Я._\\-]", "_");
    }

    public Path getFilePath(Integer id) {
        File file = fileRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Файл с id=" + id + " не найден"));

        Path filePath = Paths.get(file.getFilePath());
        if (!Files.exists(filePath)) {
            throw new IllegalStateException("Файл отсутствует на диске: " + file.getFilePath());
        }
        return filePath;
    }

}