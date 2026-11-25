package com.lvpai.service;

import com.lvpai.common.BizException;
import com.lvpai.common.LoginUser;
import com.lvpai.config.UploadPaths;
import com.lvpai.entity.SysFile;
import com.lvpai.mapper.SysFileMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/**
 * 文件上传：保存到项目根 uploads/&lt;bizType&gt;/，入库 sys_file，返回相对 URL。
 * 需求 6 安全：校验扩展名与 MIME，禁止可执行文件；上传大小由 multipart 上限 20MB 控制。
 */
@Service
public class FileService {

    private static final List<String> ALLOWED = Arrays.asList("jpg", "jpeg", "png", "webp", "gif");

    @Resource
    private SysFileMapper fileMapper;

    @Value("${app.upload-path}")
    private String uploadPath;

    public Map<String, Object> upload(MultipartFile file, String bizType) {
        if (file == null || file.isEmpty()) {
            throw new BizException(400, "请选择要上传的文件");
        }
        String origin = file.getOriginalFilename() == null ? "file" : file.getOriginalFilename();
        String ext = "";
        int dot = origin.lastIndexOf('.');
        if (dot >= 0) {
            ext = origin.substring(dot + 1).toLowerCase(Locale.ROOT);
        }
        if (!ALLOWED.contains(ext)) {
            throw new BizException(400, "只支持 jpg / png / webp / gif 图片");
        }
        String mime = file.getContentType();
        if (mime != null && !mime.startsWith("image/")) {
            throw new BizException(400, "文件类型不是图片");
        }
        String biz = StringUtils.hasText(bizType) ? bizType.replaceAll("[^a-zA-Z0-9_-]", "") : "common";
        String name = UUID.randomUUID().toString().replace("-", "") + "." + ext;
        Path root = UploadPaths.resolve(uploadPath).resolve(biz);
        try {
            Files.createDirectories(root);
            file.transferTo(root.resolve(name).toFile());
        } catch (IOException e) {
            throw new BizException(500, "文件保存失败：" + e.getMessage());
        }

        String url = "/uploads/" + biz + "/" + name;
        SysFile f = new SysFile();
        f.setBizType(biz);
        f.setOriginName(origin);
        f.setStoragePath(url);
        f.setFileSize(file.getSize());
        f.setMimeType(mime);
        f.setUploaderId(LoginUser.id());
        f.setCreateTime(LocalDateTime.now());
        fileMapper.insert(f);

        Map<String, Object> data = new HashMap<>();
        data.put("fileId", f.getId());
        data.put("url", url);
        data.put("size", f.getFileSize());
        data.put("originName", origin);
        data.put("uploadedAt", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        return data;
    }
}
