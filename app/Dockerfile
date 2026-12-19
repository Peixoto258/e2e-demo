# Usa uma imagem com Java 21 JRE para executar a aplicação sem incluir ferramentas de compilação.
FROM eclipse-temurin:21-jre
# Define /app como diretório de trabalho dentro do container.
WORKDIR /app
# Copia o JAR gerado em target/app.jar do contexto de build para /app/app.jar no container.
COPY target/app.jar app.jar
# Documenta que a aplicação utiliza a porta 8080; não publica a porta no host por si só.
EXPOSE 8080
# Inicia a aplicação Java ao executar o container, passando o JAR como argumento.
ENTRYPOINT ["java", "-jar", "/app/app.jar"]