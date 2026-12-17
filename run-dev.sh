#!/bin/bash
echo "Launching app with seeding data..."
./mvnw clean spring-boot:run -Dspring-boot.run.profiles=dev
