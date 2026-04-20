package org.example.finalhackathon.service;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

@Service
public class UploadImage {
    public String upload(MultipartFile file) {
        // Kiếm tra xem có file không
        if (file == null || file.isEmpty()) {
            return null;
        }

        // Kiểm tra đuôi file
        if (!file.getOriginalFilename().endsWith(".png") && !file.getOriginalFilename().endsWith(".jpg") && !file.getOriginalFilename().endsWith(".jpeg")) {
            return null;
        }

        String uploadDir = "C:/Users/ADMIN/Desktop/final-hackathon/src/main/resources/static/images/";
        File dir = new File(uploadDir);
        if (!dir.exists()) {
            dir.mkdir();
        }

        String newFileName = UUID.randomUUID().toString() + file.getOriginalFilename();
        File dest = new File(dir, newFileName);

        try {
            file.transferTo(dest);
            return "/images/" + newFileName;
        } catch (IOException e) {
            return null;
        }
    }
}
