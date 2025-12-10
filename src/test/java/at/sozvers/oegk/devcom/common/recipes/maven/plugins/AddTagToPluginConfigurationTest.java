package com.gepardec.common.recipes.maven.plugins;

import com.gepardec.common.recipes.maven.plugins.AddTagToPluginConfiguration;
import org.junit.jupiter.api.Test;
import org.openrewrite.InMemoryExecutionContext;
import org.openrewrite.maven.MavenExecutionContextView;
import org.openrewrite.maven.tree.MavenRepository;
import org.openrewrite.test.RewriteTest;

import java.util.List;

import static org.openrewrite.maven.Assertions.pomXml;

class AddTagToPluginConfigurationTest implements RewriteTest {

    @Test
    void addTagToPluginConfiguration() {
        rewriteRun(
            spec -> spec.recipe(new AddTagToPluginConfiguration(
                "org.apache.maven.plugins", "maven-compiler-plugin",
                "<source>1.8</source>", null, null
            ))
            .executionContext(MavenExecutionContextView.view(new InMemoryExecutionContext())
                    
                    ),
            pomXml(
                // language=xml
                """
                <project>
                    <groupId>com.gepardec</groupId>
                    <artifactId>openrewrite-recipes</artifactId>
                    <version>1.0.0</version>
                    <build>
                        <plugins>
                            <plugin>
                                <groupId>org.apache.maven.plugins</groupId>
                                <artifactId>maven-compiler-plugin</artifactId>
                                <version>3.9.0</version>
                                <configuration>
                                </configuration>
                            </plugin>
                        </plugins>
                    </build>
                </project>
                """,
                """
                <project>
                    <groupId>com.gepardec</groupId>
                    <artifactId>openrewrite-recipes</artifactId>
                    <version>1.0.0</version>
                    <build>
                        <plugins>
                            <plugin>
                                <groupId>org.apache.maven.plugins</groupId>
                                <artifactId>maven-compiler-plugin</artifactId>
                                <version>3.9.0</version>
                                <configuration>
                                    <source>1.8</source>
                                </configuration>
                            </plugin>
                        </plugins>
                    </build>
                </project>
                """
            )
        );
    }
}
