package com.lvpai.config;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * 上传目录解析。
 *
 * <p>application.yml 里配的是相对路径 {@code ../uploads}，它依赖启动时的工作目录：
 * 从 {@code backend/} 启动（{@code java -jar target/lvpai.jar}）指向项目根 uploads；
 * 若从项目根启动（{@code java -jar backend/target/lvpai.jar}），
 * {@code ../uploads} 会跑到上一层目录，导致种子图与头像全部 404。
 *
 * <p>这里按「配置值 → ./uploads → ../uploads → ../../uploads」取第一个真实存在的目录，
 * 两种启动方式都能落到项目根 uploads。
 */
public final class UploadPaths {

    private UploadPaths() {
    }

    public static Path resolve(String configured) {
        String[] candidates = {configured, "./uploads", "../uploads", "../../uploads"};
        for (String c : candidates) {
            if (c == null || c.isBlank()) {
                continue;
            }
            Path p = Paths.get(c).toAbsolutePath().normalize();
            if (Files.isDirectory(p)) {
                return p;
            }
        }
        return Paths.get(configured == null || configured.isBlank() ? "./uploads" : configured)
                .toAbsolutePath().normalize();
    }
}
