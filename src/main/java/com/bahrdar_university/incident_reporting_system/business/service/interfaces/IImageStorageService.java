package com.bahrdar_university.incident_reporting_system.business.service.interfaces;

import com.bahrdar_university.incident_reporting_system.business.model.StoredImage;
import com.bahrdar_university.incident_reporting_system.business.model.ValidatedImage;
import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface IImageStorageService {
    List<ValidatedImage> validate(List<MultipartFile> files);
    StoredImage store(ValidatedImage image);
    Resource load(String storedFileName);
    void deleteQuietly(String storedFileName);
}
