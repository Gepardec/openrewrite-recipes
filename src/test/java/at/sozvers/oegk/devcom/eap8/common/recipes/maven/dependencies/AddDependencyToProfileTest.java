package com.gepardec.eap8.common.recipes.maven.dependencies;

import com.gepardec.common.recipes.maven.dependencies.AddDependencyToProfile;
import org.jetbrains.annotations.NotNull;
import org.junit.jupiter.api.Test;
import org.openrewrite.*;
import org.openrewrite.maven.AddDependencyVisitor;
import org.openrewrite.maven.MavenExecutionContextView;
import org.openrewrite.maven.MavenIsoVisitor;
import org.openrewrite.maven.tree.MavenRepository;
import org.openrewrite.maven.tree.Scope;
import org.openrewrite.test.RecipeSpec;
import org.openrewrite.test.RewriteTest;
import org.openrewrite.xml.tree.Xml;
import static org.openrewrite.maven.Assertions.pomXml;

import jakarta.annotation.Nullable;

import java.util.List;

import static org.openrewrite.java.Assertions.java;
import static org.openrewrite.java.Assertions.mavenProject;


public class AddDependencyToProfileTest implements RewriteTest {

    @Override
    public void defaults(RecipeSpec spec) {
        spec.recipe(new AddDependencyToProfile("sv-master-web","jakarta.xml.bind","jakarta.xml.bind-api ",null,null,null,null));
        spec.executionContext(MavenExecutionContextView
                .view(new InMemoryExecutionContext()));
    }

    @Test
    void test() {
        rewriteRun(
                mavenProject("project",
                        pomXml(
                        """
                            <?xml version="1.0" encoding="UTF-8"?>
                                     <project>
                                         <modelVersion>4.0.0</modelVersion>
                                         <groupId>com.gepardec</groupId>
                                         <artifactId>openrewrite-recipes</artifactId>
                                         <version>1.0.0</version>
                                        <profiles>
                                            <profile>
                                                <id>test-first</id>
                                                <dependencies>
                                                </dependencies>
                                            </profile>
                                            <profile>
                                                <id>sv-master-web</id>
                                                <activation>
                                                    <file>
                                                        <exists>src/main/profiles/sv-master-web.profile</exists>
                                                    </file>
                                                </activation>
                                                <dependencies>
                                                </dependencies>
                                            </profile>
                                            <profile>
                                                <id>test</id>
                                                <dependencies>
                                                </dependencies>
                                            </profile>
                                        </profiles>
                                     </project>
                        """,
                        """
                            <?xml version="1.0" encoding="UTF-8"?>
                                     <project>
                                         <modelVersion>4.0.0</modelVersion>
                                         <groupId>com.gepardec</groupId>
                                         <artifactId>openrewrite-recipes</artifactId>
                                         <version>1.0.0</version>
                                        <profiles>
                                            <profile>
                                                <id>test-first</id>
                                                <dependencies>
                                                </dependencies>
                                            </profile>
                                            <profile>
                                                <id>sv-master-web</id>
                                                <activation>
                                                    <file>
                                                        <exists>src/main/profiles/sv-master-web.profile</exists>
                                                    </file>
                                                </activation>
                                                <dependencies>
                                                                                                            <dependency>
                                                                                                                                <groupId>jakarta.xml.bind</groupId>
                                                                                                                                <artifactId>jakarta.xml.bind-api </artifactId>
                                                                                                            </dependency>
                                                </dependencies>
                                            </profile>
                                            <profile>
                                                <id>test</id>
                                                <dependencies>
                                                </dependencies>
                                            </profile>
                                        </profiles>
                                     </project>
                        """)

                )
        );
    }

}
