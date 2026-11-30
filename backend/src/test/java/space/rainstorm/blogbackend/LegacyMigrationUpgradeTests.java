package space.rainstorm.blogbackend;

import java.sql.*;
import java.nio.file.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

@SpringBootTest
@ActiveProfiles("test")
class LegacyMigrationUpgradeTests {
    @Autowired JdbcTemplate jdbc;
    @DynamicPropertySource
    static void legacyFixture(DynamicPropertyRegistry properties) throws Exception {
        String url="jdbc:mysql://127.0.0.1:3306/blog_portfolio_test_upgrade?useSSL=false&allowPublicKeyRetrieval=true";
        try(var c=DriverManager.getConnection("jdbc:mysql://127.0.0.1:3306/?useSSL=false&allowPublicKeyRetrieval=true","root","ci-test-only");var s=c.createStatement()) {
            s.execute("CREATE DATABASE blog_portfolio_test_upgrade"); s.execute("USE blog_portfolio_test_upgrade");
            for(String sql:Files.readString(Path.of("src/main/resources/db/migration/V1__init.sql")).split(";")) if(!sql.isBlank()) s.execute(sql);
            s.execute("INSERT INTO post(title,content,status,author) VALUES ('Legacy preserved','Existing body','published','fixture')");
            s.execute("CREATE TABLE flyway_schema_history(installed_rank INT NOT NULL PRIMARY KEY,version VARCHAR(50),description VARCHAR(200) NOT NULL,type VARCHAR(20) NOT NULL,script VARCHAR(1000) NOT NULL,checksum INT,installed_by VARCHAR(100) NOT NULL,installed_on TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,execution_time INT NOT NULL,success BOOLEAN NOT NULL)");
            s.execute("INSERT INTO flyway_schema_history(installed_rank,version,description,type,script,checksum,installed_by,execution_time,success) VALUES (1,'1','<< Flyway Baseline >>','BASELINE','<< Flyway Baseline >>',NULL,'fixture',0,1),(2,'2','normalize user role','SQL','V2__normalize_user_role.sql',-1685404115,'fixture',0,1),(3,'3','add comment status','SQL','V3__add_comment_status.sql',344336238,'fixture',0,1),(4,'4','add post view count','SQL','V4__add_post_view_count.sql',6257506,'fixture',0,1),(5,'5','add post weight','SQL','V5__add_post_weight.sql',-907429433,'fixture',0,1)");
        }
        properties.add("spring.datasource.url",()->url);
    }
    @Test void upgradesV5WithoutRewritingHistoryOrExistingContent() {
        assertEquals("article",jdbc.queryForObject("SELECT content_type FROM post WHERE title='Legacy preserved'",String.class));
        assertEquals("Existing body",jdbc.queryForObject("SELECT content FROM post WHERE title='Legacy preserved'",String.class));
        assertEquals(1,jdbc.queryForObject("SELECT COUNT(*) FROM flyway_schema_history WHERE version='6' AND success=1",Integer.class));
        assertEquals(-907429433,jdbc.queryForObject("SELECT checksum FROM flyway_schema_history WHERE version='5'",Integer.class));
    }
}
