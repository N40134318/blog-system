package space.rainstorm.blogbackend.util;

import java.net.URI;
import java.util.Locale;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public final class ProjectContent {
    private ProjectContent() {}
    public static String slug(String value) {
        if (value == null || !value.matches("[a-z0-9]+(?:-[a-z0-9]+)*") || value.length() > 100)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "项目地址请使用小写英文、数字和短横线");
        return value;
    }
    public static String stage(String value) {
        String stage = value == null || value.isBlank() ? "planning" : value;
        if (!Set.of("planning", "active", "maintained", "completed", "paused").contains(stage))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "项目进度无效");
        return stage;
    }
    public static String publicUrl(String value) {
        if (value == null || value.isBlank()) return null;
        try {
            URI uri = URI.create(value.trim());
            String host = uri.getHost() == null ? "" : uri.getHost().toLowerCase(Locale.ROOT);
            if (!"https".equalsIgnoreCase(uri.getScheme()) || uri.getUserInfo() != null || uri.getPort() != -1
                || !host.contains(".") || host.matches("[0-9.]+") || host.contains(":")
                || host.endsWith(".local") || host.endsWith(".localhost") || host.endsWith(".internal")
                || host.endsWith(".lan") || host.endsWith(".home") || host.contains(" ")) throw new IllegalArgumentException();
            return uri.toASCIIString();
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "项目链接仅接受无凭据的公开HTTPS域名，发布前请核对内容");
        }
    }
}
