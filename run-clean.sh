#!/bin/bash
# CHESSSI Run Script with Warning Suppression

export JAVA_HOME="D:/Apps/Java/jdk-24"
export PATH="$JAVA_HOME/bin:$PATH"

echo "Starting CHESSSI Chess Game..."
echo

# Run with JVM options to suppress warnings
./mvnw javafx:run \
  -Djavafx.platform=win \
  -XX:+IgnoreUnrecognizedVMOptions \
  --add-opens=javafx.graphics/com.sun.javafx.application=ALL-UNNAMED \
  --enable-native-access=javafx.graphics
