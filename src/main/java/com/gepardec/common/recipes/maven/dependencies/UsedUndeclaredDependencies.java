package com.gepardec.common.recipes.maven.dependencies;

import org.openrewrite.Column;
import org.openrewrite.DataTable;
import org.openrewrite.Recipe;

public class UsedUndeclaredDependencies extends DataTable<UsedUndeclaredDependencies.Row> {

    public UsedUndeclaredDependencies(Recipe recipe, String displayName, String description) {
        super(recipe, "Used undeclared dependencies", "List of dependencies that come in transitively," +
                "but it's types are getting used. This should yield the same output as when running mvn dependency:analyze. ");
    }

    public static class Row {
        @Column(displayName = "projectGav", description = "GAV of the containing Maven Project")
        private final String pomGav;

        @Column(displayName = "dependencyGav", description = "GAV of the transitive dependency")
        private final String dependencyGav;

        public Row(String pomGav, String dependencyGav) {
            this.pomGav = pomGav;
            this.dependencyGav = dependencyGav;
        }

        public String getPomGav() {
            return pomGav;
        }

        public String getDependencyGav() {
            return dependencyGav;
        }
    }
}
