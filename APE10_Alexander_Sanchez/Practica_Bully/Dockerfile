
FROM eclipse-temurin:17-jdk

WORKDIR /app

COPY Main.java .

RUN javac Main.java

ENTRYPOINT ["java", "Main"]
CMD ["5"]
