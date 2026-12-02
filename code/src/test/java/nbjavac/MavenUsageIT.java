/*
 * Copyright 2026 nb-javac contributors.
 *
 * This code is free software; you can redistribute it and/or modify it
 * under the terms of the GNU General Public License version 2 only,
 * as published by the Free Software Foundation, with the Classpath
 * exception as stated in LICENSE.txt.
 */
package nbjavac;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.List;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class MavenUsageIT {

    @Test
    public void compilesWithApiAndJdk8ImplementationDependencies() throws Exception {
        Path project = Files.createTempDirectory("nbjavac-maven-");
        Path localRepository = project.resolve(".m2", "repository");
        String version = System.getProperty("nbjavac.version");
        Path artifactDirectory = localRepository.resolve(
            "com", "dukescript", "nbjavac", "nb-javac", version
        );
        Files.createDirectories(artifactDirectory);
        copy(System.getProperty("nbjavac.api.jar"),
                artifactDirectory.resolve("nb-javac-" + version + "-api.jar"));
        copy(System.getProperty("nbjavac.implementation.jar"),
                artifactDirectory.resolve("nb-javac-" + version + ".jar"));
        copy(System.getProperty("nbjavac.pom"),
                artifactDirectory.resolve("nb-javac-" + version + ".pom"));

        Files.createDirectories(project.resolve("src/main/java/example"));
        Files.writeString(project.resolve("src/main/java/example/UsesNbJavac.java"), """
            package example;
            import com.sun.source.util.Trees;
            import com.sun.tools.javac.api.JavacTool;
            public class UsesNbJavac {
                Trees trees;
                JavacTool compiler;
            }
            """,
        StandardCharsets.UTF_8
        );
        Files.writeString(project.resolve("pom.xml"), """
                <project xmlns=\"http://maven.apache.org/POM/4.0.0\"
                         xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\"
                         xsi:schemaLocation=\"http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd\">
                  <modelVersion>4.0.0</modelVersion>
                  <groupId>example</groupId>
                  <artifactId>consumer</artifactId>
                  <version>1.0</version>
                  <properties><maven.compiler.release>8</maven.compiler.release></properties>
                  <dependencies>
                    <dependency>
                      <groupId>com.dukescript.nbjavac</groupId>
                      <artifactId>nb-javac</artifactId>
                      <version>${nbjavac.version}</version>
                      <classifier>api</classifier>
                    </dependency>
                    <dependency>
                      <groupId>com.dukescript.nbjavac</groupId>
                      <artifactId>nb-javac</artifactId>
                      <version>${nbjavac.version}</version>
                    </dependency>
                  </dependencies>
                  <build>
                    <plugins>
                      <plugin>
                        <groupId>org.apache.maven.plugins</groupId>
                        <artifactId>maven-compiler-plugin</artifactId>
                        <version>3.13.0</version>
                      </plugin>
                    </plugins>
                  </build>
                </project>
                """,
                StandardCharsets.UTF_8);

        List<String> command = Arrays.asList(
                "mvn", "-B", "-Dmaven.repo.local=" + localRepository,
                "-Dnbjavac.version=" + version,
                "-f", project.resolve("pom.xml").toString(), "package");
        Process process = new ProcessBuilder(command)
                .redirectErrorStream(true)
                .start();
        String output = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        assertEquals(output, 0, process.waitFor());
        assertTrue(output, Files.isRegularFile(
                project.resolve("target/classes/example/UsesNbJavac.class")));
    }

    private static void copy(String source, Path target) throws IOException {
        Files.copy(Path.of(source), target, StandardCopyOption.REPLACE_EXISTING);
    }
}
