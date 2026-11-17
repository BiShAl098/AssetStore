package org.qalambit.gallery.storage;

import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.model.ObjectMetadata;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.Date;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class StorageService {

    private final AmazonS3 s3Client;

    @Value("${storage.bucket}")
    private String bucket;

    @PostConstruct
    void ensureBucketExists() {
        if (!s3Client.doesBucketExistV2(bucket)) {
            s3Client.createBucket(bucket);
        }
    }

    public String upload(MultipartFile file, String folder) throws IOException {
        String key = folder + "/" + UUID.randomUUID() + extensionOf(file.getOriginalFilename());

        ObjectMetadata metadata = new ObjectMetadata();
        metadata.setContentLength(file.getSize());
        metadata.setContentType(file.getContentType());

        try (InputStream in = file.getInputStream()) {
            s3Client.putObject(bucket, key, in, metadata);
        }
        return key;
    }

    public void delete(String key) {
        s3Client.deleteObject(bucket, key);
    }

    private String extensionOf(String filename) {
        if (filename == null || !filename.contains(".")) return "";
        return filename.substring(filename.lastIndexOf('.')).toLowerCase();
    }

    public String presignedUrl(String key) {
        Date expiry = new Date(System.currentTimeMillis() + 60 * 60 * 1000); // 1 hour
        return s3Client.generatePresignedUrl(bucket, key, expiry).toString();
    }

}