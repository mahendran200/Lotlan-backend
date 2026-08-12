package com.erp.erp_backend.common.util;

import org.springframework.web.multipart.MultipartFile;

public class FileUtil {

    private FileUtil() {
    }

    public static boolean isFileEmpty(MultipartFile file) {
        return file == null || file.isEmpty();
    }

    public static String getFileName(MultipartFile file) {
        return file.getOriginalFilename();
    }

    public static long getFileSize(MultipartFile file) {
        return file.getSize();
    }

}
