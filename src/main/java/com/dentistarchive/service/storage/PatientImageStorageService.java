package com.dentistarchive.service.storage;

import com.dentistarchive.exception.PatientImageStorageException;
import io.minio.GetObjectArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.RemoveObjectArgs;
import io.minio.StatObjectArgs;
import io.minio.errors.ErrorResponseException;
import io.minio.errors.MinioException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.InputStream;

@Service
@RequiredArgsConstructor
public class PatientImageStorageService {
    // TODO: exceptions

    private final MinioClient minioClient;

    @Value("${minio.bucket}")
    private String bucket;

    public void upload(String storageKey, InputStream inputStream, long fileSize, String contentType) {
        try {
            minioClient.putObject(
                    PutObjectArgs.builder()
                            .bucket(bucket)
                            .object(storageKey)
                            .stream(inputStream, fileSize, -1L)
                            .contentType(contentType != null
                                    ? contentType
                                    : "application/octet-stream")
                            .build()
            );
        } catch (MinioException e) {
            throw new PatientImageStorageException(e);
        }
    }

    public InputStream download(String storageKey) {
        try {
            return minioClient.getObject(
                    GetObjectArgs.builder()
                            .bucket(bucket)
                            .object(storageKey)
                            .build()
            );
        }
        catch (MinioException e) {
            throw new PatientImageStorageException(e);
        }
    }

    public void delete(String storageKey) {
        try {
            minioClient.removeObject(
                    RemoveObjectArgs.builder()
                            .bucket(bucket)
                            .object(storageKey)
                            .build()
            );
        }
        catch (MinioException e) {
            throw new PatientImageStorageException(e);
        }
    }

    public boolean exists(String storageKey) {
        try {
            minioClient.statObject(
                    StatObjectArgs.builder()
                            .bucket(bucket)
                            .object(storageKey)
                            .build()
            );

            return true;

        }
        catch (ErrorResponseException e) {
            if (e.errorResponse() != null
                    && "NoSuchKey".equals(e.errorResponse().code())) {
                return false;
            }

            throw new PatientImageStorageException(e);
        }
        catch (MinioException e) {
            throw new PatientImageStorageException(e);
        }
    }
}