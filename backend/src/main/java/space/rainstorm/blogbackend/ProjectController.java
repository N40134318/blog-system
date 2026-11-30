package space.rainstorm.blogbackend;

import java.util.Map;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import space.rainstorm.blogbackend.common.ApiResponse;
import space.rainstorm.blogbackend.entity.Post;
import space.rainstorm.blogbackend.repository.PostRepository;
import space.rainstorm.blogbackend.util.ProjectContent;

@RestController
public class ProjectController {
    private final PostRepository posts;
    public ProjectController(PostRepository posts) { this.posts = posts; }

    public record Card(Long id, String title, String summary, String tags, String coverImage,
                       String projectSlug, String projectStage, Long updatedAt) {
        static Card from(Post p) { return new Card(p.getId(), p.getTitle(), p.getSummary(), p.getTags(),
            p.getCoverImage(), p.getProjectSlug(), p.getProjectStage(), p.getUpdatedAt()); }
    }
    public record Detail(Long id, String title, String summary, String content, String tags, String coverImage,
                         String projectSlug, String projectStage, String repoUrl, String demoUrl, String evidenceUrl, Long updatedAt) {
        static Detail from(Post p) { return new Detail(p.getId(),p.getTitle(),p.getSummary(),p.getContent(),p.getTags(),p.getCoverImage(),
            p.getProjectSlug(),p.getProjectStage(),p.getRepoUrl(),p.getDemoUrl(),p.getEvidenceUrl(),p.getUpdatedAt()); }
    }

    @GetMapping("/api/projects")
    public ApiResponse<Map<String, Object>> list(@RequestParam(defaultValue="0") int page,
                                               @RequestParam(defaultValue="12") int size) {
        Specification<Post> publicProjects = (r, q, cb) -> cb.and(cb.equal(r.get("contentType"), "project"), cb.equal(r.get("status"), "published"));
        var result = posts.findAll(publicProjects, PageRequest.of(Math.max(0, page), Math.max(1, Math.min(size, 48)),
            Sort.by(Sort.Order.desc("weight"), Sort.Order.desc("id"))));
        return ApiResponse.success(Map.of("list", result.getContent().stream().map(Card::from).toList(),
            "page", result.getNumber(), "totalPages", result.getTotalPages(), "totalElements", result.getTotalElements()));
    }

    @GetMapping("/api/projects/{slug}")
    public ApiResponse<Detail> detail(@PathVariable String slug) {
        ProjectContent.slug(slug);
        return ApiResponse.success(Detail.from(posts.findByProjectSlugAndContentTypeAndStatus(slug, "project", "published")
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "项目不存在或尚未发布"))));
    }
}
