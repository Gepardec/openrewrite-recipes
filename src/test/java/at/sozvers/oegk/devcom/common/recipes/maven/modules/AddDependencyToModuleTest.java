package com.gepardec.common.recipes.maven.modules;

import com.gepardec.common.recipes.maven.modules.AddDependencyToModule;
import org.junit.jupiter.api.Test;
import org.openrewrite.InMemoryExecutionContext;
import org.openrewrite.maven.MavenExecutionContextView;
import org.openrewrite.maven.tree.MavenRepository;
import org.openrewrite.test.RewriteTest;

import java.util.List;

import static org.openrewrite.maven.Assertions.pomXml;

class AddDependencyToModuleTest implements RewriteTest {

    @Test
    void addDependencyToModule() {
        rewriteRun(
            spec -> spec.recipe(new AddDependencyToModule(
                "org.apache.commons", "commons-lang3", "org.slf4j", "slf4j-api",
                "1.7.36", "compile", null, null, false
            ))
            .executionContext(MavenExecutionContextView.view(new InMemoryExecutionContext())
                    
                    ),
            pomXml(
                // language=xml
                """
                <project>
                    <groupId>org.apache.commons</groupId>
                    <artifactId>commons-lang3</artifactId>
                    <version>3.12.0</version>
                    <dependencies>
                    </dependencies>
                </project>
                """,
                """
                <project>
                    <groupId>org.apache.commons</groupId>
                    <artifactId>commons-lang3</artifactId>
                    <version>3.12.0</version>
                    <dependencies>
                        <dependency>
                            <groupId>org.slf4j</groupId>
                            <artifactId>slf4j-api</artifactId>
                            <version>1.7.36</version>
                        </dependency>
                    </dependencies>
                </project>
                """
            )
        );
    }
}
