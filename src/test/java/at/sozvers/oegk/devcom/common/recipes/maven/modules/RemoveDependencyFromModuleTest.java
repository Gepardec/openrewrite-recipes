package com.gepardec.common.recipes.maven.modules;

import com.gepardec.common.recipes.maven.modules.RemoveDependencyFromModule;
import org.junit.jupiter.api.Test;
import org.openrewrite.InMemoryExecutionContext;
import org.openrewrite.maven.MavenExecutionContextView;
import org.openrewrite.maven.tree.MavenRepository;
import org.openrewrite.test.RewriteTest;

import java.util.List;

import static org.openrewrite.maven.Assertions.pomXml;

class RemoveDependencyFromModuleTest implements RewriteTest {

    @Test
    void removeDependencyFromModule() {
        rewriteRun(
            spec -> spec.recipe(new RemoveDependencyFromModule(
                "org.apache.commons", "commons-lang3", "junit", "junit"
                 ))
                .executionContext(MavenExecutionContextView.view(new InMemoryExecutionContext())),
            pomXml(
                // language=xml
                """
                <project>
                    <groupId>org.apache.commons</groupId>
                    <artifactId>commons-lang3</artifactId>
                    <version>3.12.0</version>
                    <dependencies>
                        <dependency>
                            <groupId>junit</groupId>
                            <artifactId>junit</artifactId>
                            <version>4.13.2</version>
                        </dependency>
                    </dependencies>
                </project>
                """,
                """
                <project>
                    <groupId>org.apache.commons</groupId>
                    <artifactId>commons-lang3</artifactId>
                    <version>3.12.0</version>
                    <dependencies>
                    </dependencies>
                </project>
                """
            )
        );
    }
}
