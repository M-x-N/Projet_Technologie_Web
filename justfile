default:
    @just --list

# Démarre l'appli (profil dev, H2 embarquée)
dev:
    ./mvnw spring-boot:run

# Démarre l'appli en prod (DB_URL, DB_USER, DB_PASSWORD requis)
prod:
    ./mvnw spring-boot:run -Dspring-boot.run.profiles=prod

# Lance les tests
test:
    ./mvnw test

# Construit le jar dans target/
build:
    ./mvnw clean package
