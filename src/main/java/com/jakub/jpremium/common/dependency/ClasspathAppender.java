package com.jakub.jpremium.common.dependency;

import java.nio.file.Path;

public interface ClasspathAppender {
   void addJarToClasspath(Path path);
}
