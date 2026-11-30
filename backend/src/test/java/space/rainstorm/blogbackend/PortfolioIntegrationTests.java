package space.rainstorm.blogbackend;

import java.net.URI;
import java.net.http.*;
import java.util.*;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.springframework.beans.factory.annotation.*;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import com.fasterxml.jackson.databind.*;
import space.rainstorm.blogbackend.entity.User;
import space.rainstorm.blogbackend.repository.*;
import space.rainstorm.blogbackend.util.JwtUtil;

@ActiveProfiles("test")
@SpringBootTest(webEnvironment=SpringBootTest.WebEnvironment.RANDOM_PORT)
class PortfolioIntegrationTests {
    @Value("${local.server.port}") int port;
    @Value("${spring.datasource.url}") String databaseUrl;
    @Autowired JdbcTemplate jdbc;
    @Autowired UserRepository users;
    @Autowired StringRedisTemplate redis;
    final ObjectMapper mapper = new ObjectMapper();
    final HttpClient http = HttpClient.newHttpClient();
    String admin, member;

    @BeforeEach void prepare() {
        assertTrue(databaseUrl.contains("/blog_portfolio_test"), "Tests must never use the live database");
        jdbc.update("DELETE FROM comment"); jdbc.update("DELETE FROM post"); jdbc.update("DELETE FROM user");
        var keys=redis.keys("post:*"); if(keys!=null&&!keys.isEmpty()) redis.delete(keys);
        for(String role:List.of("admin","user")) { User user=new User(); user.setUsername("test-"+role); user.setRole(role); user.setPassword("unused-test-password"); users.save(user); }
        admin=JwtUtil.generateAccessToken("test-admin"); member=JwtUtil.generateAccessToken("test-user");
    }
    JsonNode request(String method,String path,String token,Map<String,Object> body) throws Exception {
        var builder=HttpRequest.newBuilder(URI.create("http://127.0.0.1:"+port+path)).header("Content-Type","application/json");
        if(token!=null) builder.header("Authorization","Bearer "+token);
        builder.method(method,body==null?HttpRequest.BodyPublishers.noBody():HttpRequest.BodyPublishers.ofString(mapper.writeValueAsString(body)));
        return mapper.readTree(http.send(builder.build(),HttpResponse.BodyHandlers.ofString()).body());
    }
    Map<String,Object> project(String status) {
        return new HashMap<>(Map.of("title","Portfolio test","content","Public summary\n\n## Result\nVerified fixture", "contentType","project", "status",status,"projectSlug","portfolio-test","projectStage","active","repoUrl","https://github.com/example/repo"));
    }
    @Test void legacyRowsRemainArticles() throws Exception {
        jdbc.update("INSERT INTO post(title,content,status,author) VALUES ('Legacy','Existing content','published','test-user')");
        assertEquals("article",jdbc.queryForObject("SELECT content_type FROM post",String.class));
        assertEquals(1,request("GET","/api/posts",null,null).at("/data/totalElements").asInt());
    }
    @Test void oldPublicSigningKeyCannotAuthenticateAsAdmin() throws Exception {
        var oldKey=io.jsonwebtoken.security.Keys.hmacShaKeyFor("rainstorm-blog-secret-key-123456789012345".getBytes(java.nio.charset.StandardCharsets.UTF_8));
        String forged=io.jsonwebtoken.Jwts.builder().subject("test-admin").claim("type","access").expiration(new Date(System.currentTimeMillis()+60000)).signWith(oldKey).compact();
        assertEquals(401,request("GET","/api/admin/posts",forged,null).get("code").asInt());
    }
    @Test void onlyAdminCanMaintainProjects() throws Exception {
        assertEquals(403,request("POST","/api/posts",member,project("draft")).get("code").asInt());
        var created=request("POST","/api/posts",admin,project("draft"));
        long id=created.at("/data/id").asLong(); assertTrue(id>0);
        assertEquals(403,request("PUT","/api/posts/"+id,member,project("draft")).get("code").asInt());
        assertEquals(403,request("PUT","/api/posts/"+id+"/status",member,Map.of("status","published")).get("code").asInt());
    }
    @Test void draftStaysPrivateAndCanBePublishedThenWithdrawn() throws Exception {
        long id=request("POST","/api/posts",admin,project("draft")).at("/data/id").asLong();
        assertEquals(404,request("GET","/api/projects/portfolio-test",null,null).get("code").asInt());
        assertEquals(0,request("GET","/api/projects",null,null).at("/data/totalElements").asInt());
        request("PUT","/api/posts/"+id+"/status",admin,Map.of("status","published"));
        assertEquals(200,request("GET","/api/projects/portfolio-test",null,null).get("code").asInt());
        request("PUT","/api/posts/"+id+"/status",admin,Map.of("status","draft"));
        assertEquals(404,request("GET","/api/projects/portfolio-test",null,null).get("code").asInt());
    }
    @Test void projectsNeverEnterArticleFeedsAndCardsDoNotReturnBody() throws Exception {
        long id=request("POST","/api/posts",admin,project("published")).at("/data/id").asLong();
        for(String path:List.of("/api/posts","/api/posts/hot")) assertEquals(0,request("GET",path,null,null).at("/data/totalElements").asInt());
        var card=request("GET","/api/projects",null,null).at("/data/list/0");
        assertEquals("portfolio-test",card.get("projectSlug").asText()); assertFalse(card.has("content"));
        assertFalse(request("GET","/api/projects/portfolio-test",null,null).get("data").has("author"));
        assertEquals(404,request("GET","/api/posts/"+id,null,null).get("code").asInt());
    }
    @Test void metadataValidationAndStableUniqueSlugs() throws Exception {
        var invalid=project("draft"); invalid.put("repoUrl","https://192.168.2.1/secret");
        assertEquals(400,request("POST","/api/posts",admin,invalid).get("code").asInt());
        long id=request("POST","/api/posts",admin,project("draft")).at("/data/id").asLong();
        assertEquals(409,request("POST","/api/posts",admin,project("draft")).get("code").asInt());
        var changed=project("draft"); changed.put("projectSlug","changed");
        assertEquals(400,request("PUT","/api/posts/"+id,admin,changed).get("code").asInt());
    }
    @Test void relatedArticlesUseTheirOwnFeedAndTypeCannotBeChanged() throws Exception {
        request("POST","/api/posts",admin,project("published"));
        var article=new HashMap<String,Object>(Map.of("title","Related article","content","Technical detail","status","published","relatedProjectSlug","portfolio-test"));
        long id=request("POST","/api/posts",member,article).at("/data/id").asLong();
        assertTrue(id>0); assertEquals(1,request("GET","/api/posts?project=portfolio-test",null,null).at("/data/totalElements").asInt());
        article.put("contentType","project"); article.put("projectSlug","conversion");
        assertEquals(400,request("PUT","/api/posts/"+id,admin,article).get("code").asInt());
    }
}
