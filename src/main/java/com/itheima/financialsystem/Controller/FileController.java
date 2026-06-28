package com.itheima.financialsystem.Controller;

import com.itheima.financialsystem.Common.Result.Result;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileInputStream;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.util.UUID;

@RestController
public class FileController implements InitializingBean {

    @Value("${finance.upload.dir:uploads}")
    private String uploadDir;
    private File uploadDirFile;

    @Override
    public void afterPropertiesSet() {
        uploadDirFile = new File(uploadDir);
        if (!uploadDirFile.isAbsolute()) {
            uploadDirFile = new File(System.getProperty("user.home"), "financialsystem/" + uploadDir);
        }
    }

    @PostMapping("/upload")
    public Result<String> upload(@RequestParam("file") MultipartFile file) {
        try {
            if (!uploadDirFile.exists()) uploadDirFile.mkdirs();
            String originalName = file.getOriginalFilename();
            String ext = "";
            if (originalName != null && originalName.contains(".")) {
                ext = originalName.substring(originalName.lastIndexOf("."));
            }
            String fileName = System.currentTimeMillis() + "_" + UUID.randomUUID().toString().substring(0, 8) + ext;
            File dest = new File(uploadDirFile, fileName);
            file.transferTo(dest);
            return Result.success(fileName);
        } catch (Exception e) {
            return Result.error("上传失败: " + e.getMessage());
        }
    }

    @GetMapping("/file/{fileName}")
    public void download(@PathVariable String fileName, HttpServletResponse response) {
        try {
            File file = new File(uploadDirFile, fileName);
            if (!file.exists()) {
                response.setStatus(404);
                return;
            }
            response.setContentType("application/octet-stream");
            response.setHeader("Content-Disposition", "inline; filename=\"" + URLEncoder.encode(fileName, "UTF-8") + "\"");
            try (FileInputStream fis = new FileInputStream(file);
                 OutputStream os = response.getOutputStream()) {
                byte[] buffer = new byte[8192];
                int len;
                while ((len = fis.read(buffer)) != -1) {
                    os.write(buffer, 0, len);
                }
                os.flush();
            }
        } catch (Exception e) {
            response.setStatus(500);
        }
    }
}