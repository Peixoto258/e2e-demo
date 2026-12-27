package org.alvesneto.e2e;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

class TarefasE2ETest {

    @BeforeAll
    static void configurar() {
        RestAssured.baseURI = System.getProperty("baseUrl", "http://localhost:8080");
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
    }

    @Test
    void aplicacaoEstaSaudavel() {
        given()
                .when()
                .get("/actuator/health/readiness")
                .then()
                .statusCode(200)
                .body("status", equalTo("UP"));
    }

    @Test
    void fluxoCompletoDeUmaTarefa() {
        String titulo = "E2E " + System.nanoTime();

        // 1. cria
        long id =
                given()
                        .contentType(ContentType.JSON)
                        .body("{\"titulo\": \"" + titulo + "\"}")
                        .when()
                        .post("/tarefas")
                        .then()
                        .statusCode(201)
                        .header("Location", notNullValue())
                        .body("titulo", equalTo(titulo))
                        .body("concluida", equalTo(false))
                        .extract().jsonPath().getLong("id");

        // 2. busca
        given()
                .when()
                .get("/tarefas/{id}", id)
                .then()
                .statusCode(200)
                .body("titulo", equalTo(titulo));

        // 3. conclui
        given()
                .when()
                .patch("/tarefas/{id}/concluir", id)
                .then()
                .statusCode(200)
                .body("concluida", equalTo(true));

        // 4. concluir de novo é proibido
        given()
                .when()
                .patch("/tarefas/{id}/concluir", id)
                .then()
                .statusCode(409);
    }

    @Test
    void naoAceitaTituloVazio() {
        given()
                .contentType(ContentType.JSON)
                .body("{\"titulo\": \"\"}")
                .when()
                .post("/tarefas")
                .then()
                .statusCode(400);
    }

    @Test
    void tarefaInexistenteRetorna404() {
        given()
                .when()
                .get("/tarefas/{id}", 999_999_999L)
                .then()
                .statusCode(404);
    }
}