#!/bin/bash
# CHESSSI Chess Game Launch Script

echo "================================"
echo "   CHESSSI - Chess Game"
echo "================================"
echo ""
echo "Starting application..."
echo ""

# Check if Maven is installed
if ! command -v mvn &> /dev/null
then
    echo "Maven not found. Using Maven Wrapper..."
    if [ -f "./mvnw" ]; then
        ./mvnw clean javafx:run
    else
        echo "Error: Maven Wrapper not found!"
        exit 1
    fi
else
    mvn clean javafx:run
fi
