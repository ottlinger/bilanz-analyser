#!/bin/bash
echo "Launching app..."
./mvnw clean spring-boot:run -Dspring-boot.run.profiles=dev
