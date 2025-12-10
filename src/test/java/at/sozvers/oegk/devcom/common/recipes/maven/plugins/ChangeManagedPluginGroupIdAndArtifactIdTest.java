package com.gepardec.common.recipes.maven.plugins;

import com.gepardec.common.recipes.maven.plugins.ChangeManagedPluginGroupIdAndArtifactId;
import org.junit.jupiter.api.Test;
import org.openrewrite.InMemoryExecutionContext;
import org.openrewrite.maven.MavenExecutionContextView;
import org.openrewrite.maven.tree.MavenRepository;
import org.openrewrite.test.RewriteTest;

import java.util.List;

import static org.openrewrite.maven.Assertions.pomXml;

class ChangeManagedPluginGroupIdAndArtifactIdTest implements RewriteTest {

    @Test
    void changeManagedPluginGAV() {
        rewriteRun(
            spec -> spec.recipe(new ChangeManagedPluginGroupIdAndArtifactId(
                "old.group.id", "old-artifact-id", "new.group.id", "new-artifact-id", null, "1.0.0"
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
                        <pluginManagement>
                            <plugins>
                                <plugin>
                                    <groupId>old.group.id</groupId>
                                    <artifactId>old-artifact-id</artifactId>
                                    <version>0.9.0</version>
                                </plugin>
                            </plugins>
                        </pluginManagement>
                    </build>
                </project>
                """,
                """
                <project>
                    <groupId>com.gepardec</groupId>
                    <artifactId>openrewrite-recipes</artifactId>
                    <version>1.0.0</version>
                    <build>
                        <pluginManagement>
                            <plugins>
                                <plugin>
                                    <groupId>new.group.id</groupId>
                                    <artifactId>new-artifact-id</artifactId>
                                    <version>1.0.0</version>
                                </plugin>
                            </plugins>
                        </pluginManagement>
                    </build>
                </project>
                """
            )
        );
    }
}
